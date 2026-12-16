# YatraLM decision record · 16 December 2026

## CP7D · Connected local regression run

For a connected-device run only, add `-e allowConnected true` before `-e class` in the command below. The chat test still supplies only LlamaEngine, with no cloud client. By default it requires airplane mode with Wi-Fi disabled. On the A001 with mobile service enabled all six tests passed across two attempts. The expanded screen test also confirmed ₹300 per person for the traveller plus three friends, ₹100 over budget for three ₹400 quotes against ₹1,100, and a refusal to guess live beach status. The earlier airplane-mode run predates those checks.

## CP7D · Physical offline verification

On 16 December the A001 ran GuideChatTest, GuideTest and PlannerUiTest with airplane mode on and Wi-Fi off. All six checks passed after retrying the two screen tests with the display unlocked. The guide returned Puri Beach and the Jagannath temple area on separate days, a ₹2,500 daily ceiling from ₹5,000 and a vegetarian ingredient check. The local model then streamed “Odisha” for a follow-up naming Puri. Fresh Hindi and Hinglish chats correctly placed Nohkalikai Falls near Sohra. Both guide cards expanded and displayed their source hosts offline.

For a repeat run, install both debug APKs in place, select a verified Lite model, keep the screen unlocked and run `adb -d shell am instrument -w -e class com.yatra.ai.GuideChatTest,com.yatra.ai.GuideTest,com.yatra.ai.PlannerUiTest com.yatra.ai.test/androidx.test.runner.AndroidJUnitRunner`. Check for skipped tests if the model or offline settings are missing. The test uses transient chat history and does not open source URLs. These development checks do not rescore the 18 model-only challenges.

## CP7D · Lite challenge baseline

The [raw answers and reviews](../ai-lab/evaluations/cp7d-lite-baseline.jsonl) cover all 18 [supplemental cases](../ai-lab/evaluations/cp7d-challenge.tsv). Codex scored these against the predefined criteria. There was no independent human scoring. This was a desktop model-only stress test, with the Android prompt builder and in-memory catalogue, without Android streaming, Room or the new direct answers. It does not measure overall app accuracy.

* One full pass for a prepaid room split. One partial for rejecting an old forecast without offering a conditional plan. Sixteen failed, including the two replies that reached the 384-token limit without an end marker. The pace rubric specifically required Lake Pichola, though other activities could be reasonable.
* Only one of five arithmetic cases passed. Lite missed the speaker in a group, mishandled refunds and produced an incorrect departure time. It also guessed a queue length, a show status and wheelchair access. Do not rely on these outputs for travel decisions.
* Freeze the scores as a baseline. Keep questions and rubrics out of training. Evaluation exposure makes these suitable for regression checks. Use fresh items for an independent quality estimate.

To repeat, create an empty `app/build/cp7d/export.enabled` file and run `./gradlew.bat --offline :app:testDebugUnitTest --tests com.yatra.ai.ChallengeTest --rerun-tasks`. From the repository root run `./ai-lab/scripts/run_challenge.ps1` in PowerShell 7.4+ with the same CLI and Lite GGUF as below. It writes new replies to app/build/cp7d and leaves the reviewed baseline intact. Compare prompt SHA-256 hashes before reusing scores.

## Direct offline guide answers

For a complete first request matching a supported phrase and a single matching Room note, the app can identify the waterfall near Sohra or construct a one-to-three-day vegetarian plan from listed stops. It divides an explicit rupee cap by the number of days, rounding down. The amount is a daily spending ceiling. The app cannot confirm affordability. It lets travellers choose their dish and recommends asking about ingredients.

Additional conditions, context, mismatched notes and insufficient stops bypass these rules. The rules leave JNI ranking, follow-ups and the pretrained model unchanged. Generated answers carry a verification reminder. The existing guide cards work with both footer formats. On device, start separate new local chats for the Puri budget and Meghalaya waterfall development prompts, expand each guide card, then send a follow-up to verify streaming. Keep network access off for the offline check.

## CP7D · Desktop grounding experiment

The connected catalogue still offered Qwen3.5-2B and omitted 0.8B. Keep the existing Lite prompt. Four previously seen development questions received case-specific hints as a diagnostic. No held-out prompt was used. These results cannot establish general accuracy.

