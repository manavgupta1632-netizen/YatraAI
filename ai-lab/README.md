# AI experiments

## CP8 paired Android test

Use PowerShell 7 with one authorized ARM64 device, USB debugging, the CP7 Q4_K_M base, the private converted adapter and the pinned native build tools. Build with `./ai-lab/build-native.ps1`, then install matching debug app and test APKs with `./gradlew.bat :app:installDebug :app:installDebugAndroidTest`. Use a debug test device as instrumentation restarts the app.

```powershell
./ai-lab/cp8-phone.ps1 Stage
./ai-lab/cp8-phone.ps1 Run
./ai-lab/cp8-phone.ps1 Report
./ai-lab/cp8-phone.ps1 Cleanup
```

Only the opt-in instrumentation path requests a LoRA adapter. It checks both GGUF hashes, uses a fresh context for each answer, and alternates first position across the 18 CP7D challenges. Both arms use the same offline guide retrieval, prompt, greedy decoding and 128-token cap. This bypasses deterministic calculators, guide answers and chat postprocessing to isolate the adapter. Never feed the rubric column to the model. The test aborts under severe thermal pressure or at a battery temperature of 40 °C. The report validates paired prompts and saves responses in the ignored private directory. Cleanup removes the two staged models and prompt sheet only.

## CP8 trained export

With the private run receipt in place, run the following from the repository root with PowerShell. The CP7 Python environment needs zstandard. The extractor creates a new private directory and refuses to overwrite an existing export. Reuse the saved directory on subsequent conversions.

```powershell
& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/cp8_export.py $archive
if ($LASTEXITCODE) { throw "Inspect export before continuing" }
$d = 'ai-lab/private/cp8-adapter-64b4fb1906d4'
$env:HF_HUB_OFFLINE = '1'
& .gradle/cp4c-env/Scripts/python.exe .gradle/llama/convert_lora_to_gguf.py --base .gradle/cp8-base --outfile "$d/yatralm-f16.gguf" --outtype f16 $d
```

The saved adapter SHA-256 is 53ae36a0a5377fc82651e225626e9f3c8304c989cd33b22034d64700f8157068. Use it with --lora alongside the CP7 Q4_K_M base. Never install the adapter as a standalone model.

## CP8 verified raw import

Use only YatraLM-CP8-chat-v2. The earlier raw upload flattened nested arrays into invalid strings in both JSONL and Parquet. The corrected file encodes each prompt as a JSON string containing an ordered message array. Keep the final completion as text. The ignored private/cp8-raw-receipt.json identifies both imports.

Run these offline from the repository root. The first command rebuilds v2 and compares its original prompt and completion pairs with the processed export, including duplicate counts. The second creates a synthetic adapter with the official Qwen/Qwen3.5-2B config in .gradle/cp8-base and llama.cpp checkout in .gradle/llama. The last checks desktop loading only.

```powershell
& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/cp8_raw.py ai-lab/private/cp8-v2.jsonl
& .gradle/cp4c-env/Scripts/python.exe ai-lab/scripts/cp8_probe.py
if ($LASTEXITCODE) { throw "Conversion failed" }
& .gradle/cp4c-tools/llama-completion.exe -m .gradle/cp7-2b.gguf --lora .gradle/cp8-probe.gguf -ngl 0 -t 3 -c 2048 -n 12 --no-warmup --no-conversation --temp 0 -p "One day in Jaipur" --no-display-prompt
```

## CP8 local preflight

For a four-column Adaptive Data export use `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/cp8_review.py PATH_TO_PRIVATE_EXPORT.jsonl`. The tool verifies the source hash against the upload receipt and matches by complete source conversation even if rows were shuffled. Unknown or repeated source rows stop the review. Missing IDs, changed histories, edits to owner-approved conversations, script shifts, long answers, changed numbers and currency markers are reported privately. Exit code 1 signals missing or rewritten rows or an error. Inspect the output for the reason. A lack of flags does not establish factual accuracy.

The CP8 import receipt is in the ignored private/cp8-adaptive.json file. Resume the existing import by ID to avoid a duplicate upload. The dashboard chose the name hindi_english_travel_chat. Only the 1,104 candidate chats were uploaded.

