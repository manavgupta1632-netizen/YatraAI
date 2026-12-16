# Run from repository root after grounding_probe.py, using local GGUFs only.
$ErrorActionPreference = 'Stop'
$inputs = Get-ChildItem .gradle/grounding/*.txt | Where-Object { $_.Name -match '^[0124]-(base|hint)\.txt$' }
if ($inputs.Count -ne 8) { throw 'Generate all eight development prompts first.' }
foreach ($model in 'lite','cp7-2b') {
    foreach ($f in $inputs) {
        $dest = ".gradle/grounding/$model-$($f.BaseName)"
        & .gradle/cp4c-tools/llama-completion.exe -m ".gradle/$model.gguf" -t 3 -b 256 -ub 128 -c 2048 -ngl 0 -n 128 --no-warmup --no-display-prompt --no-conversation --temp 0 --perf -f $f.FullName 2> "$dest.log" > "$dest.answer"
        if ($LASTEXITCODE) { throw "Generation failed. See $dest.log" }
        Write-Output $dest
    }
}
