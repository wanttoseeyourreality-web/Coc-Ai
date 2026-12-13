# CoC AI Companion

An Android companion for Clash of Clans that helps players review screenshots, identify Town Hall levels, assess visible base layouts, and plan attacks manually.

## Product direction
- Android-first: Kotlin + Jetpack Compose.
- Universal Town Hall support: TH1–TH19.
- Screenshot import from the device gallery.
- Town Hall mode selector: Automatic (default) or Manual override.
- Manual override supports every level from TH1 through TH19.
- Automatic detection UI is scaffolded, but the computer-vision model is not integrated yet. The app clearly reports this instead of guessing a Town Hall level.
- Planned modules: evaluated on-device TH detector, loot OCR, base recognition, defensive risk assessment, and attack suggestions.
- Local-first storage; Room will be introduced with analysis history.

## Fair-play boundary
This is an analysis companion, not a gameplay bot. It will not automate opponent searching, tapping, troop deployment, attack execution, or farming loops in the live game. Players remain in control of gameplay. Respect Supercell's terms and Fair Play policy.

## Current MVP
- Android app foundation and screenshot picker with selected-image preview.
- Automatic / Manual Town Hall mode selection.
- Manual TH1–TH19 override.
- Honest automatic-detection placeholder; no model is bundled and no automatic result is fabricated.
- Detailed image analysis is not yet connected.

## Build
Open the repository in Android Studio, allow Gradle sync, and run the app configuration on an Android device or emulator.
- Minimum Android: 8.0 (API 26)
- Compile SDK: 35
- Kotlin + Jetpack Compose + Material 3

## Roadmap
1. App foundation and screenshot import.
2. Automatic/manual detection mode and manual TH1–TH19 selection.
3. Dataset specification and evaluated TH detector integrated on-device.
4. OCR and base-layout recognition.
5. Strategy recommendations and local analysis history.
