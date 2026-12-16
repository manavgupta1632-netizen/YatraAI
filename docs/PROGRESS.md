# Project progress

## CP8 · A001 adapter comparison completed, rollout on hold

The trained adapter loaded through the experimental Android JNI path. All 18 pairs completed in 781.7 seconds with mobile service available. The 28 JVM tests and four follow-up GuideTest checks passed. The normal local engine now distinguishes the speaker from additional friends in supported equal-fare requests. Both Lite models remain installed. The temporary test weights were removed. See [the paired review](../ai-lab/evaluations/cp8-review.md) before considering another model change.

## CP8 · Trained adapter converted, quality check open

The Zstandard-compressed export contained PEFT LoRA weights for togethercomputer/Qwen3.5-2B. Rank, alpha and all seven module names matched the winning recipe. Desktop llama.cpp converted 192 tensors to a 21.8 MB F16 GGUF adapter and loaded it alongside the existing Q4_K_M base. Exact upstream base revision equivalence and redistribution permissions remain unverified.

On the CP7D Mysuru split prompt the raw adapter answered ₹320 instead of ₹240. The base answered ₹240. Adding an explicit four-person count restored ₹240 with the adapter. Keep the existing budget logic and Lite default. Complete the held-out comparison and device tests before release.

## CP8 · Training succeeded on December 16, 2026

AutoScientist completed 3 of 3 iterations in 60 minutes 28 seconds on Qwen/Qwen3.5-2B with chat-v2 original prompt and completion columns. Best provider win rate was 72.77% against a 70% target. Independent offline accuracy remains unmeasured. The winning recipe used five epochs, learning rate 0.00008, rank 16, alpha 32, dropout 0.05 and warmup 0.06. The private run receipt is in ai-lab/private/cp8-run.json. Download availability was confirmed. Keep the production default unchanged pending local evaluation.

## CP8 · Verified v2 quote, awaiting launch

December 16, 2026. The YatraLM-CP8-chat-v2 order summary showed 150 credits before the active voucher and 0 credits total with both expansions at zero. Recheck the total at launch. No training was launched during this check. The raw upload's Measure tab displayed zero-word metrics, but the wizard showed populated original prompts with multiple turns and corresponding original completions.

The quote used Qwen/Qwen3.5-2B instruction tuning, Tiny AutoScientist, LoRA rank 16, alpha 32, one epoch, learning rate 0.00005, warmup 0.03 and the seven projections below. After launch record the run ID privately, verify the exported adapter, test GGUF conversion and compare against the pretrained baseline on Android.

## CP8 · Comparison quote only

On December 16 the browser account offered only the older 1,104-row travel dataset. Qwen3.5 2B LoRA with one epoch, rank 16, alpha 32 and zero augmentation showed 150 credits before an active voucher and zero total. Launch was disabled. No order was submitted. Verify the specific v2 upload and voucher in the same workspace before relying on this price.

The web recipe rejected the connector's literal all-linear setting. It accepted k_proj,up_proj,o_proj,q_proj,down_proj,v_proj,gate_proj. These match the desktop probe targets. Recheck the selected modules and export before Android integration.

## CP8 · Verified upload, quote pending

YatraLM-CP8-chat-v2 passed an exact comparison of all 1,104 downloaded original conversations including 739 multi-turn histories. Exclude the malformed first raw import. The 71 local tests passed. AutoScientist recommended Qwen/Qwen3.5-2B LoRA, one epoch, rank 16, alpha 32, all-linear, learning rate 0.00005 with both augmentation counts zero. The connected account returned no price and the current Chrome dashboard could not find v2. Training has not started.

Desktop llama.cpp 315907c converted a synthetic PEFT adapter for seven attention and MLP projections in block 3 into F16 GGUF and generated text with the Q4_K_M base. CPU fallback warnings were nonfatal. Hybrid linear attention, actual exported weights, Android packaging and device quality remain unverified. Check the quote in the upload account before training. See ai-lab/README.md for reproduction.

## CP8 · Local training candidate verified

The active private folder is cp8-candidate-ad24b5a8085d. Run ai-lab/scripts/refine_cp8.py with the private source and export to reproduce it. All 71 Python tests passed. The 111 locally revised single-turn conversations include 45 budget calculations and 66 guide replies covering meals, fares, access and rain. All 66 owner approvals and 739 multi-turn conversations are unchanged. The candidate has 414 masked patterns. No provider rewrites were automatically promoted.

The dashboard preview was for the earlier upload. It defaulted to enhanced completions and 18,896 extra examples. The preview was interrupted before a quote and reopening it returned to the dashboard. The connector found no matching upload in its account. Neither live picker offered Qwen3.5 0.8B. The revised candidate remains local. Verify exact training data, quote and adapter conversion before committing credits.

## CP8 · Adaptive Data completed and downloaded

The dashboard confirmed 1,104 rows and a provider score increase from 6.0 to 7.6 out of 10. All original conversations matched the upload, including 739 multi-turn histories. The earlier 128-row display was not the final count. The private receipt links the verified local export and review report. No additional job was launched.

Keep the original candidate set. The adapted output changed 1,083 replies including all 66 owner-approved answers. Median length rose from 23 to 214 words, and 988 exceeded 60 words. The review flagged 274 replies with a new ₹ amount relative to the decoded source conversation, including 221 with full provider checklist scores. Seven mentioned search results. These flags require interpretation because calculations and list numbering can add legitimate numbers. A spot check found an offline answer referring to current search results and a budget answer introducing hypothetical fees.

All 69 Python tests passed. The comparison tool intentionally exits with status 1 when it finds changes. No enhanced answers promoted. Next, use the review to improve concise source responses selectively and verify model, rights, cost and checkpoint export before AutoScientist.

## CP8 · Adaptive Data launch verified

The owner launched the 1,104-row run. The dashboard showed Running and the account balance decreased from 1,250 to 1,238 credits. The version selector indicated 1,104 rows, while a detail panel showed 128 during processing. Verify the exported source count before drawing conclusions about retention. No AutoScientist run was listed. Resume the adapted ID in the ignored private receipt without submitting another adaptation.

