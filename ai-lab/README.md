# AI experiments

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
