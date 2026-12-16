<p align="center">
  <img src="app/src/main/res/drawable-nodpi/yatra_logo.png" width="168" alt="Yatri, a red panda beneath a forest sunrise">
</p>

# Yatra AI

Plan trips across India with an offline Android travel assistant. Yatri keeps your conversations, saved trips and travel journal on your device.

**Development snapshot · CP8** — Pretrained Lite remains the default. The experimental 2B adapter completed an [18-prompt Android comparison](ai-lab/evaluations/cp8-review.md). Arithmetic and Hindi quality need improvement before rollout. The trained weights and private training exports are excluded from this repository.

Open My Trips → Plan a trip offline to create a day-by-day itinerary, edit costs and save it on the device. Expand a destination guide to see local notes, the review date and an official tourism source. Model weights are downloaded separately. Activity costs and allowances require review before travel.

**Offline-first YatraLM** · [Installation and testing](docs/SETUP.md#yatralm-lite) · [Model selection and training gates](docs/YATRALM.md). Install a verified Lite model from onboarding or Assistant → History. The pretrained prototype runs locally. No server or API key is required. Adaption cloud chat remains an optional debug tool.

Yatra AI is a native Android assistant for planning trips in India. The Android foundation includes Explore, Assistant, My Trips, and Profile. Follow the [local server setup](docs/SETUP.md#cp3-local-chat) for streamed mock chat. Try a scripted chat about Puri, Darjeeling or Jaipur, open its itinerary and save a sample for offline reading. Completed conversations persist in Room. Follow [CP4 setup](docs/SETUP.md#cp4-live-chat) for optional live Adaption chat. Profile remembers travel interests, appearance and reduced motion. See the [Living Travel Journal design](docs/DESIGN_SYSTEM.md).

Open this folder in Android Studio and run the `app` module on a phone or emulator running API 26 or higher. See [setup](docs/SETUP.md) for the installed SDK, Java, and Gradle requirements.

| Location | Purpose |
| --- | --- |
| [app](app/) | Kotlin and Jetpack Compose Android app |
| [backend](backend/) | Local Ktor mock server |
| [ai-lab](ai-lab/) | Planned travel datasets, prompts, scripts, and evaluations |
| [docs](docs/) | Setup, architecture, API, roadmap, and checkpoint handoff |

[Architecture](docs/ARCHITECTURE.md) · [Roadmap](docs/ROADMAP.md) · [Progress](docs/PROGRESS.md) · [Backend API](docs/API.md)

Add personal journeys in My Trips. Mark a journey complete to collect a regional stamp and open Profile to inspect the living tree. Sample bookmarks are excluded from progress.