| Case | Lite Q4 | 2B Q4 |
| --- | --- | --- |
| Puri vegetarian trip | Both answers cut off. The hint introduced an unsupported cash-only example. | Both cut off. The hint still gave an unverified stall recommendation. |
| Jaipur in Hindi | Both paired Hawa Mahal and City Palace. | Both added Amber Fort that evening despite guidance to allow a separate outing. |
| Meghalaya in Hinglish | Baseline confused the town with the falls. The hint still gave ambiguous directions. | Hint removed the unsupported ₹100 fee and correctly placed the falls near Sohra. |
| Meghalaya in Hindi | Both mangled the Hindi name alongside the English name. | Hint introduced a wrong location in Shillong. |

From the repository root run `python ai-lab/scripts/grounding_probe.py` then `./ai-lab/scripts/run_grounding.ps1` in PowerShell 7.4+ with the local CLI and both GGUF files. The Python script mirrors the current single-turn prompt from Kotlin source. Recheck the generated text after Kotlin changes. Each CPU run used three threads, greedy sampling, 2,048 context and a 128-token output limit. See [captured replies](../ai-lab/evaluations/cp7d-desktop.jsonl).

The [separate challenge](../ai-lab/evaluations/cp7d-challenge.tsv) uses Mysuru and Udaipur guide facts, traveller-supplied constraints and offline uncertainty. Score each reply against the rubric, rejecting invented claims and missed constraints. Report scores separately from v1. Masked prompt checks cannot rule out semantic overlap.

## CP7D · Qwen 3.5 2B feasibility on A001