Added a private per-row review tool and tested it against both earlier six-row pilots. All 68 Python tests passed. The long pilot introduced numbers in all six answers. The concise pilot rewrote all six without triggering these simple checks. Preserve originals until the current export has been inspected.

## CP8 · Adaptive Data import and quote

Chrome access succeeded while connector actions remained unavailable in this chat. The dashboard confirmed 1,104 rows mapped as multi-turn messages. Only the curated training payload was submitted. Validation, challenge and evaluation data remained local. The provider scored this dataset 6/10 at the 14.1st percentile for travel. Its language detector reported 4% Uzbek despite only English, Hindi and Hinglish source labels. Check language retention before accepting rewrites. This score does not measure model accuracy.

The dashboard quoted 12 credits for all rows. No model selection or training is included. The private receipt identifies this import. The updated export checker passed 64 Python tests across the dataset suite. Both previous pilots retained all six originals and replaced every enhanced reply. Keep source and enhanced checks separate.

## CP7D · Expanded phone tests passed and CP8 preparation continued · 16 December 2026

The updated debug app and test APK were installed in place on the A001. Mobile service stayed on at the owner's request. Four tests passed initially. The lock screen blocked two Compose tests, which both passed after unlock. The expanded local chat test verified ₹1,200 divided four ways, a Hindi ₹100 budget overrun and a Hinglish response declining to confirm current access. Both Lite files remained present. This run used local inference and does not establish airplane-mode operation of the three new cases.

CP8 export preflight passed. The full local round trip retained 1,104 conversations including 739 multi-turn rows. A simulated loss of prior messages flagged 739 changes and produced 158 duplicate rows. All 63 Python tests passed. The Adaption connector was unavailable for this run. No provider processing, upload or spending occurred. Recheck model availability and compare the actual processed export before training. General accuracy and eligibility remain open.

## CP7D · Group arithmetic and CP8 preparation · 16 December 2026

Added offline whole-rupee splits, explicit per-person quote comparisons and a warning for recognized current-status questions. See TravelToolsTest for the supported first-turn forms. The app distinguishes splitting among three friends from splitting among the speaker and three friends. Uneven splits reconcile to the full bill. Unrecognized phrases, extra arithmetic constraints and follow-ups still use the model and can be wrong.

27 JVM tests and 59 Python tests passed. Debug and Android test APKs built. GuideChatTest now includes three additional checks pending A001 verification. The previous phone test covered the earlier build.

CP8 local preflight matched all 1,104 rows to the review log. The connected Adaption catalogue offered Qwen3.5-2B and 4B but omitted 0.8B. A Yatra dataset search in that organization returned no results. No new upload, charge or training. Keep Lite selected. See ai-lab/README.md for the remaining checks.

## CP7D · A001 offline chat verified · 16 December 2026

All six targeted Android checks passed across two runs. The first run passed four checks while the locked screen prevented two Compose tests from finding the UI. Both passed after unlock. Airplane mode was on, Wi-Fi off and Android reported no default network before and after testing.

The new GuideChatTest used the real assistant screen, Room guide and installed local engine with temporary chat history. It checked the Puri spending limit, Hindi and Hinglish waterfall answers, expandable guide sources and a streamed follow-up. GuideTest and PlannerUiTest covered retrieval, model inference, opening the existing journal, ranking and an isolated edit/save. The debug app was updated in place. Both Lite files remained present. No credits used.

CP7D phone verification is complete. General arithmetic and unsupported claims remain open before paid training. Keep the exposed challenge as a regression set.

## CP7D · Lite baseline and direct guide answers · 16 December 2026

The unchanged desktop Lite model met one of 18 supplemental rubrics in full. One additional reply was partially correct. This small stress test exposed unsupported accessibility and live information, invented names and unreliable arithmetic. See [the scoring notes](YATRALM.md) before interpreting the results.

Android now uses structured guide data for a narrow set of first-turn waterfall and vegetarian itinerary requests in English, Hindi and Hinglish. It computes whole-rupee daily spending limits and preserves guide cards. Other conversations still use the selected local model. No model weights, credentials, saved trips or training rows changed. No credits used.

The debug APK built offline. All 22 Android JVM tests and 56 Python tests passed. The holdout audit passed and all 18 exported prompts matched the recorded hashes. ADB reported no connected phone.

Next, verify both paths on the A001 and develop general budget and uncertainty handling using separate development cases. The 18 scenarios have been inspected and should remain a regression set. Reserve fresh blind examples for later evaluation. CP7D remains open.

## CP7D · Supplemental evaluation and offline prompt comparison · 16 December 2026

Added 18 assistant-authored challenge prompts, six per language, separate from the frozen 72 validation and 180 evaluation rows. All 18 masked patterns are distinct and passed the overlap audit. Five new numerical rubrics checked. Curation reproduced the same 1,104 conversations (66 owner-approved and 1,038 assistant-screened). All 56 Python tests passed.

Completed 16 local desktop generations on development cases only. Extra instructions still produced unsupported details. Keep Lite and the existing app prompt. No upload, training or credit use. The new cases remain unscored. Independent semantic review remains open.


## CP7D · A001 2B comparison completed

All 12 local generations succeeded. See docs/YATRALM.md for measurements. Keep 0.8B Q4. The live provider list still omits 0.8B. Both test copies of 2B were removed from the phone. No credits used. The 1,104-row local pool remains unchanged.

The frozen holdout audit found no masked prompt overlap with the curated pool or CP4C fixtures. It checked 36 numerical rubrics and all translation groups. The 180 evaluation prompts represent only 15 task families and 45 masked patterns. Independent semantic review is outstanding.


## CP7D · Delegated review and local export

The owner delegated further review to Codex. The assistant reviewed the templates and screened individual rows programmatically. No more manual batch approvals are needed. The 66 owner-approved conversations remain unchanged. From 1,180 candidates plus 108 new grounded exercises, 184 repeated variants were set aside. The local selection contains 1,104 rows (369 English, 367 Hindi, 368 Hinglish), including 585 revised rows and 398 conversation patterns after masking names and numbers. All 53 local tests passed.

