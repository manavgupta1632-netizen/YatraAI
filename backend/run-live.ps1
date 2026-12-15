param([string]$Model = "gemma-4-26b-a4b-it")

$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    & .\gradlew.bat :backend:installDist
    if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
    $secret = Read-Host 'Adaption API key (hidden)' -AsSecureString
    if ($secret.Length -eq 0) { throw 'API key required.' }
    $java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java.exe' }
    $start = New-Object System.Diagnostics.ProcessStartInfo
    $start.FileName = $java
    $start.Arguments = '-cp "backend/build/install/backend/lib/*" com.yatra.ai.backend.ServerKt'
    $start.WorkingDirectory = (Get-Location).Path
    $start.UseShellExecute = $false
    $start.EnvironmentVariables['ADAPTION_MODEL'] = $Model
    $start.EnvironmentVariables['YATRA_LIVE'] = '1'
    $start.EnvironmentVariables['ADAPTION_API_KEY'] = [System.Net.NetworkCredential]::new('', $secret).Password
    $process = [System.Diagnostics.Process]::Start($start)
    $start.EnvironmentVariables.Remove('ADAPTION_API_KEY')
    Write-Host "Starting Yatra on port 8080 with $Model. Live messages use credits. Press Ctrl+C to stop."
    while (!$process.WaitForExit(500)) { }
    if ($process.ExitCode -ne 0) { throw 'Server exited. Check port 8080 and Java.' }
} finally {
    if ($process -and !$process.HasExited) { $process.Kill() }
    if ($secret) { $secret.Dispose() }
    Pop-Location
}
