# YatraLM decision record · 15 December 2026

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
3. Freeze a held-out set of at least 150 independently reviewed prompts, split by source, route family and paraphrase group before augmentation. Target at least 1,000 **eligible training rows after filtering**, plus evaluation and validation outside that count. Cover English, Hindi, Hinglish, vegetarian and accessibility constraints, INR budgets, seasonality, hallucination traps, unavailable live information and revisions. Exclude private chats, unlicensed material and duplicates. Record provenance, consent, split, language and reviewer per row.
4. With separate approval and a credit ceiling, pilot [Adaptive Data](https://docs.adaptionlabs.ai/adaptive-data-quickstart/) on training only, export JSONL, review fidelity and eligibility, then scale. Confirm provider validation split and minimum beforehand. With another cost approval run AutoScientist SFT LoRA on Lite first. Track run IDs, credits, dataset hashes and baseline comparisons. Never include credentials in APKs or reports.
5. [Download best iteration](https://docs.adaptionlabs.ai/autoscientist/download-the-model/) to a private compressed tar archive. Hash and list before safe extraction. Reject links and unsafe paths. Inventory licenses, tokenizer, config, chat template, base ID and tensors. The documented example includes adapter_config.json and adapter_model.safetensors. An adapter alone is insufficient. Merge with the exact unquantized base using compatible PEFT tooling if permitted, or verify a full HF export. Compare reference outputs, convert using convert_hf_to_gguf.py, then llama-quantize to Q4_K_M. Check tokenizer, stop tokens, tensor mappings and quality before updating the pinned catalogue. Retain rollback artifacts. No trained checkpoint exists yet.

## Device benchmark protocol

Use a test device without credentials. Record OS, ABI, RAM, build, model digest, battery state, starting temperature and ambient conditions. Stop Ktor, remove reverse mappings on that device, enable airplane mode and verify Wi-Fi and mobile connectivity off. Cold-launch with only the local file. Test a fresh chat, restart, follow-up, offline trip save, budget and preferences. Verify no network traffic. Restore previous connectivity afterward.

Run three cold starts and ten warm trials per prompt group, then a 15-minute sustained run on battery with fixed brightness. Record first-token latency, actual generated tokens / decode seconds, peak sampled process PSS, charge counter delta per run against idle, thermal status and throttling. Flag unsupported sensors. Grade factual correctness, constraints, Hindi, context, arithmetic and unsupported claims separately. Keep emulator smoke tests separate from physical results. Block training until owner reviews device evidence.
