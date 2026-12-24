package com.ars.activityrecognition.ml

import kotlin.math.PI

/**
 * Reproduces the exact UCI HAR preprocessing and training normalization used by
 * `ARS/models/cnn_normalized.keras`.
 *
 * Channel ordering (9 channels, shape [128, 9]):
 * 0: body_acc_x   (g)
 * 1: body_acc_y   (g)
 * 2: body_acc_z   (g)
 * 3: body_gyro_x  (rad/s)
 * 4: body_gyro_y  (rad/s)
 * 5: body_gyro_z  (rad/s)
 * 6: total_acc_x  (g)
 * 7: total_acc_y  (g)
 * 8: total_acc_z  (g)
 */
class UciHarPreprocessor {

    companion object {
        const val WINDOW_SIZE = 128
        const val NUM_CHANNELS = 9
        const val STEP_SIZE = 64 // 50% overlap (1.28s stride at 50 Hz)
        const val SAMPLE_RATE_HZ = 50f
        const val GRAVITY_EARTH = 9.80665f
        const val EPSILON = 1e-8f

        // 0.3 Hz low-pass cutoff at 50 Hz (dt = 0.02s), matching UCI HAR gravity separation
        private const val DT = 1f / SAMPLE_RATE_HZ
        private const val RC = (1.0 / (2.0 * PI * 0.3)).toFloat()
        private const val GRAVITY_ALPHA = DT / (RC + DT)

        /**
         * Exact per-channel training mean computed from `X_cnn_train`
         * (GroupShuffleSplit(n_splits=1, test_size=0.2, random_state=42) on UCI HAR train).
         */
        val CHANNEL_MEAN = floatArrayOf(
            -0.00060611847f,
            -0.00027456338f,
            -0.00023892215f,
            0.0005248366f,
            -0.0009286293f,
            -0.0010743281f,
            0.799536f,
            0.027382987f,
            0.08024956f
        )

        /**
         * Exact per-channel training standard deviation computed from `X_cnn_train`.
         */
        val CHANNEL_STD = floatArrayOf(
            0.19908723f,
            0.12216024f,
            0.11040953f,
            0.40748754f,
            0.3929228f,
            0.26688933f,
            0.41929448f,
            0.38350964f,
            0.37542543f
        )

        /**
         * Normalizes a raw [128][9] UCI-HAR-unit window using exact training statistics:
         * `(x - mean) / (std + 1e-8)`.
         */
        fun normalizeWindow(rawWindow: Array<FloatArray>): Array<Array<FloatArray>> {
            require(rawWindow.size == WINDOW_SIZE) { "Expected $WINDOW_SIZE timesteps, got ${rawWindow.size}" }
            val output = Array(1) { Array(WINDOW_SIZE) { FloatArray(NUM_CHANNELS) } }
            for (t in 0 until WINDOW_SIZE) {
                val row = rawWindow[t]
                require(row.size == NUM_CHANNELS) { "Expected $NUM_CHANNELS channels, got ${row.size}" }
                for (c in 0 until NUM_CHANNELS) {
                    output[0][t][c] = (row[c] - CHANNEL_MEAN[c]) / (CHANNEL_STD[c] + EPSILON)
                }
            }
            return output
        }
    }

    private val buffer = ArrayDeque<FloatArray>(WINDOW_SIZE + 8)
    private var samplesSinceLastInference = 0

    // Low-pass gravity estimator in g units
    private var gravityInitialized = false
    private val gravityG = FloatArray(3)

    fun reset() {
        buffer.clear()
        samplesSinceLastInference = 0
        gravityInitialized = false
        gravityG.fill(0f)
    }

    fun currentBufferCount(): Int = buffer.size

    /**
     * Pushes one 50 Hz sample from Android sensors.
     *
     * @param accMps2 Accelerometer reading (X, Y, Z) in m/s^2
     * @param gyroRadSec Gyroscope reading (X, Y, Z) in rad/s
     * @param linearAccMps2 Optional linear acceleration (X, Y, Z) in m/s^2; if null, 0.3 Hz
     *                      low-pass gravity separation is applied.
     * @return A normalized [1][128][9] tensor ready for TFLite whenever 128 samples are buffered
     *         and the 64-sample stride (or initial full window) is reached; otherwise null.
     */
    fun addAndroidSample(
        accMps2: FloatArray,
        gyroRadSec: FloatArray,
        linearAccMps2: FloatArray? = null
    ): Array<Array<FloatArray>>? {
        val totalAccX = accMps2[0] / GRAVITY_EARTH
        val totalAccY = accMps2[1] / GRAVITY_EARTH
        val totalAccZ = accMps2[2] / GRAVITY_EARTH

        val bodyAccX: Float
        val bodyAccY: Float
        val bodyAccZ: Float

        if (linearAccMps2 != null) {
            bodyAccX = linearAccMps2[0] / GRAVITY_EARTH
            bodyAccY = linearAccMps2[1] / GRAVITY_EARTH
            bodyAccZ = linearAccMps2[2] / GRAVITY_EARTH
        } else {
            if (!gravityInitialized) {
                gravityG[0] = totalAccX
                gravityG[1] = totalAccY
                gravityG[2] = totalAccZ
                gravityInitialized = true
            } else {
                gravityG[0] += GRAVITY_ALPHA * (totalAccX - gravityG[0])
                gravityG[1] += GRAVITY_ALPHA * (totalAccY - gravityG[1])
                gravityG[2] += GRAVITY_ALPHA * (totalAccZ - gravityG[2])
            }
            bodyAccX = totalAccX - gravityG[0]
            bodyAccY = totalAccY - gravityG[1]
            bodyAccZ = totalAccZ - gravityG[2]
        }

        val frame = floatArrayOf(
            bodyAccX,
            bodyAccY,
            bodyAccZ,
            gyroRadSec[0],
            gyroRadSec[1],
            gyroRadSec[2],
            totalAccX,
            totalAccY,
            totalAccZ
        )

        if (buffer.size == WINDOW_SIZE) {
            buffer.removeFirst()
        }
        buffer.addLast(frame)
        samplesSinceLastInference++

        if (buffer.size == WINDOW_SIZE && samplesSinceLastInference >= STEP_SIZE) {
            samplesSinceLastInference = 0
            val rawWindow = buffer.toTypedArray()
            return normalizeWindow(rawWindow)
        }
        return null
    }
}
