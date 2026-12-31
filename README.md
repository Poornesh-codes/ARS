# Activity Recognition System (ARS)

An Android-based Human Activity Recognition system that uses smartphone motion sensors and machine learning to identify physical activities. The project explores two approaches to activity classification: a 1D Convolutional Neural Network trained on the UCI HAR dataset and a Random Forest model trained on MotionSense, with separate Android implementations.

## Project Overview

Human Activity Recognition (HAR) involves identifying physical activities using data collected from motion sensors such as accelerometers and gyroscopes.

ARS explores the complete machine learning pipeline:

- Motion-sensor data acquisition and preprocessing.
- Time-series window segmentation.
- Feature engineering and deep learning.
- Model training and evaluation.
- Mobile model deployment.
- On-device activity prediction.

The repository contains two separate model and Android implementation pipelines developed during the project.

## Activity Classes

The UCI HAR CNN supports six activities:

1. Walking
2. Walking Upstairs
3. Walking Downstairs
4. Sitting
5. Standing
6. Laying

The MotionSense Random Forest is trained on five activities:

1. Walking
2. Walking Upstairs
3. Walking Downstairs
4. Sitting
5. Standing

Laying is handled separately through a posture-based heuristic in the MotionSense Android implementation. It is not a sixth Random Forest output class.

## System Architecture

ARS contains two independent machine learning pipelines.

### 1. UCI HAR – 1D CNN

**Dataset:** UCI Human Activity Recognition Using Smartphones.

The UCI HAR dataset contains recordings from 30 volunteers performing six activities using a waist-mounted smartphone.

Dataset characteristics:

| Parameter | Description |
|---|---|
| Participants | 30 |
| Activities | 6 |
| Total windows | 10,299 |
| Training windows | 7,352 |
| Test windows | 2,947 |
| Sampling frequency | 50 Hz |
| Window length | 128 samples |
| Window duration | 2.56 seconds |

The selected normalized 1D CNN processes nine sensor channels using windows of shape `(128, 9)`.

The model was trained using TensorFlow/Keras and converted into TensorFlow Lite for Android deployment.

**Reported results:**

| Metric | Result |
|---|---:|
| UCI HAR test accuracy | 92.57% |
| Model parameters | 53,446 |
| TensorFlow Lite model size | 220,796 bytes |
| Maximum observed Keras–TFLite output difference | Approximately 3.6 × 10⁻⁷ |

The Android implementation uses the converted TensorFlow Lite model for local inference.

### 2. MotionSense – Random Forest

**Dataset:** MotionSense smartphone activity dataset.

This implementation explores an alternative approach using engineered features and a Random Forest classifier.

The training pipeline:

1. Loads smartphone motion-sensor recordings.
2. Processes user acceleration, gravity and rotation-rate measurements.
3. Divides recordings into windows of 128 samples.
4. Uses a stride of 64 samples, giving 50% overlap.
5. Extracts 69 statistical and frequency-domain features.
6. Trains and evaluates a Random Forest classifier.

**Model configuration:**

| Parameter | Value |
|---|---:|
| Algorithm | Random Forest |
| Number of trees | 60 |
| Maximum depth | 14 |
| Minimum samples per leaf | 3 |
| Class weighting | Balanced |
| Input features | 69 |
| Window length | 128 samples |

The training script performs five-fold GroupKFold evaluation using participant IDs to keep participants separated between training and validation folds.

The exported model is stored as `forest.bin` and loaded by the Java Android application for on-device inference.

The Android application collects motion data using Android SensorManager, performs feature extraction and executes Random Forest predictions locally.

## Results and Evaluation

| Experiment | Dataset | Evaluation | Result |
|---|---|---|---:|
| Normalized 1D CNN | UCI HAR | Official test set | 92.57% |
| Random Forest | MotionSense | Five-fold GroupKFold | 90.11% |

The results come from different datasets and evaluation procedures and should not be interpreted as a direct model comparison.

The UCI HAR result represents benchmark performance, while the MotionSense result represents participant-separated cross-validation performance.

### Separate Smartphone Data Experiment

Additional exploratory recordings were collected using Phyphox to investigate differences between benchmark sensor recordings and real smartphone measurements.

A compact Random Forest experiment achieved 76.0% preliminary validation accuracy on a small walking-related validation subset of 25 samples.

Initial experiments also revealed that the UCI HAR-trained CNN did not generalize reliably to the separately collected phone data.

These experiments highlighted the effects of sensor orientation, device characteristics and differences in preprocessing.

The 76.0% result is separate from both the UCI HAR CNN and the MotionSense Random Forest results.

## Android Applications

### ARS-Android – TensorFlow Lite Implementation

- Native Android application using Kotlin and Jetpack Compose.
- Uses the normalized UCI HAR 1D CNN.
- Performs inference using TensorFlow Lite.
- Processes six activity classes.
- Designed for offline, on-device prediction.