The private curation-a5d44d2c1a96 folder contains the draft export and audit. Nothing new was uploaded or charged. Validation and evaluation remain separate. Their 72 and 180 prompts reduce to 18 and 45 masked patterns respectively. They still need independent evaluation review. The connected Adaption runtime did not list Qwen/Qwen3.5-0.8B despite the planning table. No substitute model was selected. CP8 remains blocked pending runtime support, export compatibility and eligibility checks.

> Continue CP7D from ai-lab/scripts/curate.py. Do not ask the owner to review individual training examples. Preserve the pilot, original ledgers and frozen holdouts. Recheck the live provider model list and investigate mobile-compatible alternatives locally if necessary. Never let the provider auto-select a model. Report actual spend separately from estimates.

## CP7D · Batches 5 and 6 approved, batch 7 ready

The owner approved all 24 examples from batches 5 and 6. The verified private export contains 66 unique conversations, 22 per language. Batch 7 replaces 30 unapproved single-turn templates in the proposed pool. Its 30 decisions remain pending. The working pool contains 1,180 rows with 355 masked patterns. No uploads or spending this round.

> Continue CP7D from the numbered Batch 7 feedback. Keep unreviewed rows pending, preserve the 66 approved conversations and protect the held-out splits. Verify the resulting export before considering any provider work.

## CP7D · Meal draft review

42 approved conversations unchanged. B5 and B6 each have 12 pending decisions. The working pool now contains 1,180 candidates across 325 masked patterns after replacing 12 meal examples and setting aside 59 repetitive variants. Retain all source snapshots. No uploads or credit use.

> Continue CP7D using numbered feedback from the separate Batch 5 and Batch 6 review pages. Preserve the approved pilot, apply decisions only to reviewed IDs, rebuild and verify the export and run tests. Keep held-out data separate.

## CP7D · Batch 4 complete, batch 5 ready

The owner approved revised B4.1 including reuse rights. The private export holds 42 approved conversations, 14 per opening language. Batch 5 adds 12 pending conversations for 1,239 candidates and 337 masked conversation patterns. No new Adaption spend or uploads. Training has not started.

> Continue CP7D with Batch 5 feedback. Record only explicit approvals and preserve edited versions. Rebuild the review page and verify the export excludes pending rows. Keep the pilot originals, held-out splits and Yatri's conversational style.

## CP7D · Batch 4 feedback

B4.2–B4.12 approved. Revised B4.1 counts four travellers without asking for a redundant headcount. It remains pending. The local export contains 41 approved conversations (14 English, 14 Hindi, 13 Hinglish). No upload or credit use in this revision.

## CP7D · Batches 2 and 3 approved, batch 4 ready

The owner cleared revised B2.17 and B3.3 for optimization, training and reuse. The local export now has 30 approved conversations, ten per opening language. The working pool has 1,227 candidates including 12 pending batch 4 dialogues. Counting replacements once gives 325 patterns after masking place names and numbers. No new provider jobs. Approval alone does not establish training eligibility.

> Continue CP7D using private/review-now.html feedback on B4.1–B4.12. Keep the 30 approvals unchanged. Preserve the holdouts and version edits separately. Recheck language balance, duplicates and arithmetic, then report remaining manual steps.

## CP7D · Owner review recorded

17 batch 2 conversations and 5 batch 3 replacements were approved for optimization, training and reuse. Together with the pilot this gives 28 approved originals. Only B2.17 (ask for the destination without suggesting one) and B3.3 (let the traveller choose a dish) await review in this round. No upload or training occurred. Provider eligibility is still unverified.

> Continue CP7D after the two edits are reviewed. Keep destination questions neutral and tailor meal examples to traveller preferences. Use the current ledgers in ai-lab/README.md. Rebuild the approved subset, keep replacements separate from parents and preserve the held-out splits.

## CP7D · Combined review

Open ai-lab/private/review-now.html for the eight outstanding wording checks. Sixteen additional rows have wording feedback only. Six original pilot conversations remain approved. The proposed pool has 1,215 candidates with 313 distinct patterns after masking numbers and catalogue names. Batch 3 replaces six existing rows. No new Adaption jobs.

> Continue CP7D from the combined review feedback. Apply only explicit approvals with reuse clearance. Keep revised text versioned, protect the held-out splits, and count replacements once. Regenerate the review page, run tests and report outstanding decisions.

## CP7D · Batch 2 revisions and batch 3

Only 11 (Puri beach conditions) and 17 (Agra travel time) changed. The other 16 were confirmed correct. Batch 2 reuse rights remain unrecorded. Six previously approved pilot conversations are unchanged. Batch 3 proposes six replacements for existing candidates. No uploads or spending.

> Continue CP7D using batch2-v2-review.md and batch3-review.md in ai-lab/private. Apply numbered feedback, preserve parent IDs and count only approved rows with cleared rights. Keep held-out data separate.

## CP7D · Review batch 2 ready

Yatri keeps the original conversational style. Six original examples remain approved. The new batch adds 18 pending conversations with three exchanges each across six training destinations and three languages. No Adaption calls or credit use for this batch. Check ai-lab/private/batch2-review.md and record decisions by number. Do not promote unreviewed rows or Adaption rewrites.

> Continue CP7D with batch 2 feedback. Preserve the approved pilot, apply edits to a new version, record only explicit approvals and check the held-out splits. Keep Yatri concise and conversational. Report remaining review work, test results and credit usage.

## CP7D · 16 December 2026 · Two six-row pilots completed

The project owner approved six examples including reuse rights. v2.3 applies their two first-reply edits. The Adaption connector processed six rows twice at one estimated credit each. Actual debit and remaining balance are unverified. The short configuration reduced final replies from 170–760 words to 28–41. Unsupported specifics in 3 and 6 and lost constraints elsewhere prevent promoting rewrites. Keep the six originals. See ai-lab/private/cp7d-findings.md. All 21 local tests passed. No AutoScientist training or full-pool upload occurred.

