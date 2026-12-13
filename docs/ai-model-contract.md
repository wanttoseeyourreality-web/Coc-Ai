# Town Hall detector model contract

This document defines the interface and evaluation requirements for the future on-device TH1–TH19 detector. The Android app must not claim an automatic result until a real, evaluated model is packaged.

## Input
- One user-selected Clash of Clans base screenshot.
- Decode to RGB, preserve aspect ratio, and resize/pad to the model's documented input dimensions.
- Do not upload the screenshot. The intended detector runs on-device.

## Output
- 19 class scores, ordered exactly as `TH1, TH2, ... TH19`.
- A confidence score for the winning class.
- The app must return **Needs manual selection** when confidence is below the validated threshold, the image is unsupported, or model loading/inference fails.
- Never infer a Town Hall level from the user's previously selected value in Automatic mode.

## Training data requirements
- Collect permission-cleared, representative screenshots for every Town Hall level.
- Include different zoom levels, orientations, UI overlays, decorations, themes, and partially obscured Town Halls.
- Split train/validation/test sets by player or base identity, not by near-duplicate image, to prevent leakage.
- Track class counts and per-class precision, recall, confusion matrix, and top-1 accuracy.
- Evaluate a separate hard-case set with cropped, low-resolution, and obstructed Town Halls.

## Acceptance gate
- No model is considered production-ready based on training accuracy alone.
- Choose the confidence threshold on validation data, then report test-set metrics.
- Review TH-adjacent confusions (for example TH17 vs TH18 vs TH19) explicitly.
- Bundle the model, label map, input normalization metadata, and model version together.
- Add automated preprocessing and inference tests before enabling automatic results in the app.

## Android integration
- Store the validated model under `app/src/main/assets/models/`.
- Keep inference behind a small detector interface so the UI does not depend on a specific ML runtime.
- Run inference off the main thread.
- Surface model-unavailable and low-confidence states as manual-override prompts.
