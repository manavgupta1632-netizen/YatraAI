param(
    [ValidateSet("Stage","Run","Report","Cleanup")][string]$Action = "Report",
    [string]$Adb = "$HOME/AppData/Local/Android/Sdk/platform-tools/adb.exe"
)
$ErrorActionPreference = "Stop"
$root = (Resolve-Path "$PSScriptRoot/..").Path
$inputs = @{
    "cp8-base.gguf" = "$root/.gradle/cp7-2b.gguf"
    "cp8-lora.gguf" = "$PSScriptRoot/private/cp8-adapter-64b4fb1906d4/yatralm-f16.gguf"
    "cp8.tsv" = "$PSScriptRoot/evaluations/cp7d-challenge.tsv"
}
function Invoke-Cp8Device {
    & $Adb -d @args
    if ($LASTEXITCODE) { throw "CP8 requires one authorized USB phone with the debug APK." }
}
if ($Action -eq "Stage") {
    foreach ($name in $inputs.Keys) {
        $file = $inputs[$name]
        $hash = (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash
        $proc = [System.Diagnostics.Process]::new()
        $proc.StartInfo.FileName = $Adb
        $proc.StartInfo.Arguments = "-d exec-in run-as com.yatra.ai dd of=no_backup/$name bs=65536"
        $proc.StartInfo.UseShellExecute = $false
        $proc.StartInfo.RedirectStandardInput = $true
        $proc.StartInfo.CreateNoWindow = $true
        $source = [IO.File]::OpenRead($file)
        try {
            $null = $proc.Start()
            try { $source.CopyTo($proc.StandardInput.BaseStream) }
            finally { $proc.StandardInput.Close() }
            $proc.WaitForExit()
            if ($proc.ExitCode) { throw "Transfer failed for $name" }
        } finally { $source.Dispose(); $proc.Dispose() }
        Invoke-Cp8Device shell run-as com.yatra.ai chmod 600 "no_backup/$name"
        $actual = Invoke-Cp8Device shell run-as com.yatra.ai sha256sum "no_backup/$name"
        if (($actual -split ' ')[0] -ne $hash) { throw "Checksum mismatch for $name" }
    }
}
if ($Action -eq "Run") {
    $result = Invoke-Cp8Device shell am instrument -w -e compareCP8 yes -e class 'com.yatra.ai.LiteComparison#pairedPrompts' com.yatra.ai.test/androidx.test.runner.AndroidJUnitRunner
    $result
    if (!($result -match 'OK \(1 test\)')) { throw "Incomplete CP8 run" }
}
if ($Action -eq "Report") {
    $log = "$PSScriptRoot/private/cp8-phone.jsonl"
    $rows = @(Invoke-Cp8Device exec-out run-as com.yatra.ai cat no_backup/cp8.jsonl)
    if ($rows.Count -ne 36) { throw "Only $($rows.Count) of 36 responses collected" }
    $rows | Set-Content -Encoding utf8 -LiteralPath $log
    & "$PSScriptRoot/compare-lite.ps1" -File $log -Candidate yatralm
}
if ($Action -eq "Cleanup") {
    Invoke-Cp8Device shell run-as com.yatra.ai rm -f no_backup/cp8-base.gguf no_backup/cp8-lora.gguf no_backup/cp8.tsv
}
