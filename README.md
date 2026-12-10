# 한글GO! — Android Native (`hangulgo-android`)

Offline-first **FinTech & Backend Korean** learning app built with **Kotlin** and **Jetpack Compose**. Part of the dual-repo native architecture paired with [`hangulgo-ios`](https://github.com/rogasper/hangulgo-ios).

## Tech Stack

- **Language & UI:** Kotlin `2.2.10` + Jetpack Compose (`BOM 2025.12.00`) + Material 3
- **Application ID / Namespace:** `com.hangulgo.app` (`minSdk = 26`, `compileSdk = 36.1`, `targetSdk = 36`)
- **Build System:** AGP `9.1.1` (Built-in Kotlin) + Gradle `9.3.1` + KSP `2.3.4`
- **Local Persistence (Planned Phase 2+):** Room `2.8.5` (SQLite) + FSRS-6 Scheduler
- **Serialization:** `kotlinx-serialization-json` `1.9.0`
- **Shared Seed Contract:** `app/src/main/assets/fintech_korean_seed.json` (`schema_version: "1.0.0"`)

## Project Structure

```text
hangulgo-android/
├── build.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── assets/fintech_korean_seed.json
        │   └── java/com/hangulgo/app/
        │       ├── MainActivity.kt
        │       ├── core/hangul/HangulEngine.kt
        │       ├── data/seed/
        │       │   ├── SeedModels.kt
        │       │   └── SeedLoader.kt
        │       └── ui/theme/
        │           ├── Color.kt
        │           ├── Theme.kt
        │           └── Type.kt
        └── test/java/com/hangulgo/app/
            ├── ExampleUnitTest.kt
            ├── HangulEngineTest.kt
            └── SeedLoaderTest.kt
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
- [ ] **Phase 2+ (Queued after iOS MVP):** FSRS-6 Room persistence, Android `TextToSpeech` (`ko-KR`) HVPT wrapper, 2px `ImageVector` icon set, 4 tabs & 4 interactive study modes, Jetpack Glance widget.