### ARS-Live – MotionSense Random Forest Implementation

- Native Android application implemented in Java.
- Uses Android SensorManager for motion-sensor acquisition.
- Loads the exported Random Forest model from `assets/forest.bin`.
- Extracts 69 features from 128-sample windows.
- Performs local inference without a remote prediction server.
- Displays activity predictions, confidence values and session summaries.
- Uses a separate posture heuristic for laying detection.

**Note:** The two Android applications use different models, datasets and preprocessing pipelines. They are independent implementations rather than interchangeable model versions.

## Repository Structure

```text
ARS/
│
├── ARS-Android/
│   ├── app/
│   ├── README.md
│   └── MODEL_INTEGRATION.md
│
├── ARS-Live/
│   ├── java/
│   │   └── com/ars/live/
│   │       ├── MainActivity.java
│   │       └── Model.java
│   ├── assets/
│   │   └── forest.bin
│   ├── train.py
│   ├── build.sh
│   └── AndroidManifest.xml
│
├── models/
│   ├── cnn_normalized.keras
│   ├── cnn_raw.keras
│   └── random_forest_561.joblib
│
├── notebooks/
│   └── ARS_Cleaned_Analysis_and_Conclusions (2).ipynb
│
├── Explore_data.ipynb
│
├── reports/
│   ├── eda_report.md
│   ├── random_forest.md
│   └── finalReport.md
│
├── requirements.txt
└── README.md
```

## Technologies Used

| Technology | Purpose |
|---|---|
| Python | Data processing and model development |
| NumPy and Pandas | Numerical operations and dataset handling |
| Scikit-learn | Random Forest, feature processing and evaluation |
| TensorFlow / Keras | CNN development and training |
| TensorFlow Lite | CNN mobile deployment |
| Java | MotionSense Android inference |
| Kotlin | UCI HAR Android application |
| Android SensorManager | Smartphone sensor acquisition |
| Google Colab | Model experimentation and training |
| Git and GitHub | Version control and collaboration |

## Running the Project

### Machine Learning Experiments

The primary UCI HAR experiments can be executed using Google Colab or a local Jupyter environment.

1. Open the main notebook in the `notebooks/` directory.
2. Run the setup and dataset preparation cells.
3. Execute the preprocessing and feature extraction steps.
4. Train and evaluate the machine learning models.
5. Inspect the evaluation results and exported model artifacts.

The MotionSense training script is located in `ARS-Live/train.py`.

It expects the MotionSense dataset archive at:

```text
../motion-sense/data/A_DeviceMotion_data.zip
```

relative to the `ARS-Live` working directory.

Run:

```bash
cd ARS-Live
python train.py
```

The script performs participant-grouped evaluation and exports the trained Random Forest model to:

```text
ARS-Live/assets/forest.bin
```

### Android Applications

Each Android implementation has its own deployment pipeline.

- Refer to `ARS-Android/README.md` and `ARS-Android/MODEL_INTEGRATION.md` for the TensorFlow Lite application.
- Refer to `ARS-Live/build.sh` for the Java-based Random Forest application build process.

The MotionSense build script uses Android SDK and DEX packaging tools and expects a compatible local Android build environment.

## Limitations

- Activity recognition performance can vary with smartphone orientation and placement.
- Benchmark performance does not guarantee equivalent performance on independently collected phone data.
- Walking and stair-related activities can exhibit overlapping sensor patterns.
- The MotionSense implementation uses a separate heuristic for laying detection.
- Sensor synchronisation and resampling require further validation.
- Cross-device and cross-user generalisation require additional testing.
- Real-world prediction stability, latency and battery consumption need further evaluation.

## Future Enhancements

- Improve sensor timestamp alignment and resampling.
- Collect more diverse smartphone sensor recordings.
- Improve orientation-independent activity recognition.
- Develop a unified six-class classifier for the MotionSense pipeline.
- Evaluate models across different users and smartphone devices.
- Improve activity transition handling and prediction stability.
- Measure mobile inference latency and battery consumption.
- Explore model optimisation and personalised activity recognition.

## References

1. Reyes-Ortiz, J. L., Anguita, D., Ghio, A., Oneto, L., and Parra, X. *Human Activity Recognition Using Smartphones*. UCI Machine Learning Repository, 2013. https://archive.ics.uci.edu/dataset/240/human+activity+recognition+using+smartphones
2. MotionSense Dataset. Smartphone-based human activity and orientation recognition dataset.
3. Scikit-learn Documentation. https://scikit-learn.org/stable/
4. TensorFlow Documentation. https://www.tensorflow.org/
5. Android Developers – Sensors Overview. https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview

## Project Repository

GitHub: https://github.com/Poornesh-codes/ARS
