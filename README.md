# Activity Recognition System (ARS)

A machine-learning project that classifies six human activities from smartphone inertial-sensor data using the UCI Human Activity Recognition (HAR) Using Smartphones dataset.

## Objective

Recognize the activity represented by a short window of smartphone motion data. The experiments compare manually calculated statistical features, the dataset-provided engineered features, and raw time-series sensor signals.

## Activities

1. Walking
2. Walking Upstairs
3. Walking Downstairs
4. Sitting
5. Standing
6. Laying

## Dataset

**UCI Human Activity Recognition Using Smartphones**

- 30 volunteers and 6 activity classes.
- 10,299 labelled windows in total.
- Each window contains 128 readings sampled at 50 Hz (2.56 seconds).
- Official split: 7,352 training windows and 2,947 test windows.
- The official training and test sets contain different participants (21 and 9 respectively).

The notebook downloads the dataset from the [UCI Machine Learning Repository](https://archive.ics.uci.edu/dataset/240/human+activity+recognition+using+smartphones) if it is not already present. The raw dataset is not stored in this repository.

## Implemented experiments

| Experiment | Input representation | Recorded test accuracy |
|---|---|---:|
| Random Forest | 28 custom statistical features | 72.51% |
| Random Forest | 561 UCI-provided engineered features | 92.60% |
| 1D CNN | 9-channel raw sensor windows | 92.43% |
| 1D CNN | 9-channel normalized sensor windows | 92.87% |

The CNN input contains nine channels: body acceleration (X/Y/Z), body gyroscope (X/Y/Z), and total acceleration (X/Y/Z). Each window has shape `(128, 9)`. The CNN validation split is participant-wise and is created from the official training set. The official test participants remain separate.

These are the results recorded in the notebook outputs. Re-running the experiments may produce slightly different results depending on the runtime, library versions, and training conditions.

## Repository contents

- `Explore_data.ipynb`: exploratory notebook.
- `notebooks/ARS_Cleaned_Analysis_and_Conclusions (2).ipynb`: main experiment notebook.
- `models/`: exported `cnn_normalized.keras`, `cnn_raw.keras`, and `random_forest_561.joblib`.
- `ARS-Android/`: native Kotlin + Jetpack Compose Android application using TensorFlow Lite (`cnn_normalized.tflite`), `SensorManager` (50 Hz), and Room persistence.
- `reports/eda_report.md`: exploratory data analysis report.
- `reports/random_forest.md`: Random Forest experiment report.
- `reports/finalReport.md`: final ML experiment report.

## Android Application (`ARS-Android`)

The repository includes an offline Android app powered by `cnn_normalized.tflite` (converted from `models/cnn_normalized.keras`, verified at **92.57%** on the 2,947-sample UCI HAR test set with `2.05e-8` max abs diff vs. Keras and `0.0` preprocessing error vs. Python).

### Real-World Sensor Compatibility Note

- **Units & Gravity Separation**: Android `TYPE_ACCELEROMETER` (`m/s²`) is converted to `g` (`÷ 9.80665`), and `body_acc` is separated via `TYPE_LINEAR_ACCELERATION` or a `0.3 Hz` low-pass IIR filter at `50 Hz`.
- **Orientation Constraint**: UCI HAR was recorded with a **waist-mounted** phone where `+X` points vertically (`+1 g`). In arbitrary handheld portrait (`+Y = 1 g`) or flat (`+Z = 1 g`) orientations, `total_acc_x ≈ 0 g` matches the `LAYING` class in UCI HAR. For accurate baseline testing on a phone, wear/hold it in the waist-mounted orientation (`Acc X ≈ +9.8 m/s²`).

See [`ARS-Android/README.md`](ARS-Android/README.md) and [`ARS-Android/MODEL_INTEGRATION.md`](ARS-Android/MODEL_INTEGRATION.md) for build and integration details.

## Run the project

### Google Colab (recommended)

1. Open [Google Colab](https://colab.research.google.com/).
2. Open or upload `notebooks/ARS_Cleaned_Analysis_and_Conclusions (1).ipynb`.
3. Select **Runtime → Run all**.
4. The notebook downloads and extracts the UCI HAR dataset into `/content/ars_data` if it is not already available.
5. Allow the EDA, Random Forest experiments, CNN training, and evaluation cells to complete.

The notebook trains several models, so execution time depends on the runtime hardware. A GPU runtime can accelerate CNN training.

### Local execution

The notebook currently sets `DATA_DIR` to `/content/ars_data`, which is a Google Colab path. For local execution, change `DATA_DIR` in the setup cell to a writable local directory before running the notebook.

Create and activate a virtual environment, install the dependencies, and launch Jupyter:

```bash
python -m venv .venv

# Windows PowerShell
.venv\Scripts\Activate.ps1

# macOS/Linux
source .venv/bin/activate

python -m pip install --upgrade pip
pip install -r requirements.txt
jupyter notebook
```

Run the main notebook from top to bottom.


## Current limitations and next steps

- **Orientation sensitivity**: The UCI HAR CNN depends on waist-mounted `+X` gravity alignment; pocket and handheld orientations require collecting labeled real-world data and fine-tuning or training an orientation-invariant model.
- **Class similarity**: Stationary classes (`Sitting` vs `Standing`) and dynamic stair transitions remain the hardest to separate without placement consistency.

## References

- [UCI HAR Dataset](https://archive.ics.uci.edu/dataset/240/human+activity+recognition+using+smartphones)
- [Scikit-learn documentation](https://scikit-learn.org/stable/)
- [TensorFlow/Keras documentation](https://www.tensorflow.org/)