The checker also reads the four-column JSONL format from both previous Adaptive Data pilots. It compares original and enhanced conversations separately. Both six-row pilots preserved all source conversations but changed all six responses. A nonzero exit status for changed enhanced replies is an expected review signal. Never overwrite the source with enhanced text. Treat the provider's language labels as estimates, especially for Roman Hindi.

To audit an actual processed JSONL export, append `--compare path/to/processed.jsonl` to the preflight command below. The comparison accepts messages arrays or a prompt and completion pair. For multi-turn conversations the prompt must contain the prior role/content turns through the last user question. A completion may be text or a single assistant turn in an array. Ambiguous or malformed formats fail closed.

Rows may be reordered. The checker requires exact turn text and role order. It returns a nonzero exit code on missing, added or changed conversations. A rewrite counts on both sides. Counts alone cannot identify the cause. Inspect differences privately before training. A local structured round trip preserved all 739 multi-turn rows. This simulation does not certify a provider export.

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/cp8_preflight.py ai-lab/private/curation-a5d44d2c1a96` from the project root. This read-only check compares the payload with the review ledger, owner snapshot, checksum, row metadata and holdouts. It does not establish licensing or provider eligibility.

The export contains 365 single-exchange conversations, 685 with two exchanges and 54 with three. Use only conversations.jsonl for a future private upload. In [Adaptive Data](https://docs.adaptionlabs.ai/adaptive-data/select-columns/) map chat to messages. Check that follow-ups and prior context survive processing. Do not forward the chat mapping as an AutoScientist column mapping. Keep held-out examples and review files local.

The [published SFT minimum](https://docs.adaptionlabs.ai/autoscientist/supported-models/) for the small Qwen candidates is 1,000 effective rows. This leaves a margin of 104 before filtering. Recount after processing, check reuse rights, verify an explicit supported model ID, confirm checkpoint download and local conversion feasibility, then review costs and hyperparameters on the ready dataset. Never let the provider auto-select a different model.

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/check_holdouts.py ai-lab/private/curation-a5d44d2c1a96` from the project root for split integrity, translation grouping and arithmetic checks. Review holdout-audit.json alongside the curation summary. Masked matches detect substituted catalogue names and numbers, not semantic similarity.

## Active CP7D workflow · delegated review

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/curate.py` from the project root with the original private snapshots. Run `& .gradle/cp7-env/Scripts/python.exe -m unittest discover -s ai-lab/scripts` for regression checks. The earlier review pages are historical. Batch 7 was handled by assistant review. Its human ledger remains untouched.

The script reads cp7d-b7-working.jsonl and the frozen 66-row owner export. It checks provenance, turn order, integrity, prompt matches against held-out data and prior benchmarks, and arithmetic for structured families. It revises recurring defects and keeps at most one masked conversation per route and pattern, preferring owner decisions. New scenarios use fictional inputs. Exact filtering cannot detect every semantic duplicate.

Use private/curation-a5d44d2c1a96 for this run. conversations.jsonl contains messages only. records.jsonl preserves source metadata including the original pending status. Join audit.jsonl on id for the actual assistant review decision and source_id for lineage. The 66 original owner approvals remain separate from automated screening. summary.json contains counts and the export hash. Keep these files private. This is a local candidate set, not a provider eligibility or licensing certification.

## Batch 7 · Short answers

Run scripts/review_queue.py from the lab with the CP7 interpreter. Open private/review-now.html. Use the group links to review ten examples at a time. Only marked choices and comments appear in the feedback. The active ledger is private/batch7-decisions.csv. Candidate and parent IDs are linked in private/batch7-candidates.jsonl. The combined private/cp7d-b7-working.jsonl contains unapproved material. Never use it as a training export.

## Batch 6 · Meal conversations

Run scripts/review_queue.py in the CP7 environment. Batch 5 remains in private/review-now.html. Review the 12 replacement drafts in private/review-meals.html. Their ledger is private/batch6-decisions.csv. The local cp7d-b6-working.jsonl is a proposed pool only. It swaps 12 old meal examples for new scenarios and sets aside another 59 in meal-review-hold.jsonl. All originals remain in their snapshots. The working file contains pending material and must stay separate from approved exports.

## Batch 5

Run scripts/review_queue.py using the CP7 Python environment. The current page is private/review-now.html. Batch 5 has 12 three-exchange scenarios. Check inclusive group counts, individual and shared costs, changes of plan and limits on offline actions. The private ledger is batch5-decisions.csv. Only explicitly approved rows with cleared rights enter the local export.

## Batch 4

Run scripts/review_queue.py in the CP7 environment to validate scripts/batch4.txt against prior batches and holdouts. Preserve private/batch4-candidates.jsonl as the baseline. Current files are private/batch4-v2-candidates.jsonl, private/batch4-v2-decisions.csv and private/review-now.html. In B4.1 the traveller plus three friends means four fares. “Hum 3 dost” would mean three fares including the speaker. Record only explicit approvals with cleared rights.

## Active CP7D decisions

Use private/batch2-v3-decisions.csv and private/batch3-v2-decisions.csv. Their previous versions are historical. Run scripts/batch2.py, scripts/batch3.py and scripts/review_queue.py in that order. The last script compares against private/batch2-v2-candidates.jsonl and private/batch3-candidates.jsonl, then prints the current private approved export filename. Use only the latest successful run. Do not concatenate snapshots. Exports include messages only, and no script in this sequence uploads data.

Ask where the traveller wants to go when the destination is missing. For meal requests, let the traveller choose what to order. Phrase dishes as optional examples unless already requested.

## Combined offline review

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/review_queue.py` after building both batches in the original workspace. It compares the local private snapshots and renders private/review-now.html. Keep the original batch2-candidates.jsonl for comparison. Decisions are temporary in the browser until the reviewer copies them into chat. The optional approval covers previously checked IDs and rows marked Looks good. No page action changes a ledger or sends data to Adaption.

