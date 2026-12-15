param([string]$File)
$ErrorActionPreference = 'Stop'
if ($File) {
    $lines = Get-Content -LiteralPath $File
} else {
    $adb = "$env:USERPROFILE\AppData\Local\Android\Sdk\platform-tools\adb.exe"
    $lines = & $adb -d shell run-as com.yatra.ai cat no_backup/cp4b-energy.csv
    if ($LASTEXITCODE) { throw "Reconnect the USB phone and check debugging authorization." }
}
$rows = @($lines | Where-Object { $_ -match ',' } | ConvertFrom-Csv)
if (!$rows.Count -or $rows[0].phase -ne 'start') { throw "No unplugged samples. Last entry was $($lines[-1])." }
$first = $rows[0]
$last = $rows[-1]
$runs = @($rows | Where-Object { $_.phase -eq 'run' -and [int]$_.tokens -gt 1 -and [int]$_.decodeMs -gt 0 })
function Get-YatraDecodeRate($Samples) {
    $tokens = 0
    $ms = 0
    foreach ($sample in $Samples) {
        $tokens += [int]$sample.tokens - 1
        $ms += [int]$sample.decodeMs
    }
    if ($ms -gt 0) { [math]::Round(1000.0 * $tokens / $ms, 2) }
}
$delta = [long]$first.chargeUah - [long]$last.chargeUah
$charge = if ($delta -gt 0 -and [long]$last.chargeUah -gt 0) { $delta / 1000.0 } else { 'Unavailable' }
[pscustomobject]@{
    Status = $last.phase
    Seconds = [long]$last.elapsedMs / 1000.0
    CompleteRuns = $runs.Count
    StartPercent = $first.percent
    EndPercent = $last.percent
    DeviceChargeUsedMah = $charge
    StartBatteryC = [int]$first.tempTenthsC / 10.0
    MaxBatteryC = ($rows | Measure-Object tempTenthsC -Maximum).Maximum / 10.0
    EndBatteryC = [int]$last.tempTenthsC / 10.0
    MaxThermalStatus = ($rows | Measure-Object thermal -Maximum).Maximum
    MaxFirstTokenPssMiB = [math]::Round(($rows | Measure-Object pssKiB -Maximum).Maximum / 1024, 1)
    DecodeTokensPerSecond = Get-YatraDecodeRate $runs
    FirstThreeRate = Get-YatraDecodeRate ($runs | Select-Object -First 3)
    LastThreeRate = Get-YatraDecodeRate ($runs | Select-Object -Last 3)
    MeanFirstTokenMs = ($runs | Measure-Object firstMs -Average).Average
}
