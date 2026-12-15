# Architecture

## CP6 shared offline guide

Guide.kt supplies ten destination records with aliases, region, ordered stop names, planning advice and a tourism URL. Kotlin maps recognized English and Devanagari words to canonical names before building a quoted SQLite FTS4 query. Search only matches the place column and uses up to three destinations. The first lookup transaction replaces the five-row guide cache. Future content updates with the same row count must also invalidate that cache. The user journal lives in a separate database.

The planner and local chat use the same records. Expandable cards show the current guide, review date and source domain without network access. A deliberate tap opens the website. References apply to guide information. Generated answers, route order and estimated costs require independent review.

## CP5 offline itineraries

Assistant and My Trips open PlanEditor with a ViewModel-owned TripPlanner. An explicit Create action sends a bounded ranking request to LocalEngine when the selected guide has enough distinct places. Kotlin validates that each option occurs once and groups the ordered stops by day. The parser also accepts daily arrays of known, unique names. Kotlin owns the day count, budget, estimates and balance. Missing models, low memory, insufficient coverage and rejected responses yield labeled editable drafts. Drafts live in memory until saved.

Room schema 4 adds nullable itinerary JSON to saved_trips via automatic migration. Existing rows keep null. Save uses an insert-if-absent and targeted update in one transaction, preserving the journey ID and completion state. Validation limits a trip to seven days, eight entries per day and whole-rupee amounts up to 9,999,999 per entry. The maximum sum fits a signed Int.

## CP4C runtime limits

Lite Q4 remains the recommended model. Under the generation mutex, check Android low-memory status and estimated headroom before model verification and load. The conservative estimate reserves the OS low-memory threshold plus the GGUF length and 192 MiB of working space. This is a heuristic and cannot guarantee allocation success. An explicit message allows retry after freeing memory. Five repetitions of a short phrase stop the current local generation. Neither path sends the prompt to Ktor or stores an incomplete turn. See [comparison and conversion](YATRALM.md).

## Offline-first routing · supersedes CP3 and CP4 defaults

Compose → DemoHistory → LocalEngine → Room GuideDatabase (SQLite FTS4) → bounded Qwen text prompt → NativeBridge → llama.cpp CPU → incremental UTF-8 replies. Completed turns stay in YatraDatabase. A local- UUID prefix preserves routing across restarts without changing existing rows. A selected Lite file makes new launches local. Without a model, scripted samples work on-device. Ktor mock and credit-bearing live mode require explicit debug selection. Local errors, missing files, cancellation and retries never choose a remote provider.

ModelStore keeps GGUF files outside backup, checks exact length and SHA-256, serializes loads and replacements, and selects only a known catalogue entry. An explicit transfer may access Hugging Face. Resume uses HTTP Range and validates the returned offset. Imports use Android's document picker. An updated app catalogue can replace matching filenames after verification. No silent model downloads. The first version uses a foreground screen and manual resume. Keep another runtime behind LocalEngine and isolate its tokenizer and prompt format.

The five-place guide is a seed, not verified live data. CP5 will validate structured local output, calculate INR totals in Kotlin and save editable plans in Room. Existing sample budgets and saved trips already work locally. CP6 adds dated evidence and a broader offline index. DataStore preferences, forest art, Yatri, achievements and tree progression require no network. Optional sync, weather, transport, booking data and web search must show unavailable or stale states offline. See [model and training decisions](YATRALM.md).

## Android foundation

```mermaid
flowchart LR
    UI["Compose screens and Navigation"] --> VM["YatraViewModel"]
    VM --> PR["PreferencesRepository"]
    VM --> TR["SavedTripsRepository"]
    PR --> DS["Preferences DataStore"]
    TR --> DB["Room saved trips table"]
```

The project keeps the Android app at `app/`. In the `com.yatra.ai` package, `ui` renders state and sends user actions, `domain/model` holds app-facing values, and `data/repository` adapts local storage. `core/database` contains the Room schema and DAO. `core/di` gives Hilt ownership of the database and preferences store so all consumers share the same instances.

The activity collects ViewModel state with Android lifecycle awareness and applies the appearance preference to Material 3. Navigation Compose keeps the four top-level routes in one back stack. The current Room schema stores a trip summary and the UI reads it as a flow. Structured trip writing and revisions arrive in CP5. Commit generated JSON schema snapshots from `app/schemas/` alongside changes so future migrations have a baseline. [Room schema export](https://developer.android.com/jetpack/androidx/releases/room#using-room-gradle-plugin)

## Historical backend boundary

CP3 introduces a local Ktor server, Ktor Client on Android, and a replaceable streaming AI provider. CP4 connects the server to Adaption. Provider keys belong in server-side configuration. The itinerary service will validate structured responses and calculate INR totals in Kotlin. Room remains the source for offline access to saved plans. Authentication and PostgreSQL sync arrive in CP9.

## Living Travel Journal

[Design system](DESIGN_SYSTEM.md) and [motion guidelines](ANIMATION_GUIDELINES.md) apply across checkpoints. Keep the existing theme in ui/theme. Share Compose illustrations, controls and motion preferences through core/designsystem. Explore uses the existing home route to preserve navigation restoration. Preferences DataStore owns reduced motion and appearance. Art and fonts ship locally.

In CP2C, derive tree growth from stable journey IDs and explicit completion status in Room. Count saved and completed journeys separately. Start with a seed, show a sprout at one save and a sapling at three. Five completions unlock a growing tree and ten a flourishing tree. Completion stages take priority. Marking an already completed trip again must avoid duplicate stamps or progress. Derive visited states and optional achievements from unique completed trips. Room auto-migration 1 to 2 adds a completed flag defaulting to false. Personal journeys use UUIDs and explicit completion writes. TravelProgress derives stamps from the supported cities and awards from distinct completed records. Undo recalculates all milestones. Saved includes completed journeys. CP9 will reconcile records by ID and recompute progression on each device.

## CP2B local prototype

The activity ViewModel owns DemoHistory for the current process. The shared JVM module holds route data, pricing and scripted answers. CP3 debug builds send the question and last successful city through ADB reverse to the local Ktor CIO server. Release builds use offline samples. The Android Ktor client reads newline-delimited events via OkHttp. Each conversation has a ViewModel-scoped job. Retry replaces the interrupted turn. CP4 validates the provider flag on successful events. Photo credits link out to Wikimedia Commons.

DataStore persists welcome completion, the Explore filter and sample bookmarks alongside appearance preferences. The sample keys are separate from Room trip IDs. Exclude samples from real completion counts and cloud synchronization. Keep the UI's sample labels until actual provider output replaces the fixtures.

## CP4

Room auto-migration 2 → 3 adds conversation_turns ordered by generated sequence with a UUID per chat. Successful turns persist with the provider mode. Cancelled and failed output remains transient. CP4 originally launched in mock mode. Reopen a saved conversation through History. Only prior completed turns in the chosen live conversation are eligible for replay. Offline fallback from live creates a separate sample chat.

The local development server accepts live requests only when explicitly started with YATRA_LIVE=1 and ADAPTION_API_KEY. ADAPTION_MODEL selects a model or an existing stack. The API key stays in the server process. Android communicates via ADB reverse. This is a local development service with no user authentication.