> Continue CP7D from v2.3. Review the private pilot findings. Preserve six approved originals and the two edits. Prepare a diverse next review batch from the remaining candidates, de-duplicate similar patterns, protect held-out data and avoid another automatic answer rewrite. Check provider eligibility before CP8 and report costs and manual steps.

## CP7D · Six-example estimate prepared

The user supplied a screenshot of one account balance. The account used for the API call has not been verified. Adaption SDK 0.21.0 is installed in .gradle/cp7-env. All 18 local tests passed including simulated quote and retry checks. No live upload or estimate yet. Review ai-lab/private/pilot-review.md and record explicit decisions before using estimate.py. Keep the key out of chat and use the same account on retries.

## CP7C corrections and CP7D preparation · 16 December 2026

v2.2 replaces all 41 flagged rows, preserves 1,156 unchanged rows and passes the automated screen. Sixteen tests passed. All candidates still need review. The local messages-only pilot selector produced zero eligible rows. No upload, paid job or training was started.

> Continue CP7D with ai-lab/README.md. Verify the selected organization and available credits, check v2.2 decisions, run repair.py and estimate a reviewed Adaptive Data pilot. Preserve both held-out splits. Keep the app offline and report actual spend and manual requirements.

## CP7C · 16 December 2026 · Automated screening complete, review pending

The local screen found 273 prompt patterns among 1,197 candidates after replacing catalogue names and numbers. No masked prompt matched the held-out or CP4C prompts. 41 candidates need priority review. All training and evaluation decisions remain pending. Twelve tests passed. Adaption has a linked account with read/write scopes, but this session could not call its dataset tools. Balance and cost are unverified. No uploads or spending.

> Continue CP7C. Verify Adaption using list_datasets in the new session, then inspect the local CP7C review queue and prepare corrections in a separate version. Preserve reviews and holdouts. Check eligibility and estimated cost before paid processing.

## CP7B · 16 December 2026 · Local diversification complete

Active v2.1 has 1,197 synthetic training candidates, 399 per language. The 720 two-exchange dialogues include 324 without budgets. Standalone arithmetic fell from 540 to 45. There are 1,137 distinct normalized final answers. Ten tests passed. The 72 validation and 180 evaluation records remain byte-identical. No approvals, uploads, credit use or training yet. Reused patterns still need human review.

> Continue CP7C in YatraAI. Read ai-lab/README.md and docs/YATRALM.md. Audit v2.1 reviews and repetition, preserve held-out data and check the Adaption connection, balance and cost estimates. Credits are authorized for dataset preparation and training only. Use only rights-cleared approved training messages for the Adaptive Data pilot. Check the budget and eligibility before CP8. Keep inference offline. Report tests, spending and manual requirements.

## CP7 · 16 December 2026 · Local drafts ready for review

[Local workflow](../ai-lab/README.md) generated 1,080 training candidates, 72 validation prompts and 180 held-out prompts across English, Hindi and Hinglish. Five regression tests passed. All 1,332 normalized prompts differ, but training has only 686 distinct normalized answers across 30 families. Half the training rows are arithmetic. Expand varied multi-turn travel examples and reduce repetition before training. Zero approvals so far. No device change, upload or credit use.

Next chat prompt

> Continue CP7 locally. Read ai-lab/README.md, docs/YATRALM.md and docs/ROADMAP.md. Preserve v1, private decisions and held-out prompts. Build a more diverse v2 training pool with multi-turn itinerary revisions, check semantic overlap, test and report review coverage. Require 1,000 eligible training examples and at least 150 independently reviewed evaluation prompts before CP8. No paid processing, training, publication or uploads without explicit approval.

## CP6 · 16 December 2026 · Physical offline checks passed

CP5 passed three physical tests on A001. Installed CP6 and confirmed the existing journal opens at Room version 4. The combined run passed all seven Android tests in 19.406 seconds with airplane mode enabled, Wi-Fi off, empty IP routes and no ADB reverse mappings. Q4 answered the Agra state question with Uttar Pradesh and an Agra guide reference. Also verified Puri inference, local planning, Compose guide display and activity editing, database reopening and multilingual FTS refresh from five to ten records. The editor test uses a controlled engine and persistence tests use temporary data. 17 app JVM and 6 backend tests passed. Zero Adaption usage. Local workspace only.

New guides cover Agra, Varanasi, Udaipur, Mysuru and Amritsar. Guide.kt holds the sources and review date. Aliases identify destinations in English, Hindi and mixed queries. Coverage is limited to listed aliases and three retrieved places. The guide citation identifies the consulted reference, without verifying generated prices or every model claim. Turn off airplane mode and disconnect USB after verification.

### Current handoff

> Continue Yatra AI at CP7. Read README.md, docs/PROGRESS.md, ROADMAP.md and YATRALM.md. Prepare local dataset schemas, review rules, provenance tracking, split and duplicate checks and a separate evaluation set. Target 1,000 eligible training examples and at least 150 held-out prompts. Preserve offline Q4 and the existing journal. Keep all work local and obtain explicit approval before Adaptive Data, training, credit use or publication. Test and update documentation, report manual requirements and include a CP8 handoff.

## CP5 · 16 December 2026 · Offline planner implemented

Assistant and My Trips open an editable 1–7 day plan. YatraLM ranks a bounded list of local guide stops when coverage permits. Kotlin groups selections by day and calculates whole-rupee totals. Initial allowances of ₹600 per day and ₹1,000 per night are illustrative. Review costs, add fares, revise days and budget with short phrases, then save explicitly. Changing the number of days adjusts standard nights and preserves retained edits. Shortening requires confirmation. Room 4 stores the validated draft on a stable trip ID and keeps completion status. Existing trips without itineraries remain supported.

