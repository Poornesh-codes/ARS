package com.ars.activityrecognition.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

data class SensorAvailability(
    val hasAccelerometer: Boolean,
    val hasGyroscope: Boolean,
    val hasLinearAcceleration: Boolean
) {
    val isSupported: Boolean get() = hasAccelerometer && hasGyroscope
}

data class LiveSensorFrame(
    val accMps2: FloatArray,
    val gyroRadSec: FloatArray,
    val linearAccMps2: FloatArray?,
    val timestampNs: Long
)

/**
 * Interfaces with Android [SensorManager] to collect real accelerometer, gyroscope,
 * and optional linear acceleration readings at ~50 Hz (20,000 microseconds).
 */
class SensorCollector(
    context: Context,
    private val onSample: (LiveSensorFrame) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val linearAcc: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)

    private val latestAcc = FloatArray(3)
    private val latestGyro = FloatArray(3)
    private val latestLinearAcc = FloatArray(3)
    private var hasAccSample = false
    private var hasGyroSample = false
    private var hasLinearSample = false
    private var isCollecting = false

    // Enforce ~50 Hz (20 ms) sampling cadence to match UCI HAR
    private var lastEmitNs = 0L
    private val minIntervalNs = 18_000_000L // ~50 Hz with slight jitter tolerance

    fun checkAvailability(): SensorAvailability = SensorAvailability(
        hasAccelerometer = accelerometer != null,
        hasGyroscope = gyroscope != null,
        hasLinearAcceleration = linearAcc != null
    )

    fun start(): Boolean {
        if (!checkAvailability().isSupported) return false
        if (isCollecting) return true

        hasAccSample = false
        hasGyroSample = false
        hasLinearSample = false
        lastEmitNs = 0L

        val samplingPeriodUs = 20_000 // 50 Hz
        val accRegistered = accelerometer?.let {
            sensorManager.registerListener(this, it, samplingPeriodUs)
        } ?: false
        val gyroRegistered = gyroscope?.let {
            sensorManager.registerListener(this, it, samplingPeriodUs)
        } ?: false
        linearAcc?.let {
            sensorManager.registerListener(this, it, samplingPeriodUs)
        }

        isCollecting = accRegistered && gyroRegistered
        if (!isCollecting) {
            stop()
        }
        return isCollecting
    }

    fun stop() {
        if (isCollecting) {
            sensorManager.unregisterListener(this)
            isCollecting = false
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, latestAcc, 0, 3)
                hasAccSample = true
            }
            Sensor.TYPE_GYROSCOPE -> {
                System.arraycopy(event.values, 0, latestGyro, 0, 3)
                hasGyroSample = true
            }
            Sensor.TYPE_LINEAR_ACCELERATION -> {
                System.arraycopy(event.values, 0, latestLinearAcc, 0, 3)
                hasLinearSample = true
            }
        }

        if (hasAccSample && hasGyroSample) {
            val now = event.timestamp
            if (lastEmitNs == 0L || now - lastEmitNs >= minIntervalNs) {
                lastEmitNs = now
                onSample(
                    LiveSensorFrame(
                        accMps2 = latestAcc.copyOf(),
                        gyroRadSec = latestGyro.copyOf(),
                        linearAccMps2 = if (hasLinearSample) latestLinearAcc.copyOf() else null,
                        timestampNs = now
                    )
                )
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }
}
