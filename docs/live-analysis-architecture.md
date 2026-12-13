# Live analysis and attack-planning architecture

## Goal
Evolve the existing screenshot-based companion into a live visual-analysis assistant for Android. The first milestone is continuous, user-authorized screen capture and explainable battlefield analysis. It does not automate gameplay inputs or deploy troops in live multiplayer battles.

## Proposed pipeline
1. The player starts a screen-sharing session from the app. Android's MediaProjection consent UI remains visible and under the player's control.
2. A foreground capture component receives frames while the session is active and exposes a Stop action and persistent notification.
3. Frames are downscaled and sampled to avoid unnecessary battery, heat, and memory use.
4. Vision stages identify the game screen, resource labels, Town Hall, defenses, obstacles, and confidence values. Unknown detections stay unknown; the app must not fabricate a TH level or building.
5. The attack planner converts confirmed detections into a reviewable strategy outline, entry-side suggestion, phase checklist, and explicit cautions.
6. The player reviews the analysis and performs gameplay actions manually.
7. A battle review screen can record user-entered stars, loot, and notes.

## Capture lifecycle
- Request MediaProjection permission only after the player taps Start Live Analysis.
- Run capture only while the user-authorized projection session is active.
- Register projection stop callbacks and release the virtual display, image reader, and surfaces on stop or process teardown.
- Do not silently restart capture after Android revokes the projection.
- Keep captured frames in memory by default; do not upload screenshots unless the player explicitly chooses an export/share action.

## Vision and model requirements
- Keep Automatic TH1–TH19 and Manual override modes.
- Automatic mode must expose predicted level, confidence, and model version.
- Use an evaluated model with per-level precision/recall and a confusion matrix before presenting automatic TH predictions as reliable.
- Store bounding boxes in normalized screen coordinates so layouts can be compared across device resolutions.
- Preserve an explicit Unknown state for out-of-distribution or low-confidence frames.

## Attack planner
AttackPlanner.kt is an initial deterministic baseline. It consumes nullable detections, provides an explainable high-level style suggestion, and lowers confidence when evidence is missing. It is not a trained tactical model and must not be represented as a guaranteed winning strategy.

## Non-goals for this milestone
- No automated opponent searching.
- No automated taps, gestures, troop/spell deployment, or farming loops in the live multiplayer game.
- No claim that TH1–TH19 automatic recognition is complete until the model is trained, bundled, and evaluated.

## Validation on the target device
Test on the Nord CE 5 across portrait/landscape, different display scaling, battery saver, incoming calls, app backgrounding, permission revocation, and long capture sessions. Track frame latency, dropped frames, thermal behavior, and memory use.
