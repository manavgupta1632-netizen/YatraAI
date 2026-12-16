# Roadmap

| Checkpoint | Deliverable |
| --- | --- |
| CP0 | Audit the workspace and tools, organize the repo, and document setup |
| CP1 | Establish Compose navigation, Material 3, Hilt, MVVM, Room, DataStore, typography, semantic colour tokens and motion defaults |
| CP2A | Establish the Living Travel Journal design system, original Yatri and landscape art, reusable Compose components, previews and rounded navigation |
| CP2B | Build launch and three onboarding scenes, Explore, Assistant, My Trips, Profile, history, preferences, destination and itinerary details, photo cards and clearly marked local mock conversations |
| CP2C | Finish the interactive living tree, separate saved and completed counts, achievements, regional stamps, responsive layouts, day and night scenes, dark mode polish, reduced motion and performance testing |
| CP3 | Complete · Android connected to a local Ktor backend with REST, streaming, and a mock provider |
| CP4 | Legacy cloud streaming and saved conversations. Debug only, optional and explicitly selected |
| CP4A | Pretrained YatraLM Lite Android proof. Verify GGUF, JNI, Android generation and offline Room FTS lookup before training |
| CP4B | Lite physical baseline complete including airplane-mode proof, picker import, local HTTP interruption and resume, replacement, history and unplugged run. Follow up on low memory, public CDN and idle power comparison |
| CP4C | Paired A001 comparison favors Q4. Public checkpoint converted and quantized. See [model decision](YATRALM.md). Defer Pro and Llama until memory and licensing checks pass. Verify any trained adapter independently before deployment |
| CP5 | Offline itinerary editor, local stop ranking, editable day trails, INR calculations, duration and budget revisions and Room saves. See PROGRESS.md for coverage |
| CP6 | Ten shared offline guides, Room FTS, multilingual aliases and source cards implemented. Seven combined Android tests passed on A001 in airplane mode |
| CP7 | Prepared and verified 1,104 training conversations, including 739 multi-turn examples. Keep validation separate and complete the independent review of at least 150 evaluation prompts. |
| CP8 | Training, adapter conversion and Android comparison complete. Retain Lite. Investigate Hindi and arithmetic failures, verify the exact base revision and export rights, and repeat evaluation on fresh cases in airplane mode before rollout. |
| CP8B | Next milestone. Compare adapter strengths with and without retrieved notes, expand deterministic budget handling and evaluate Hindi and Hinglish on fresh prompts before considering further training. |
| CP9 | Optionally add Firebase Authentication, PostgreSQL synchronization, account deletion and synchronization of completion events, achievements and tree progression |
| CP10 | Opt-in network services for weather, maps, live transport, booking information and web search. Never route chat to paid inference automatically |
| CP11 | Extend tests and evaluation, configure CI and Docker, optimize animations, audit accessibility, polish visuals and prepare the Cloud Run and Android release |

For each external integration, check current official documentation before implementation. Get the owner's approval before paid processing, training, publishing, or deployment. Record actual evaluation results for budget accuracy, factual correctness, itinerary completeness, instruction following, context retention, latency, and request cost.

The design brief lives in [Design system](DESIGN_SYSTEM.md) and [Animation guidelines](ANIMATION_GUIDELINES.md). Each handoff must report checkpoint status, what works, verification, remaining work, manual setup or “none”, hands-on checks and a copyable next prompt.
