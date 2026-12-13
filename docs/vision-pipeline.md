# Vision pipeline

## Current implementation
- Gallery image URI selection is handled by the Android photo picker.
- `ImagePreprocessor.decodeForAnalysis` decodes a bounded bitmap (default maximum dimension: 1280px) to limit memory pressure.
- `LootTextRecognizer` uses on-device ML Kit Latin text recognition.
- `LootValueParser` extracts a resource value only when a resource label and number are present on the same OCR line.
- `TownHallDetector` defines the future model boundary. The current implementation intentionally returns "model unavailable"; manual TH1–TH19 selection remains authoritative.

## Known OCR limitations
- The first parser is a baseline, not a trained game-specific OCR model.
- OCR line grouping may separate a resource label from its number.
- Number formatting and localization can vary. Always display source OCR text and allow the user to correct values before using them.
- The parser does not infer missing values or estimate loot from visual bar lengths.

## Town Hall model plan
1. Collect permitted, appropriately licensed screenshots covering TH1–TH19 and varied layouts, zoom levels, themes, and image quality.
2. Annotate the Town Hall building bounding box and level.
3. Split train/validation/test sets by base/account or source to reduce leakage.
4. Train and evaluate a detector; report per-level precision/recall and confusion matrix.
5. Export a mobile model (LiteRT) and measure latency, memory, and confidence calibration on the target Android device.
6. Keep manual override available even after model integration.

No automatic TH detector is shipped in this milestone.
