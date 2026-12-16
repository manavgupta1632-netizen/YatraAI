param([string]$File = "$PSScriptRoot/evaluations/cp4c-arm64.jsonl",
      [ValidateSet("Q5_K_M","2B_Q4_K_M","yatralm")][string]$Candidate = "Q5_K_M")
$ErrorActionPreference = 'Stop'
$results = @(Get-Content -LiteralPath $File -Encoding UTF8 | ForEach-Object { $_ | ConvertFrom-Json })
$pairs = @($results | Group-Object -Property case)
$baseline = "Q4_K_M"
$count = 6
if ($Candidate -eq "yatralm") {
    $baseline = "base"
    $cases = @(Import-Csv "$PSScriptRoot/evaluations/cp7d-challenge.tsv" -Delimiter "`t" -Encoding UTF8)
    $count = $cases.Count
    foreach ($row in $results) {
        if ($row.case -lt 0 -or $row.case -ge $count -or $row.prompt -cne $cases[$row.case].prompt) {
            throw "Unexpected challenge prompt"
        }
    }
}
if ($pairs.Count -ne $count) { throw "Expected $count paired cases." }
foreach ($pair in $pairs) {
    $rows = $pair.Group
    if ($rows.Count -ne 2 -or $rows[0].prompt -cne $rows[1].prompt -or
        ($rows.model -notcontains $baseline) -or ($rows.model -notcontains $Candidate)) {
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
        MedianFirstMs = ($times[($count/2)-1]+$times[$count/2])/2
        MeanFirstMs = [Math]::Round(($rows | Measure-Object ttftMs -Average).Average, 1)
        WeightedTokensPerSecond = [Math]::Round(1000*$tokens/$decode, 2)
        LargestFirstPssMiB = [Math]::Round(($rows | Measure-Object firstPssKiB -Maximum).Maximum / 1024, 1)
        HitTokenLimit = @($rows | Where-Object tokens -eq 128).Count
    }
}
