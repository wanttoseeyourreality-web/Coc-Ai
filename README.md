# CoC AI Companion

An Android companion for Clash of Clans that helps players review screenshots, identify Town Hall levels, assess visible base layouts, and plan attacks manually.

## Product direction
- Android-first: Kotlin + Jetpack Compose.
- Supports TH1–TH19 through data-driven profiles.
- Screenshot import from the device gallery.
- Manual Town Hall override in the first MVP. Automatic detection will be added only after a model is trained and evaluated.
- Planned modules: loot OCR, base recognition, defensive risk assessment, and attack suggestions.
- Local-first storage; Room will be introduced with analysis history.

## Fair-play boundary
This is an analysis companion, not a gameplay bot. It will not automate opponent searching, tapping, troop deployment, attack execution, or farming loops in the live game. Players remain in control of gameplay. Respect Supercell's terms and Fair Play policy.

## Current MVP
The first milestone establishes the Android app, screenshot selection, a TH1–TH19 selector, and an honest analysis placeholder. No AI model is bundled yet. Automatic Town Hall detection and base analysis are not available yet.

## Build
Open the repository in Android Studio, allow Gradle sync, and run the app configuration on an Android device or emulator.
- Minimum Android: 8.0 (API 26)
- Compile SDK: 35
- Kotlin + Jetpack Compose + Material 3

## Roadmap
1. App foundation and screenshot import.
2. Image preprocessing and manual TH selection.
3. Dataset specification and evaluated TH detector.
4. OCR and base-layout recognition.
5. Strategy recommendations and local analysis history.
