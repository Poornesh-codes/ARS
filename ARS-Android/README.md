# ARS — Activity Recognition System (Android)

Offline native Android application built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Android SensorManager**, **Room**, and **TensorFlow Lite**, powered by the trained 1D CNN from [Poornesh-codes/ARS](https://github.com/Poornesh-codes/ARS).

## Features

- **Home Dashboard**: Live detected activity, Start/Stop recognition controls, 50 Hz window buffer progress (`0..128`), session timer, uncalibrated softmax model score, and quick navigation.
- **Live Recognition**: Real-time accelerometer (`m/s²`) and gyroscope (`rad/s`) waveforms, per-class softmax output score bars, hardware sensor status, and recent prediction timeline.
- **Analytics**: Activity distribution donut chart, per-activity time bar chart, daily vs. total duration, and dynamic vs. stationary movement summary backed by Room.
- **History**: Persistent list of recorded sessions with timestamps, dominant activity, total windows, per-session breakdown dialog, and delete support.
- **About**: Project overview, UCI HAR dataset details, model evaluation benchmarks, sensor compatibility notes, and tech stack.

## Project Structure

- `app/src/main/assets/cnn_normalized.tflite` — Converted 1D CNN (`[1, 128, 9]` → `[1, 6]`, 220 KB)
- `app/src/main/java/com/ars/activityrecognition/ml/UciHarPreprocessor.kt` — Exact UCI HAR preprocessing & z-score normalization
- `app/src/main/java/com/ars/activityrecognition/ml/HarClassifier.kt` — Offline TFLite interpreter wrapper
- `app/src/main/java/com/ars/activityrecognition/sensor/SensorCollector.kt` — 50 Hz `SensorManager` collector
- `app/src/main/java/com/ars/activityrecognition/data/local/` — Room entities, DAO, database, and repository
- `app/src/main/java/com/ars/activityrecognition/ui/` — ViewModel, dark Material 3 theme, charts, and 5 Compose screens

## Build & Install

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
