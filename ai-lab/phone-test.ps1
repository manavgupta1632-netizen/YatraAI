param([ValidateSet("Check","Prepare","Benchmark")] [string]$Action = "Check")
$ErrorActionPreference = 'Stop'
$adb = "$env:USERPROFILE\AppData\Local\Android\Sdk\platform-tools\adb.exe"
$root = (Resolve-Path "$PSScriptRoot/..").Path
function Invoke-YatraPhone {
    & $adb -d @args
    if ($LASTEXITCODE) { throw "Phone command failed. Connect exactly one authorized USB phone." }
}
Invoke-YatraPhone get-state
Invoke-YatraPhone shell getprop ro.product.model
$abi = Invoke-YatraPhone shell getprop ro.product.cpu.abilist
if ($abi -notmatch 'arm64-v8a') { throw "Requires ARM64 Android." }
if ([int](Invoke-YatraPhone shell getprop ro.build.version.sdk) -lt 26) { throw "Requires Android 8 or later." }
Invoke-YatraPhone shell head -n 3 /proc/meminfo
Invoke-YatraPhone shell df -h /data
if ($Action -eq 'Prepare') {
    $file = "$root/.gradle/lite.gguf"
    $expected = 'bd258782e35f7f458f8aced1adc053e6e92e89bc735ba3be89d38a06121dc517'
    if ((Get-FileHash -Algorithm SHA256 $file).Hash -ne $expected) { throw "Q4 checksum mismatch." }
    $dest = '/sdcard/Download/Qwen3.5-0.8B-Q4_K_M.gguf'
    Invoke-YatraPhone install -r "$root/app/build/outputs/apk/debug/app-debug.apk"
    Invoke-YatraPhone install -r "$root/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk"
    & $adb -d shell test -e $dest
    if ($LASTEXITCODE -eq 1) { Invoke-YatraPhone push $file $dest }
    $digest = Invoke-YatraPhone shell sha256sum $dest
    if ($digest -notmatch "^$expected ") { throw "Check the file in Downloads. Existing files are preserved." }
    Write-Output "Open Assistant > History > Q4_K_M > Import and choose the GGUF in Downloads."
}
if ($Action -eq 'Benchmark') {
    $result = Invoke-YatraPhone shell am instrument -w -e class com.yatra.ai.PhoneBenchmark -e benchmark yes com.yatra.ai.test/androidx.test.runner.AndroidJUnitRunner
    $result
    Invoke-YatraPhone logcat -d -s YatraBench:I | Select-Object -Last 20
    if (!($result -match 'OK \(1 test\)')) { throw "Check Q4 import, airplane mode and Wi-Fi." }
}