Debug build, 17 Android JVM tests, 6 backend tests and three Pixel 3a instrumentation tests passed. Verified Q4 ranking for Puri on a 4 GB emulator, Compose editing and saving with a controlled engine, and updated trip persistence after reopening Room. The 2 GB emulator triggered the memory guard. The 4 GB emulator showed a transient Android System UI timeout during manual startup, recovered and opened the editor from My Trips. Physical CP5 verification pending. Local changes only. No Adaption spent.

### Current handoff

> Continue Yatra AI with CP6. Read README.md and docs/PROGRESS.md, ARCHITECTURE.md, ROADMAP.md and YATRALM.md. Check CP5 on a connected phone if available. Expand offline Indian travel knowledge with reviewed dated sources and citations, unify the planner and FTS guide catalogue, test multilingual retrieval and validate offline itinerary edits after restart. Keep local Q4, saved data and forest UI. No cloud fallback or Adaption spending. Build and test, update docs and report progress, manual requirements and a CP7 handoff.

## CP4C · 16 December 2026 · Keep Lite Q4

**Pretrained Lite checkpoint complete.** The no-MTP Q4 conversion matched the host digest in app cache and passed the Android JNI smoke test on A001, returning Odisha. The test removed the temporary file. Both catalogue models remain installed, with Q4 selected. Public base conversion does not establish adapter compatibility or authorize training.

### Current continuation prompt

> Continue Yatra AI at CP5. Read README.md, docs/PROGRESS.md, YATRALM.md, ARCHITECTURE.md and ROADMAP.md. Retain Q4_K_M and the optional Q5 model. Implement offline structured itinerary generation, validation, deterministic Kotlin INR budget calculations, revisions, editable activity trails and Room persistence. Handle missing or invalid output explicitly. Preserve the journal, animation and saved data. Do not use Adaption credits or auto-route to cloud. Build, test and document progress, remaining manual checks and a CP6 handoff. Keep changes local unless I request publication.

The [idle control](../ai-lab/evaluations/cp4c-idle.csv) completed in 900.774 s with the same wake lock and no generation. Charge fell from 72% to 71% (50.67 mAh) and battery temperature fell from 37 to 31 °C. The earlier 901.345 s Q4 workload used 202.68 mAh. The observed difference was 152.01 mAh over about 15 minutes. Initial temperature, charge level and background activity were not matched. This is an approximate contrast between two whole-device runs, not a per-chat energy estimate.

Collected all 12 response records from the A001 despite losing the ADB exit status. The [paired comparison](YATRALM.md) favors Q4 for this device. Q5 is available as an optional model in History. Q4 remains the default recommendation. The public Q5 download resumed from 1 MiB on the PC and passed the pinned checksum on both devices. The app's public HTTPS resume path still needs a separate Android network test.

The Android build and 14 app JVM tests plus 6 backend tests passed. Local inference checks memory headroom and stops short phrase loops. The memory thresholds were tested with synthetic inputs. Avoid claiming physical low-memory recovery or comprehensive factual reliability. No cloud inference, training or paid preparation ran. Pro is deferred for RAM and Llama for template and license requirements.

## CP4B · Sustained physical run complete · 16 December 2026

The [A001 raw measurements](../ai-lab/evaluations/cp4b-arm64.csv) cover 901.345 seconds unplugged with Q4_K_M, 76 full generations and 9,728 tokens. The same local Puri prompt ran repeatedly with a 128-token limit and fresh model load. Mean first output 3.748 seconds. Weighted decode 16.13 tokens/s excluding prefill and model load. First three 15.94 and last three 17.04 tokens/s. Largest first-token PSS sample 761.8 MiB. Sampling differs from the multilingual run. The final partial call was excluded from rates.

Battery 43% → 39%, charge counter delta 202.68 mAh, battery sensor 34 → 37 °C, max thermal status 1. No matched idle measurement, so this is whole-device usage. The sustained run did not enforce airplane mode. The earlier offline proof did. No cloud inference or training. Device checks passed for this Lite baseline. Outstanding release checks include public CDN resume, low-memory recovery, matched idle consumption and broader quality testing. No training clearance.

### Current handoff

> Continue Yatra AI from the CP4B physical results. Read docs/PROGRESS.md and docs/YATRALM.md. Start CP4C with a controlled Lite Q4 versus Q5 comparison on the same prompts and device. Preserve the installed Q4 and user journal. Address remaining CP4B public CDN and memory-pressure checks, compare against idle before attributing battery use, and evaluate Hindi and Hinglish accuracy. Never use Adaption credits, train or auto-route to cloud. Report progress, manual requirements and the next prompt.

## CP4B · USB follow-up · 16 December 2026

Verified Q4 through the real Android document picker, the app's success state and an independent SHA-256. Sent a local Puri question and confirmed the same Odisha reply and guide label in History after force-stop and cold launch. This leaves one labeled CP4B test conversation. Reopened a temporary Room journal with chat and completed trip intact.

ModelTransferTest now drops a real loopback HTTP connection after 1 MiB, checks the next Range header and streams the remainder from an on-device copy. Verified a successful replacement of a stale catalogue entry after a rejected corrupt replacement in isolated storage. The production connector still requires HTTPS. The test covers Android networking without downloading 532 MB over mobile data. Public CDN redirects and network-specific behavior remain untested.

## CP4B · Physical ARM64 baseline · 16 December 2026

Android 16 A001, 7,581,596 KiB RAM. Installed debug and instrumentation APKs over USB. Verified Q4_K_M SHA-256 on phone. No Adaption calls. Airplane mode on, Wi-Fi off, no route. LocalPersistenceTest reopened a temporary Room database with a completed trip and local chat intact. ModelTransferTest passed using isolated storage and a simulated connection. A partial transfer in app storage became a verified full model, but the exact transfer path was not confirmed. A second verified GGUF is in Downloads.

| Baseline, 96-token cap | First output | Approx. decode tokens/s | Max sampled PSS KiB |
| --- | ---: | ---: | ---: |
| English Puri | 3.268 s | 8.86 | 1043698 |
| Hindi Jaipur | 4.127 s | 6.50 | 1043018 |
| Hinglish Meghalaya | 5.140 s | 6.86 | 1034929 |