## CP7D current review files

Batch 2 revision 2 uses private/batch2-v2-review.md and private/batch2-v2-decisions.csv. The original files remain historical. A content_checked decision records positive wording feedback only. Explicit approval with cleared rights is separate. Run scripts/batch3.py for private/batch3-review.md. These six draft replacements reference existing parent IDs and must never be counted as six extra examples.

## CP7D review batch 2

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/batch2.py` from the repository root. Review private/batch2-review.md and record explicit human decisions in private/batch2-decisions.csv. Keep decisions pending until reviewed. Record reviewer and cleared rights for approvals. Preserve reviewed IDs and create a new version for changed text. The Markdown is regenerated, so record edits by number in the notes or chat.

The 18 three-exchange conversations in scripts/batch2.txt are original synthetic examples. Traveller quotes and schedules are scenario inputs. Route references come from the training catalogue. The private candidate file stays separate from v2.3, all provider exports and both held-out splits. Masked patterns replace catalogue names and numbers across all turns. The count measures wording diversity, not semantic independence.

## CP7D pilot · v2.3

Run `& .gradle/cp7-env/Scripts/python.exe ai-lab/scripts/approved.py` to validate the v2.2 baseline, apply the two edits and check the six approvals in private/cp7d-reviews.csv against private/pilot-review.md. Review IDs in the markdown refer to pre-edit rows. The two edited records have new IDs linked by parent. Only datasets/v2.3/train.jsonl is current. Counts printed by the earlier stages describe historical ledgers.

The connector submitted the pilot. Do not repeat the upload. Receipts live in private/cp7d-run.json and private/cp7d-short-run.json. Run scripts/pilot_check.py using the same interpreter with no arguments for the first export or --short for the second. It checks the exact source text and produces numbered comparisons in private. Review every rewrite for fidelity before admitting it to training. Neither export is included in train.jsonl.

## Historical v2.2 pool

Run `& .gradle/cp4c-env/Scripts/python.exe ai-lab/scripts/repair.py`. The first report describes the original v2.1 queue. The final report describes v2.2. Use datasets/v2.2/train.jsonl alone. Each revised row points to its previous ID. The 41 corrections replace ambiguous venue requests, inconsistent solo wording and unexplained stroller requests. Review private/cp7c-v2.2-reviews.csv first. Record decisions for the 1,156 unchanged IDs in private/cp7b-v2.1-reviews.csv. Old decisions on replaced IDs never transfer.

Rerunning the script selects up to ten distinct families per language from explicitly approved, rights-cleared training examples. A nonempty batch creates private/pilot-<hash>.jsonl containing messages only. Use only the current run's selection after checking review status. No external calls occur. For Adaptive Data map chat to messages and estimate cost before launch. Keep one organization for the pilot, export and training. Never combine balances or assume a browser profile matches the Codex connection.

## CP7C screening

Run `& .gradle/cp4c-env/Scripts/python.exe ai-lab/scripts/cp7c.py` after the v2.1 build. Read datasets/v2.1/cp7c-review.csv in priority order. Review flagged cases first, then one representative per remaining pattern, then variants. Record decisions by ID only in private/cp7b-v2.1-reviews.csv. The generated queue is overwritten on each audit. Flags are suggestions, not automatic rejections. The pattern check masks known place names and numbers in user turns. It cannot identify every paraphrase or confirm factual accuracy. Run independent evaluation review separately.

## CP7B active pool — v2.1

After building v1, run `& .gradle/cp4c-env/Scripts/python.exe ai-lab/scripts/v2.py` from the repository root. Use datasets/v2.1/train.jsonl only. It supersedes the intermediate v2 draft and includes 477 v1 rows by parent ID, so never concatenate these files. The builder checks the original validation and evaluation hashes, excludes rejected parents, and stops if the resulting pool changes. Version revised pools separately.

Start with datasets/v2.1/sample.csv (30 dialogues). Find each ID in private/cp7b-v2.1-reviews.csv and use the decision fields described below. Check both replies, whether earlier constraints still make sense after the follow-up and whether any reminder is unnecessary. Review the rest before counting approvals. Use the original v1 ledger for validation and independent evaluation review. Keep both ledgers local.

Each candidate has alternating user and assistant messages plus local audit metadata. Numbers are fictional. The audit checks explicit currency balances, quotes and refunds, normalized prompt matches against held-out and benchmark prompts, and whole-dialogue duplicates. Numeric masking hides digit changes only. Reused stories, route substitutions and translations are related examples. Keep them together when sampling and do not assume semantic independence. Review for repetition before export.

Connect via [Adaption for Codex](https://docs.adaptionlabs.ai/tools/codex-plugin/). Confirm account, credit balance and estimated cost first. For an Adaptive Data pilot export only approved, rights-cleared training messages after verifying the provider schema. Never upload ledgers, held-out cases, credentials or personal app data. Check [AutoScientist requirements](https://docs.adaptionlabs.ai/autoscientist/supported-models/) again before training.

## CP7 local review

Run from the repository root with Python 3.11. No API keys or installs are needed.

```powershell
$p = '.gradle/cp4c-env/Scripts/python.exe'
& $p ai-lab/scripts/dataset.py --build
& $p -m unittest discover -s ai-lab/scripts
& $p ai-lab/scripts/dataset.py
```

The first command reconstructs ignored datasets/v1 JSONL files from scripts/examples.py and Guide.kt. The last audits existing rows and refreshes audit.json and review-sample.csv. Both create private/cp7-reviews.csv only if missing. Keep a private backup. Preserve v1 and use a new directory and ledger for revisions.

Start with the 36 sample IDs (four per language per split). Record decisions in private/cp7-reviews.csv, leaving the sample untouched. Only edit decision (pending, reject or approve), reviewer (initials), rights (cleared only when verified) and notes (evidence or correction). Save UTF-8 CSV. Check natural language, requested constraints, arithmetic, unsupported claims, safety, privacy and reuse rights. Reject weak or redundant examples. A guide URL identifies a destination reference and does not establish permission. Budget amounts are fictional. Rerun the audit after review.

Training has answers for six destinations. Validation (Amritsar and Varanasi) and evaluation (Mysuru and Udaipur) have scoring rubrics only. Use validation for development. Keep evaluation out of tuning and augmentation and arrange independent review before benchmarking. The evaluation hash locks the draft bytes only. IDs bind row contents. Split checks use exact source URLs, city, family and group labels. Normalized prompt checks include CP4C. These checks cannot establish semantic independence or language quality. Approval counts record human decisions only. Provider eligibility remains unverified.

Follow [YatraLM gates](../docs/YATRALM.md) before any dataset processing or training. build-native.ps1 cross-compiles llama.cpp for Android. Never commit checkpoints or private datasets.

The `datasets` directory will hold reviewed travel knowledge and instruction data. Use `prompts` for versioned instructions, `scripts` for reproducible processing, and `evaluations` for test cases and measured results. Keep data credentials in local environment variables. Add Python packages when the first script requires them.
