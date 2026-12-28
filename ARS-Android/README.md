# ARS — Activity Recognition System (Android)

Offline native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Android SensorManager**, **Room**, and **TensorFlow Lite**, powered by the trained 1D CNN from [Poornesh-codes/ARS](https://github.com/Poornesh-codes/ARS).

## Features

- **Home Dashboard**: Live detected activity, Start/Stop recognition controls, 50 Hz window buffer progress (`0..128`), session timer, uncalibrated softmax model score, and quick navigation.
- **Live Recognition**: Real-time accelerometer (`m/s²`) and gyroscope (`rad/s`) waveforms, per-class softmax output score bars, hardware sensor status, and recent prediction timeline.
- **Analytics**: Activity distribution donut chart, per-activity time bar chart, daily vs. total duration, and dynamic vs. stationary movement summary backed by Room.
- **History**: Persistent list of recorded sessions with timestamps, dominant activity, total windows, per-session breakdown dialog, and delete support.
- **About**: Project overview, UCI HAR dataset details, model evaluation benchmarks, sensor compatibility notes, and tech stack.

## Model & Parity Verification

- **Model**: `app/src/main/assets/cnn_normalized.tflite` (`[1, 128, 9]` → `[1, 6]`, `220,796` bytes) converted from `models/cnn_normalized.keras`.
- **UCI HAR Test Accuracy**: **92.57%** across all 2,947 official test windows (`max_abs_err = 2.05e-8` vs. Keras on 6-class reference samples).
- **Preprocessing Parity**: `UciHarPreprocessorTest` verified `max_abs_err = 0.0`, `mean_abs_err = 0.0` across 6,912 elements (`6 × 128 × 9`) against the Python normalization pipeline.

## Real-World Phone Testing Notes

- UCI HAR was recorded with a **waist-mounted** smartphone where `+X` points vertically (`total_acc_x ≈ +1 g` when upright).
- Holding the phone in portrait (`+Y ≈ +1 g`) or flat (`+Z ≈ +1 g`) sets `total_acc_x ≈ 0 g`, which matches `LAYING` in the UCI HAR training distribution.
- For baseline validation on a physical device, orient the phone horizontally against the waist (`Acc X ≈ +9.8 m/s²` on the Live tab).

## Project Structure

- `app/src/main/assets/cnn_normalized.tflite` — Converted 1D CNN (`[1, 128, 9]` → `[1, 6]`)
- `app/src/main/java/com/ars/activityrecognition/ml/UciHarPreprocessor.kt` — Exact UCI HAR preprocessing & z-score normalization
- `app/src/main/java/com/ars/activityrecognition/ml/HarClassifier.kt` — Offline TFLite interpreter wrapper
- `app/src/main/java/com/ars/activityrecognition/sensor/SensorCollector.kt` — 50 Hz `SensorManager` collector
- `app/src/main/java/com/ars/activityrecognition/data/local/` — Room entities, DAO, database, and repository
- `app/src/main/java/com/ars/activityrecognition/ui/` — ViewModel, dark Material 3 theme, charts, and 5 Compose screens

## Build & Install

```bash
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
