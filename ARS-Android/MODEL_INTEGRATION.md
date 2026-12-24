# Model Integration & Sensor Compatibility

## Selected Model

- **Source**: `ARS/models/cnn_normalized.keras`
- **Converted Artifact**: `app/src/main/assets/cnn_normalized.tflite` (220,796 bytes)
- **Input Tensor**: `[1, 128, 9]` (`float32`)
- **Output Tensor**: `[1, 6]` (`float32`, softmax scores)
- **Verified UCI HAR Test Accuracy**:
  - Keras `cnn_normalized.keras`: **92.57%** (2,947 official test windows)
  - TFLite `cnn_normalized.tflite`: **92.57%** (max abs diff vs Keras: `3.6e-7`)

## Why Raw Smartphone CNN Predictions Were Previously Inconsistent

1. **Units**: Android `Sensor.TYPE_ACCELEROMETER` reports in `m/s²` (~9.81 at rest), while UCI HAR `total_acc` and `body_acc` are in **`g`** (`1 g = 9.80665 m/s²`). `UciHarPreprocessor` divides Android accelerometer values by `9.80665f`.
2. **Gravity Separation**: `body_acc = total_acc - gravity`. `UciHarPreprocessor` uses `Sensor.TYPE_LINEAR_ACCELERATION` when available, or a `0.3 Hz` low-pass IIR filter at `50 Hz` when falling back to `TYPE_ACCELEROMETER`.
3. **Channel Ordering**: Strictly `[body_acc_x, body_acc_y, body_acc_z, body_gyro_x, body_gyro_y, body_gyro_z, total_acc_x, total_acc_y, total_acc_z]`.
4. **Training Normalization**: Exact per-channel z-score `(x - mean) / (std + 1e-8)` computed from `X_cnn_train` (`GroupShuffleSplit(n_splits=1, test_size=0.2, random_state=42)`).
5. **Coordinate Orientation**: UCI HAR was collected with a waist-mounted phone where `+X` points vertically (`total_acc_x` training mean = `0.80g`). Real-world handheld orientations shift gravity across Y/Z axes, which can reduce accuracy compared to the 92.57% UCI HAR benchmark.
6. **Uncalibrated Scores**: The `[1, 6]` softmax outputs are model output scores, not calibrated probabilities.