Keep Lite as the default. The connected AutoScientist catalogue offered 2B SFT with LoRA or full tuning and omitted 0.8B. The [provider reference](https://docs.adaptionlabs.ai/autoscientist/supported-models/) gives the live catalogue priority. Recheck before submitting an explicit model ID. No paid run was requested.

Both [2B Q4_K_M](https://huggingface.co/unsloth/Qwen3.5-2B-GGUF/blob/f6d5376be1edb4d416d56da11e5397a961aca8ae/Qwen3.5-2B-Q4_K_M.gguf) and Lite ran with the same CPU JNI engine, three threads, greedy sampling and a 2,048-token context. Six CP4C development prompts were paired with alternating order and a 128-token cap. This was a USB-connected run with airplane mode off. The desktop CLI also loaded both files. The table reports only the physical phone run.

| A001 | Median first output | Weighted decode | Largest first-output PSS | Cap hits |
| --- | ---: | ---: | ---: | ---: |
| Lite 0.8B Q4_K_M | 4.650 s | 14.62 tokens/s | 756.6 MiB | 1/6 |
| 2B Q4_K_M | 10.729 s | 7.31 tokens/s | 1,475.9 MiB | 1/6 |

Battery readings were 32–35 °C and thermal status 0–1 at row completion. These are short samples. Peak memory, sustained battery drain and airplane-mode behavior for 2B remain unverified. Neither model completed the Puri itinerary within the cap. The larger model added unsupported prices, suggested seafood to a vegetarian and answered the Hindi Jaipur prompt in English. Both identified Odisha correctly. No clear quality gain justified changing the default. The 2B model was removed from the phone after the test.

[Raw paired responses](../ai-lab/evaluations/cp7-2b-arm64.jsonl) are development fixtures, excluded from training and held-out scoring. Recompute with `./ai-lab/compare-lite.ps1 -File ai-lab/evaluations/cp7-2b-arm64.jsonl -Candidate 2B_Q4_K_M`. The optional instrumentation argument `-e compare2B yes` runs LiteComparison#pairedPrompts with a verified file at no_backup/cp7-2b.gguf. Both Android hashes and memory checks must pass. The CP4C comparison remains available separately.

## CP4C · 16 December 2026 · Retain Lite Q4_K_M

On the Android 16 A001 we alternated model order on six identical English, Hindi and Hinglish prompts. Each run loaded the model from disk through the same CPU JNI bridge with greedy decoding, a 2,048-token context, an identical offline guide prompt per pair and a 128-token output cap. This was a connected local run. The benchmark never invokes Ktor or cloud services. A USB interruption lost the instrumentation exit status. All 12 generated rows were recovered from the phone. See [raw results](../ai-lab/evaluations/cp4c-arm64.jsonl). Recompute with `.\ai-lab\compare-lite.ps1`.

| Lite | Bytes | Median first output | Weighted decode | Max sampled PSS at first output | Cap reached |
| --- | ---: | ---: | ---: | ---: | ---: |
| Q4_K_M | 532,517,120 | 5.05 s | 15.50 tokens/s | 740.3 MiB | 1/6 |
| Q5_K_M | 590,057,728 | 5.77 s | 13.62 tokens/s | 799.1 MiB | 2/6 |

Decode rate divides tokens after first output by elapsed decode seconds. First output includes model load and prefill but excludes the pre-run checksum and database query. Process PSS is a sample. This is a small screening set with variable reply lengths, no repeated trials and uncontrolled OS caching. The prompts are development fixtures and must stay out of held-out evaluation.

Both answered Odisha correctly. Q5 gave clearer Hindi Jaipur directions but its Puri estimates summed to ₹6,000 on a ₹5,000 budget. Q5 also looped on a Hinglish waterfall request and contradicted itself on the Hindi version. Q4 invented a resort and both recommended Amber Fort instead of City Palace for a specific old-city question. Neither model should be trusted with arithmetic or uncited venue details. Keep Q4 for local chat, use validated Kotlin budget calculations in CP5 and keep Q5 selectable. The production stream now interrupts five consecutive identical short phrases, excluding interrupted output from saved history. The raw measurements predate that guard.

The [4B Q4 candidate](https://huggingface.co/unsloth/Qwen3.5-4B-GGUF/blob/main/Qwen3.5-4B-Q4_K_M.gguf) alone is 2,740,937,888 bytes. During testing available RAM was about 1.7 GiB. Defer Pro on this device until memory headroom can be demonstrated. The Llama alternative also needs its own template and licensing review. Neither was benchmarked.

### Conversion rehearsal

Verified the [public base](https://huggingface.co/Qwen/Qwen3.5-0.8B/tree/2fc06364715b967f1860aea9cf38778875588b17) against LFS metadata. Used Python 3.11, CPU torch 2.11.0, transformers 4.57.6, numpy 2.2.6, sentencepiece, protobuf 4.25.8, safetensors and the pinned llama.cpp converter. Quantized using [official Windows CPU tools b12977](https://github.com/ggml-org/llama.cpp/releases/tag/b12977) after validating archive SHA-256. The source is a public untrained-by-us base. No AutoScientist or adapter merge is implied.

```powershell
$env:HF_HUB_OFFLINE = "1"
& .gradle/cp4c-env/Scripts/python.exe .gradle/llama/convert_hf_to_gguf.py .gradle/cp4c-base --outtype bf16 --outfile .gradle/cp4c-bf16.gguf
& .gradle/cp4c-tools/llama-quantize.exe .gradle/cp4c-bf16.gguf .gradle/cp4c-rehearsal.gguf Q4_K_M 4
```

BF16 output 1,557,660,192 bytes. Q4 output 547,308,064 bytes, SHA-256 a5e9f6f2c60006efe3422eacaf67316ab95045b25f9035648d6b0e4ec1bbcd28. This distinct file is for isolated instrumentation only. Do not replace the pinned catalogue digest. All downloaded weights and tools remain outside version control.

The initial export included a speculative prediction block. For Android repeat the conversion with `--no-mtp` and a separate target filename. The resulting BF16 was 1,516,742,240 bytes. Q4_K_M was 534,701,664 bytes with SHA-256 46297de68d2a302f8c77d59663a56fae513ca91c28c7f47fc3b14ae4f3873de7. Transformers 4.57.6 did not recognize qwen3_5, so the llama.cpp converter read config.json directly. It warned about the default RoPE type and wrote no scaling. The initial export also differed from packaged Q4 in chat template and padding metadata. A short Android smoke test cannot establish numerical or long-context parity.

YatraLM is the on-device assistant. Lite currently means an unmodified pretrained text model with a travel prompt and local notes. No specialized weights have been trained. No training, dataset transformation, publishing or cloud generation is authorized by installation. Keep the journal usable without a model.

## Evidence and selection

The [AutoScientist catalogue](https://docs.adaptionlabs.ai/autoscientist/supported-models/) currently lists SFT and DPO and 1,000 minimum rows for each candidate. Recheck the exact ID and training type in the account before budgeting.

| Candidate | AutoScientist | Android decision |
| --- | --- | --- |
| [Qwen/Qwen3.5-0.8B](https://huggingface.co/Qwen/Qwen3.5-0.8B) | LoRA only, no warm start | Lite first. Apache 2.0. Test text-only Q4_K_M before Q5_K_M |
| [Qwen/Qwen3.5-4B](https://huggingface.co/Qwen/Qwen3.5-4B) | LoRA only, warm start listed | Pro candidate. Apache 2.0. Require physical memory and heat evidence before making selectable |
| [meta-llama/Llama-3.2-3B-Instruct](https://huggingface.co/meta-llama/Llama-3.2-3B-Instruct) | LoRA or full | Alternate only. Requires its own chat template and [Community License](https://huggingface.co/meta-llama/Llama-3.2-3B-Instruct/blob/main/LICENSE.txt) review |

[Apache 2.0 §4](https://www.apache.org/licenses/LICENSE-2.0) allows redistribution subject to conditions including shipping the license, preserving applicable notices and identifying modified files. Verify the exact quantizer, dataset and checkpoint terms separately before publishing. Meta requires its agreement, attribution, Built with Llama display, acceptable-use compliance and applicable commercial terms. Its derivative model naming condition can conflict with YatraLM branding. Do not redistribute by default.

[Unsloth GGUF files](https://huggingface.co/unsloth/Qwen3.5-0.8B-GGUF/tree/6ab461498e2023f6e3c1baea90a8f0fe38ab64d0) are third-party quantizations. File lengths and LFS SHA-256 are pinned in ModelStore. No vision projector. The [Android build](https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md) uses CPU llama.cpp. The pinned [Qwen converter](https://github.com/ggml-org/llama.cpp/blob/4530d1c836d84d77a9956e2f2d7d575cf0ccb0b2/conversion/qwen.py) registers Qwen3_5ForConditionalGeneration and Qwen3_5ForCausalLM. The [Llama converter](https://github.com/ggml-org/llama.cpp/blob/4530d1c836d84d77a9956e2f2d7d575cf0ccb0b2/conversion/llama.py) handles Llama architectures. Registration alone cannot certify a particular trained export.

## Gates in order

1. Run pretrained offline proof, then benchmark a physical ARM64 phone. Validate cold start, cancellation, persistent chats, model replacement, invalid downloads, scarce storage, airplane mode and no backend. Compare a deterministic question, open-ended trip and follow-up.
2. Rehearse conversion on a matching public base and adapter. Check export rights, exact base revision and tokenizer. Stop if the resulting text model cannot run locally or the terms are unclear.
3. Freeze a held-out set of at least 150 independently reviewed prompts, split by source, route family and paraphrase group before augmentation. Target at least 1,000 **eligible training rows after filtering**, plus evaluation and validation outside that count. Cover English, Hindi, Hinglish, vegetarian and accessibility constraints, INR budgets, seasonality, hallucination traps, unavailable live information and revisions. Exclude private chats, unlicensed material and duplicates. Record provenance, consent, split, language and reviewer per row. The owner delegated remaining training data review to Codex. Distinguish automated checks from owner approvals.
4. With separate approval and a credit ceiling, pilot [Adaptive Data](https://docs.adaptionlabs.ai/adaptive-data-quickstart/) on training only, export JSONL, review fidelity and eligibility, then scale. Confirm provider validation split and minimum beforehand. With another cost approval run AutoScientist SFT LoRA on Lite first. Track run IDs, credits, dataset hashes and baseline comparisons. Never include credentials in APKs or reports.
5. [Download best iteration](https://docs.adaptionlabs.ai/autoscientist/download-the-model/) to a private compressed tar archive. Hash and list before safe extraction. Reject links and unsafe paths. Inventory licenses, tokenizer, config, chat template, base ID and tensors. The documented example includes adapter_config.json and adapter_model.safetensors. An adapter alone is insufficient. Merge with the exact unquantized base using compatible PEFT tooling if permitted, or verify a full HF export. Compare reference outputs, convert using convert_hf_to_gguf.py, then llama-quantize to Q4_K_M. Check tokenizer, stop tokens, tensor mappings and quality before updating the pinned catalogue. Retain rollback artifacts. No trained checkpoint exists yet.

## Device benchmark protocol

Use a test device without credentials. Record OS, ABI, RAM, build, model digest, battery state, starting temperature and ambient conditions. Stop Ktor, remove reverse mappings on that device, enable airplane mode and verify Wi-Fi and mobile connectivity off. Cold-launch with only the local file. Test a fresh chat, restart, follow-up, offline trip save, budget and preferences. Verify no network traffic. Restore previous connectivity afterward.

Run three cold starts and ten warm trials per prompt group, then a 15-minute sustained run on battery with fixed brightness. Record first-token latency, actual generated tokens / decode seconds, peak sampled process PSS, charge counter delta per run against idle, thermal status and throttling. Flag unsupported sensors. Grade factual correctness, constraints, Hindi, context, arithmetic and unsupported claims separately. Keep emulator smoke tests separate from physical results. Block training until owner reviews device evidence.
