# CoC AI Companion

An Android companion for Clash of Clans that helps players review screenshots, read visible loot values, identify Town Hall levels, assess base layouts, and plan attacks manually.

## Current Android MVP
- Kotlin + Jetpack Compose, Android 8.0+ (API 26), compile SDK 35.
- Gallery screenshot picker and preview.
- Automatic Town Hall mode (default) and Manual override for TH1–TH19.
- Honest model-unavailable fallback: no Town Hall result is fabricated until a trained, evaluated model is bundled.
- Bounded bitmap preprocessing to limit memory use on Android devices.
- On-device ML Kit text recognition for visible Gold, Elixir, and Dark Elixir labels and values.
- Displays recognized source text so players can verify OCR output. OCR is a first-pass reader and can be inaccurate.
- Unit tests for loot value parsing.
- GitHub Actions builds and tests the Android app and publishes a downloadable debug APK artifact.

## AI model status
The TH1–TH19 detector interface and model requirements are documented, but a trained Town Hall model is not included yet. See [the detector model contract](docs/ai-model-contract.md) and [vision pipeline](docs/vision-pipeline.md).

## Fair-play boundary
This is a manual-in-control analysis companion, not a gameplay bot. It does not automate opponent searching, tapping, troop deployment, attack execution, or farming loops in the live game. Players remain in control of gameplay. Respect Supercell's terms and Fair Play policy.

## Build
The GitHub Actions workflow runs unit tests and assembles a debug APK on pushes and pull requests to main. Open the repository in Android Studio for local development, or download the **CoC-AI debug APK** artifact from the latest successful Actions run.
