param([string]$File = "$PSScriptRoot/evaluations/cp4c-arm64.jsonl")
$ErrorActionPreference = 'Stop'
$results = @(Get-Content -LiteralPath $File -Encoding UTF8 | ForEach-Object { $_ | ConvertFrom-Json })
$pairs = @($results | Group-Object -Property case)
if ($pairs.Count -ne 6) { throw "Expected six paired cases." }
foreach ($pair in $pairs) {
    $rows = $pair.Group
    if ($rows.Count -ne 2 -or $rows[0].prompt -cne $rows[1].prompt -or
        ($rows.model -notcontains "Q4_K_M") -or ($rows.model -notcontains "Q5_K_M")) {
        throw "Unpaired prompt in case $($pair.Name)"
    }
}
foreach ($model in ($results | Group-Object -Property model)) {
    $rows = $model.Group
    $times = @($rows.ttftMs | Sort-Object)
    $tokens = ($rows | Measure-Object tokens -Sum).Sum - $rows.Count
    $decode = ($rows | Measure-Object decodeMs -Sum).Sum
    if ($decode -le 0) { throw "No decode intervals." }
    [pscustomobject]@{
        Model = $model.Name
        Samples = $rows.Count
        MedianFirstMs = ($times[2]+$times[3])/2
        MeanFirstMs = [Math]::Round(($rows | Measure-Object ttftMs -Average).Average, 1)
        WeightedTokensPerSecond = [Math]::Round(1000*$tokens/$decode, 2)
        LargestFirstPssMiB = [Math]::Round(($rows | Measure-Object firstPssKiB -Maximum).Maximum / 1024, 1)
        HitTokenLimit = @($rows | Where-Object tokens -eq 128).Count
    }
}