PhoneBenchmark completed in 54.505 s. OfflineProof returned Odisha with first output at 3.063 s. Battery sensor 35 → 36 °C, thermal status 0 → 1. USB power and unchanged charge counter invalidate drain estimates. The benchmark includes per-token PSS sampling overhead, model reload and a short fixed output limit. No steady-state or 15-minute thermal conclusions. Hindi place names were incorrect and Hinglish confused Sohra with a waterfall.

### Physical follow-up and current handoff

Added name-preservation and local grounding instructions. Rebuilt, all 12 JVM tests passed. Reinstalled and reran on A001, still airplane mode on and Wi-Fi off. English, Hindi and Hinglish generated 96, 45 and 28 tokens respectively. First output 6.542, 4.631 and 4.698 s. Approximate decode 10.18, 10.67 and 10.90 tokens/s. Highest sampled PSS 915789 KiB. Battery 36 °C before and after. Different output lengths preclude a speedup claim. Meghalaya correctly named Nohkalikai Falls near Sohra. Hindi preserved more names but added an unsupported location claim. Puri added an unverified resort. CP4B remains open.

> Continue CP4B from the physical A001 results. Read docs/PROGRESS.md, YATRALM.md and SETUP.md. Preserve the offline model and journal. Test real file picker import, download resume and updates in isolated storage, validate UI history after restart, improve factual grounding and arrange a supervised unplugged battery and thermal test. Keep all inference local. No Adaption credits or training. Report results, manual steps and a handoff.

## CP4B · Earlier emulator run · 16 December 2026

No Adaption usage. Debug and test APKs built. All 12 JVM tests passed. ModelTransferTest passed on emulator-5554 with a simulated HTTPS stream backed by real Q4 bytes in isolated storage. Covered an interrupted transfer, resume, progress, verification, selection, outdated digest detection, rejection of a corrupt replacement, original file integrity and deletion. JVM checks cover invalid ranges, full restart and storage reserve. Real network transfers, Android picker import and successful catalogue upgrade remain unverified.

PhoneBenchmark ran in airplane mode with Wi-Fi off on the x86_64 emulator. Three prompts reached the 96-token test cap in 51.6 seconds total. Approximate decode includes sampling overhead.

| Prompt | First output | Tokens/s | Sampled max PSS KiB |
| --- | ---: | ---: | ---: |
| English Puri | 6.948 s | 8.39 | 763094 |
| Hindi Jaipur | 4.213 s | 9.28 | 767195 |
| Hinglish Meghalaya | 5.278 s | 9.90 | 766857 |

Generation passed, quality needs work. The English itinerary was truncated. Hindi misidentified Hawa Mahal as a temple. Hinglish repeated and confused Sohra with a waterfall. Do not treat these as verified advice. No physical phone was connected. No battery or thermal conclusions.

### Next chat

> Continue Yatra AI CP4B. Read docs/PROGRESS.md, SETUP.md and YATRALM.md. Check the authorized USB phone with ai-lab/phone-test.ps1. Test Q4 import, offline benchmark, conversation and trip persistence. Separate physical data from emulator results. Exercise real download interruption and recovery, address Hindi and Hinglish grounding failures and measure sustained energy and heat before CP4C. Never use Adaption credits, train or switch to cloud. Update docs and report tests, manual steps and a handoff.

## CP4A · 15 December 2026 · Offline Android proof passed

This supersedes the previous live API handoff. CP4B physical benchmarks and transfer validation are next. No cloud inference, paid training or Adaptive Data processing during CP4A. Ktor is optional.

