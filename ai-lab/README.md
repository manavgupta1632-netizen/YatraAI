# AI experiments

Follow [YatraLM gates](../docs/YATRALM.md) before any dataset processing or training. build-native.ps1 cross-compiles llama.cpp for Android. Never commit checkpoints or private datasets.

The `datasets` directory will hold reviewed travel knowledge and instruction data. Use `prompts` for versioned instructions, `scripts` for reproducible processing, and `evaluations` for test cases and measured results. Keep data credentials in local environment variables. Add Python packages when the first script requires them.
