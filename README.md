# 한글GO! — Android Native (`hangulgo-android`)

Offline-first **FinTech & Backend Korean** learning app built with **Kotlin** and **Jetpack Compose**. Part of the dual-repo native architecture paired with [`hangulgo-ios`](https://github.com/rogasper/hangulgo-ios).

## Tech Stack

- **Language & UI:** Kotlin `2.2.10` + Jetpack Compose (`BOM 2025.12.00`) + Material 3
- **Application ID / Namespace:** `com.hangulgo.app` (`minSdk = 26`, `compileSdk = 36.1`, `targetSdk = 36`)
- **Build System:** AGP `9.1.1` (Built-in Kotlin) + Gradle `9.3.1` + KSP `2.3.4`
- **Local Persistence:** Room `2.8.5` (SQLite) + Offline FSRS-6 Scheduler (`21` default weights + Anti-Backlog Freeze)
- **Audio:** Android `TextToSpeech` (`ko-KR`) with HVPT multi-voice pitch/rate profiles + `0.65x` slow playback
- **Home Screen Widget:** Jetpack Glance (`1.1.1`) responsive Small & Medium widgets with `hangulgo://` deep links
- **Serialization:** `kotlinx-serialization-json` `1.9.0`
- **Shared Seed Contract:** `app/src/main/assets/fintech_korean_seed.json` (`schema_version: "1.0.0"` — 30 FinTech cards, 5 spec sentences, 6 sound shifts, 4 HVPT profiles, 6 minimal pair drills, 10 dictations)

## Project Structure

```text
hangulgo-android/
├── build.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── assets/fintech_korean_seed.json
        │   ├── res/xml/hangulgo_widget_info.xml
        │   └── java/com/hangulgo/app/
        │       ├── MainActivity.kt
        │       ├── core/
        │       │   ├── fsrs/FSRS6Scheduler.kt
        │       │   ├── hangul/
        │       │   │   ├── HangulEngine.kt
        │       │   │   └── HangulSpecAnalyzer.kt
        │       │   ├── tts/KoreanTTSService.kt
        │       │   └── widget/WidgetSnapshotStore.kt
        │       ├── data/
        │       │   ├── local/{Entities,Daos,HangulGoDatabase}.kt
        │       │   └── seed/{SeedModels,SeedLoader,SeedRepository}.kt
        │       ├── ui/
        │       │   ├── components/MascotViews.kt
        │       │   ├── icons/HangulGoIcons.kt
        │       │   ├── screens/
        │       │   │   ├── MainTabShell.kt
        │       │   │   ├── BerandaScreen.kt
        │       │   │   ├── ModulScreen.kt
        │       │   │   ├── GlossaryScreen.kt
        │       │   │   ├── AddCustomTermDialog.kt
        │       │   │   ├── ProgresScreen.kt
        │       │   │   └── study/{StudySessionOverlay,StudyMode1Syllable,StudyMode2EarDrill,StudyMode3SpecDeconstructor,StudyMode4Dictation,FsrsReviewSessionScreen}.kt
        │       │   ├── theme/{Color,Theme,Type,NeoModifiers}.kt
        │       │   └── viewmodel/HangulGoViewModel.kt
        │       └── widget/{HangulGoWidget,HangulGoWidgetReceiver}.kt
        └── test/java/com/hangulgo/app/
            ├── ExampleUnitTest.kt
            ├── FSRS6SchedulerTest.kt
            ├── HangulEngineTest.kt
            ├── HangulGoUiStateTest.kt
            ├── HangulSpecAnalyzerTest.kt
            ├── SeedLoaderTest.kt
            ├── SeedMappingAndDesignSystemTest.kt
            └── WidgetSnapshotStoreTest.kt
```

## Getting Started

1. **Run Unit Tests & Build Debug APK:**
   ```bash
   ./gradlew :app:testDebugUnitTest :app:assembleDebug
   ```
2. **Sync Shared Seed JSON** (after editing `../shared-design/fintech_korean_seed.json`):
   ```bash
   ../shared-design/sync-seed.sh
   ```

## Implementation Roadmap

- [x] **Phase 1:** Standardized `com.hangulgo.app` (`minSdk = 26`), Room + KSP + Kotlinx Serialization setup, Neo-Brutalist theme tokens, `HangulEngine`, `SeedLoader`, unit tests.
- [x] **Step A1:** `FSRS6Scheduler`, `HangulSpecAnalyzer`, `KoreanTTSService` (`ko-KR` HVPT), Room database (`Entities`, `Daos`, `HangulGoDatabase`), idempotent `SeedRepository`.
- [x] **Step A2:** Neo-Brutalist Compose Design System (`neoStickerCard`, `neoStickerPill`, `PeekableRomanizationText`), 20 custom `ImageVector` icons (`HangulGoIcons`, zero system emojis), 3 original brand mascots (`MascotSyllableBot`, `MascotBatchimStack`, `MascotSpecChip`).
- [x] **Step A3:** `HangulGoViewModel`, `MainTabShell` (unclipped Floating Dark Pill Dock), `BerandaScreen`, `ModulScreen`, `GlossaryScreen` (+ `AddCustomTermDialog` & `Import Spec` Lexical Coverage Meter), `ProgresScreen`.
- [x] **Step A4:** 4 interactive study modes (`StudyMode1Syllable`–`StudyMode4Dictation`), `StudySessionOverlay`, and `FsrsReviewSessionScreen` (`Again`/`Hard`/`Good`/`Easy` + interval previews).
- [x] **Step A5:** Jetpack Glance Home Screen Widget (`HangulGoWidget` + `HangulGoWidgetReceiver`), `WidgetSnapshotStore`, and `hangulgo://` deep links.