- Built debug and instrumentation APKs plus CPU llama.cpp JNI libraries for x86_64 and arm64-v8a. Nine app JVM tests passed. Staged Qwen3.5-0.8B Q4_K_M (532,517,120 bytes) via ADB into private storage. SHA-256 matched on Windows and Android.
- On a 2 GB x86_64 Android emulator, airplane mode on, Wi-Fi off, no IP route or ADB reverse mapping, no provider key supplied to the app, OfflineProof passed. Puri FTS lookup and a one-word question produced Odisha. Two tokens in 8.332 seconds including load and prefill, first token at 7.960 seconds, PSS sampled at 757,114 KiB. Too short for sustained decode speed. A separate airplane-mode UI send displayed Odisha and Offline guide consulted · Puri. Restored connectivity.
- Limits include a five-place guide, short context, per-turn reload, foreground transfers, catalogue updates via app releases and a single factual smoke question. Q5 and ARM64 execution, installer, update paths, damaged files, memory limits, sustained speed, battery, heat and broader quality remain unverified. Structured generated trip saving is CP5. No trained checkpoint exists. See [YatraLM](YATRALM.md).
- Connect a physical ARM64 test device with USB debugging or follow [setup](SETUP.md#yatralm-lite). The emulator has Q4 selected. No Adaption setup needed.

### Earlier CP4A continuation prompt

> Continue Yatra AI from CP4B. Read README.md and docs/ including YATRALM.md. Keep local chat independent of Ktor and never auto-fallback to cloud. Verify installation, interruption, checksum rejection, storage, updates, deletion and selection. Benchmark pretrained Lite on a connected ARM64 phone in airplane mode, including sustained decode speed, memory, energy, thermal behavior, multilingual quality, history and trip persistence. Distinguish emulator and phone results. Preserve the forest UI and data. Do not spend credits or process training data. Run tests, update documentation and report progress, manual work and next prompt.

## Earlier checkpoints · historical handoffs

## CP4 · December 15, 2026

**Implemented and locally verified. Account verification pending.** CP0 through CP3 complete. No billable inference was run.

- Added backend Adaption.kt, run-live.ps1 and AdaptionTest.kt. Updated Server.kt, backend dependencies and tests, ChatClient, Samples, Chat, YatraViewModel, YatraDatabase, Room schema 3, SampleChatTest and setup, architecture, API and README documentation.
- Opt-in live mode supports an existing stack or hosted model. The default model is gemma-4-26b-a4b-it. Instructions cover general questions, Indian travel and English, Hindi and Hinglish. Room saves completed turns. Live requests replay up to four recent pairs. Samples stay separate.
- Debug APK and server distribution built. Six Android JVM tests and six backend tests passed. Simulated SSE covered Hindi text, stack selection, history, disabled mode and authentication failure. Emulator verified mock streaming, saved history after restart and the live entry screen. PowerShell syntax checked. The private prompt and real inference still need a user-run test.
- Follow SETUP.md CP4 steps. Check model access, usage, language and retained context. Keep credentials out of chat. Request approval before any agent-run billable activity.

### Superseded continuation prompt

> Continue Yatra AI in this folder. Read README.md and docs/, inspect CP4 and check whether I verified a real Adaption exchange. Help resolve any remaining live setup using redacted errors. Never request the key in chat or spend credits without approval. Once CP4 is verified, implement CP5 structured itinerary generation, validation, Kotlin INR calculations, revisions, editable day trails, budget interactions and Room saves. Preserve offline options, travel tree and existing data. Build, test, update docs and report progress, manual steps and a CP6 handoff.

## Archived CP3 handoff

## CP3 · December 15, 2026

**Complete. CP4 is next.** Added backend and shared Gradle modules, Server.kt, shared sample logic, ChatClient.kt, debug loopback configuration and tests. Updated Chat, Samples, YatraViewModel, Yatri animation, build files, README, architecture, roadmap, API and setup guides. A local mock provider streams scripted responses. Context is limited to the latest successful city and chats last for one process.

Debug APK and backend distribution built. Six Android JVM tests and three backend tests passed. Verified health, REST, stream, malformed requests, timeout, emulator connection failure, successful retry, cancellation during a partial response and offline sample recovery. Physical phone testing remains optional.

**Manual setup** · Start :backend:run and use adb reverse tcp:8080 tcp:8080 as described in SETUP.md. No provider key is needed for CP3.

### Next checkpoint

> Continue Yatra AI with CP4. Read README.md and docs/, inspect the current app, shared and backend modules and verify the latest official Adaption Labs documentation. Integrate the Responses API and Inference Stacks behind ChatProvider with server-only credentials, Indian travel instructions, streaming, persistent conversation context, retries, cancellation and accurate Yatri states. Preserve mock and offline options, Room data and navigation. Obtain approval before billable calls. Build and test both sides, update documentation and report progress, limitations, manual setup and a copyable CP5 prompt.

## Archived CP2C handoff

## CP2C · December 15, 2026

**Complete · CP2 stages 3 of 3.** Next is CP3. The assistant still runs scripted conversations.

- Added personal journeys, explicit completion and undo in My Trips. Room schema 2 preserves old summaries as upcoming. The six supported destinations are Puri, Darjeeling, Jaipur, Manali, Varanasi and Panaji. Each new record gets its own ID. Sample bookmarks remain outside progress.
- Explore and Profile show a five-stage tree. Tapping it reveals milestones. Profile shows six possible awards and one stamp per completed state. Repeated visits count toward trips. Undo recalculates awards.
- Updated MainActivity, YatraApp, YatraViewModel, SavedTripsRepository, YatraDatabase, SavedTrip, FoundationScreens, Journal and the exported schema. Added TravelTree.kt and TravelProgressTest.kt. Updated README, architecture, setup, motion guidelines and this log.
- Debug build and five JVM tests passed. Verified a seeded v1 Puri record survived the upgrade, completion and undo, a new Darjeeling journey, regional awards, sunset scenery and 140% font scale on a read-only API 36 Pixel 3a emulator.
- Emulator gfxinfo recorded 64 of 265 janky frames before tuning and 40 of 281 in a second navigation run after tuning. P90 frame times were 48 and 46 ms. Workloads differed. Physical-device smoothness, tablet layouts, other sky periods and TalkBack remain unverified.

**Manual setup** · None. See SETUP.md for acceptance steps. Check motion on a physical phone when available.

### Next checkpoint

> Continue Yatra AI with CP3 in this folder. Read docs/PROGRESS.md, ARCHITECTURE.md, ROADMAP.md, API.md, SETUP.md, DESIGN_SYSTEM.md and ANIMATION_GUIDELINES.md under docs/. Inspect the existing app and backend scaffold. Implement a local Kotlin Ktor server with GET /health, POST /v1/chat and POST /v1/chat/stream, a replaceable mock AI provider, validation, error handling and cancellation. Connect the Android Assistant with Ktor Client, keep mock output labelled and preserve CP2C navigation, journal data, themes and reduced motion. Verify official documentation, build and test both modules and check emulator connectivity. Keep secrets server-side. Update the docs and report checkpoint progress, limitations, exact manual steps and a copyable CP4 prompt. Get approval before paid processing or publishing.

## Archived CP2B handoff

## CP2B · December 15, 2026

**CP2B complete** · Two of three CP2 stages delivered. CP2C is next.

### Changes

- MainActivity, YatraApp, YatraViewModel and PreferencesRepository now coordinate launch, onboarding, navigation and preferences. Profile can replay the tour. The Explore filter persists across restarts.
- Welcome.kt, FoundationScreens.kt, Chat.kt, JournalPages.kt and Samples.kt add the illustrated tour, discovery, destination details, scripted chat, conversation history, sample plans, journal views and INR breakdowns.
- Added three offline JPEGs in drawable-nodpi. Each plan links to its Commons photograph and licence. Added SampleChatTest.kt and updated README, architecture and setup.
- Sample bookmarks persist separately in Preferences DataStore. Real trip summaries continue to come from Room. Session history belongs to the activity ViewModel. No live AI, verified fares or cloud accounts are involved.

### Verification and manual review

Debug build and three JVM tests passed. On a read-only API 36 Pixel 3a, inspected the welcome scenes, Explore, the Puri response, day cards, budget, session history and saved sample after restart. The first Puri asset looked soft at full width and was replaced with a larger sunrise photograph. Verified the updated image, list and timeline switch, Profile, and dark-mode discovery and destination details.

**Setup required** · None. Run app, finish the introduction and try Puri for ₹5,000 followed by Mountains instead. Open the sample plan, save it and restart. In My Trips switch to Timeline. Review dark mode and larger text on your own device. The tree is illustrative until CP2C.

### Next checkpoint

> Continue Yatra AI with CP2C. Read docs/PROGRESS.md, docs/ROADMAP.md, docs/ARCHITECTURE.md, docs/DESIGN_SYSTEM.md and docs/ANIMATION_GUIDELINES.md. Implement the interactive living tree, separate saved and completed journeys, regional stamps, achievements, time-aware landscapes and responsive motion. Keep demo data distinct from real records. Verify persistence, accessibility and performance, inspect emulator screenshots, update documentation and report checkpoint status, required manual setup and the CP3 prompt.

## Archived CP2A handoff

## CP2A · December 15, 2026

**CP2A complete** · Visual design system and navigation. CP0 and CP1 are complete. CP2 is split into three stages. CP2B follows this stage.

### Implemented

- Updated the project README, architecture, roadmap and setup. Added DESIGN_SYSTEM.md and ANIMATION_GUIDELINES.md.
- Updated ui/theme, MainActivity, YatraApp, FoundationScreens, YatraViewModel and PreferencesRepository. Explore keeps the previous home route. DataStore persists motion and appearance separately.
- Added core/designsystem/Journal.kt, Compose previews, local Nunito and DM Sans with licenses, original tea valley and Yatri artwork, navigation icons and strings. The valley represents one illustrated scene. Yatri breathes on active screens and the journal trail draws on entry.
- The Assistant remains a preview. My Trips reads the existing Room database. Full mock planning is CP2B. Interactive tree progression and performance testing are CP2C.

### Verification

Debug assembly and the single starter JVM test passed. On a read-only API 36 Pixel 3a emulator, inspected all four tabs, checked the Plan a trip action and Room empty state, adjusted heading weight and verified Dark and Reduce motion after process restart. Primary text and button contrast ratios are in DESIGN_SYSTEM.md. Physical device, large text, TalkBack and frame timing checks remain for later stages.

### Manual setup and review

No new installation or credentials required. Run app in Android Studio. Check Explore, Plan a trip, My Trips and Profile. Try both themes, enable Reduce motion and relaunch. Review the artwork and legibility on your own device.

### Next checkpoint

> Continue Yatra AI with CP2B. Read the checkpoint and design documents in docs/. Build the launch, onboarding and complete journal UI with clearly labelled mock data, destination photos, conversation history, itinerary details and functional navigation. Preserve CP2A and local preferences. Build, inspect emulator screenshots, fix issues and report checkpoint status, manual setup, tests and the CP2C prompt.

## Archived handoffs

## CP0 and CP1 · December 15, 2026

### Completed work

- Inspected the Android Studio starter project. Kept the root `app` module, application ID `com.yatra.ai`, minimum API 26, compile and target API 37, Android Gradle Plugin 9.5.3, Gradle wrapper 9.6.0, and the JDK 25 daemon configuration.
- Verified Android SDK Platform 37 and Build-Tools 36.0.0, Temurin 25.0.3, Git 2.51.0, and uv-managed Python 3.11.18. The default Python command reaches the Windows Store alias. Git is installed and the workspace starts without a Git repository.
- Configured Git exclusions and created the project, backend, AI lab, and checkpoint documentation.
- Added Material 3 colors and typography, four top-level Navigation Compose routes, and a Hilt ViewModel with lifecycle-aware StateFlow collection.
- Wired Profile to Preferences DataStore for system, light, and dark appearance. Wired My Trips to a versioned Room database that exposes saved trip summaries.

### Files and decisions

| Area | Files |
| --- | --- |
| Build | `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml` |
| Android entry point | `AndroidManifest.xml`, `YatraApplication.kt`, `MainActivity.kt` |
| UI | `ui/YatraApp.kt`, `ui/YatraViewModel.kt`, `ui/screens/FoundationScreens.kt`, `ui/theme/`, app strings and tab icons |
| Data | `core/database/YatraDatabase.kt`, `core/di/StorageModule.kt`, `data/repository/`, `domain/model/`, `app/schemas/` |
| Repository | `.gitignore`, `README.md`, `docs/`, `backend/`, `ai-lab/` |

The application uses the platform sans and serif fonts, so the first run is fully offline. The ViewModel exposes display state, repositories manage storage access, and the screens render state. CP2 introduces the full prototype with mock data, CP3 adds the backend, and CP5 introduces structured itineraries and trip writes.

### Verification

- Gradle assembled the debug APK and exported the version 1 Room schema. The starter JVM suite passed its one test.
- The app launched on an API 36 Pixel 3a emulator. The smoke test opened Assistant through the Home action, opened My Trips and found its empty state, then changed the Profile appearance and confirmed it persisted after a process restart.
- The default Android Lint run stalled in `BidiSpoofing`. A local validation run omitted that detector and completed with zero errors and two dependency-update warnings for the existing Activity Compose and Kotlin Compose plugin pins. A separate scan of `app/src` found no bidirectional Unicode control characters. The project keeps the default lint configuration.

### Manual acceptance

In Android Studio, sync the project, select the `app` run configuration, and use an existing virtual device or connect a phone. From Home, tap **Plan a trip** and confirm Assistant opens. Open **My Trips** and confirm the empty state. From **Profile**, select **Dark**, relaunch, and check the setting persists. See [Windows setup](SETUP.md).

### Original CP1 handoff (superseded by CP2A)

> Continue Yatra AI with Checkpoint 2. Read docs/PROGRESS.md, docs/ARCHITECTURE.md, and docs/ROADMAP.md. Build the complete Compose UI prototype in the existing app module. Add destination photography, mock chats, destination and itinerary screens, and functional navigation. Label mock data in the UI, test light and dark themes, run the build and relevant tests, and update docs/PROGRESS.md with results and the CP3 continuation prompt.
