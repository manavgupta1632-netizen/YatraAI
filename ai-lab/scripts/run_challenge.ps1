$inputs = Get-ChildItem app/build/cp7d/*.prompt
if ($inputs.Count -ne 18) { throw 'Expected 18 exported prompts' }
foreach ($f in $inputs) {
    $dest = "app/build/cp7d/$($f.BaseName)"
    & .gradle/cp4c-tools/llama-completion.exe -m .gradle/lite.gguf -t 3 -b 256 -ub 128 -c 2048 -ngl 0 -n 384 --no-warmup --no-display-prompt --no-conversation --temp 0 --perf -f $f.FullName 2> "$dest.log" > "$dest.answer"
    if ($LASTEXITCODE) { throw "Generation failed. See $dest.log" }
    Write-Output $dest
}
