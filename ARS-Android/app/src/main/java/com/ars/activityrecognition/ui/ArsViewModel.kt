package com.ars.activityrecognition.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ars.activityrecognition.ArsApplication
import com.ars.activityrecognition.data.local.ActivityPredictionEntity
import com.ars.activityrecognition.data.local.RecordedSession
import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ml.ClassificationResult
import com.ars.activityrecognition.ml.HarClassifier
import com.ars.activityrecognition.ml.UciHarPreprocessor
import com.ars.activityrecognition.sensor.LiveSensorFrame
import com.ars.activityrecognition.sensor.SensorAvailability
import com.ars.activityrecognition.sensor.SensorCollector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RecognitionStatus(val label: String) {
    IDLE("Idle"),
    BUFFERING("Buffering Window"),
    ACTIVE("Recognizing"),
    SENSOR_UNAVAILABLE("Sensors Unavailable"),
    ERROR("Model Error")
}

data class PredictionTimelineItem(
    val timestampMs: Long,
    val activity: ActivityType,
    val topScore: Float,
    val inferenceTimeMs: Float
)

data class ArsUiState(
    val status: RecognitionStatus = RecognitionStatus.IDLE,
    val sensorAvailability: SensorAvailability = SensorAvailability(
        hasAccelerometer = false,
        hasGyroscope = false,
        hasLinearAcceleration = false
    ),
    val currentActivity: ActivityType? = null,
    val topScore: Float = 0f,
    val allScores: FloatArray = FloatArray(6),
    val inferenceTimeMs: Float = 0f,
    val sessionDurationMs: Long = 0L,
    val bufferProgress: Int = 0,
    val accX: Float = 0f,
    val accY: Float = 0f,
    val accZ: Float = 0f,
    val gyroX: Float = 0f,
    val gyroY: Float = 0f,
    val gyroZ: Float = 0f,
    val accHistory: List<FloatArray> = emptyList(),
    val gyroHistory: List<FloatArray> = emptyList(),
    val recentPredictions: List<PredictionTimelineItem> = emptyList(),
    val errorMessage: String? = null,
    val permissionGranted: Boolean = true
)

class ArsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as ArsApplication).repository
    private val preprocessor = UciHarPreprocessor()
    private var classifier: HarClassifier? = null
    private val sensorCollector = SensorCollector(application, ::onSensorSample)

    private val _uiState = MutableStateFlow(
        ArsUiState(sensorAvailability = sensorCollector.checkAvailability())
    )
    val uiState: StateFlow<ArsUiState> = _uiState.asStateFlow()

    val sessions: StateFlow<List<RecordedSession>> = repository.observeSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var activeSessionId: Long? = null
    private var sessionStartWallMs: Long = 0L
    private var sessionStartElapsedMs: Long = 0L
    private var lastWindowTimeMs: Long = 0L
    private val sessionActivityCounts = IntArray(6)
    private val sessionActivityDurationsMs = LongArray(6)
    private var timerJob: Job? = null
    private var isInferenceRunning = false

    init {
        viewModelScope.launch(Dispatchers.Default) {
            try {
                classifier = HarClassifier(application)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        status = RecognitionStatus.ERROR,
                        errorMessage = "Failed to load TFLite model: ${e.message}"
                    )
                }
            }
        }
    }

    fun updatePermissionState(granted: Boolean) {
        _uiState.update { it.copy(permissionGranted = granted) }
    }

    fun startRecognition() {
        val availability = sensorCollector.checkAvailability()
        if (!availability.isSupported) {
            _uiState.update {
                it.copy(
                    sensorAvailability = availability,
                    status = RecognitionStatus.SENSOR_UNAVAILABLE,
                    errorMessage = "Accelerometer and Gyroscope sensors are required."
                )
            }
            return
        }
        if (classifier == null) {
            _uiState.update {
                it.copy(
                    status = RecognitionStatus.ERROR,
                    errorMessage = "TFLite classifier is not initialized."
                )
            }
            return
        }
        if (activeSessionId != null) return

        preprocessor.reset()
        sessionActivityCounts.fill(0)
        sessionActivityDurationsMs.fill(0L)
        sessionStartWallMs = System.currentTimeMillis()
        sessionStartElapsedMs = SystemClock.elapsedRealtime()
        lastWindowTimeMs = sessionStartElapsedMs

        viewModelScope.launch(Dispatchers.IO) {
            val id = repository.startSession(sessionStartWallMs)
            activeSessionId = id
        }

        val started = sensorCollector.start()
        if (!started) {
            _uiState.update {
                it.copy(
                    status = RecognitionStatus.SENSOR_UNAVAILABLE,
                    errorMessage = "Unable to register Android sensor listeners."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                sensorAvailability = availability,
                status = RecognitionStatus.BUFFERING,
                sessionDurationMs = 0L,
                bufferProgress = 0,
                recentPredictions = emptyList(),
                errorMessage = null
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(250L)
                val elapsed = SystemClock.elapsedRealtime() - sessionStartElapsedMs
                _uiState.update { it.copy(sessionDurationMs = elapsed) }
            }
        }
    }

    fun stopRecognition() {
        sensorCollector.stop()
        timerJob?.cancel()
        timerJob = null

        val sessionId = activeSessionId
        activeSessionId = null
        val endWallMs = System.currentTimeMillis()

        if (sessionId != null) {
            val countsCopy = sessionActivityCounts.copyOf()
            val durationsCopy = sessionActivityDurationsMs.copyOf()
            val startCopy = sessionStartWallMs
            viewModelScope.launch(Dispatchers.IO) {
                repository.finishSession(
                    sessionId = sessionId,
                    startTimeMs = startCopy,
                    endTimeMs = endWallMs,
                    activityCounts = countsCopy,
                    activityDurationsMs = durationsCopy
                )
            }
        }

        _uiState.update {
            it.copy(
                status = RecognitionStatus.IDLE,
                bufferProgress = 0
            )
        }
    }

    private fun onSensorSample(frame: LiveSensorFrame) {
        val acc = frame.accMps2
        val gyro = frame.gyroRadSec

        val windowTensor = synchronized(preprocessor) {
            preprocessor.addAndroidSample(acc, gyro, frame.linearAccMps2)
        }
        val buffered = preprocessor.currentBufferCount()

        _uiState.update { state ->
            val nextAccHist = (state.accHistory + acc).takeLast(80)
            val nextGyroHist = (state.gyroHistory + gyro).takeLast(80)
            state.copy(
                accX = acc[0],
                accY = acc[1],
                accZ = acc[2],
                gyroX = gyro[0],
                gyroY = gyro[1],
                gyroZ = gyro[2],
                accHistory = nextAccHist,
                gyroHistory = nextGyroHist,
                bufferProgress = buffered
            )
        }

        if (windowTensor != null && !isInferenceRunning) {
            val model = classifier ?: return
            isInferenceRunning = true
            viewModelScope.launch(Dispatchers.Default) {
                try {
                    val result = model.classify(windowTensor)
                    handleClassification(result)
                } finally {
                    isInferenceRunning = false
                }
            }
        }
    }

    private fun handleClassification(result: ClassificationResult) {
        val nowElapsed = SystemClock.elapsedRealtime()
        val deltaMs = (nowElapsed - lastWindowTimeMs).coerceIn(0L, 5000L)
        lastWindowTimeMs = nowElapsed

        val idx = result.activity.index
        sessionActivityCounts[idx]++
        sessionActivityDurationsMs[idx] += deltaMs

        val wallNow = System.currentTimeMillis()
        val timelineItem = PredictionTimelineItem(
            timestampMs = wallNow,
            activity = result.activity,
            topScore = result.topScore,
            inferenceTimeMs = result.inferenceTimeMs
        )

        activeSessionId?.let { sid ->
            viewModelScope.launch(Dispatchers.IO) {
                repository.recordPrediction(
                    sessionId = sid,
                    timestampMs = wallNow,
                    activity = result.activity,
                    topScore = result.topScore,
                    inferenceTimeMs = result.inferenceTimeMs
                )
            }
        }

        _uiState.update { state ->
            state.copy(
                status = RecognitionStatus.ACTIVE,
                currentActivity = result.activity,
                topScore = result.topScore,
                allScores = result.allScores,
                inferenceTimeMs = result.inferenceTimeMs,
                recentPredictions = (listOf(timelineItem) + state.recentPredictions).take(25)
            )
        }
    }

    suspend fun loadSessionPredictions(sessionId: Long): List<ActivityPredictionEntity> =
        repository.getPredictionsForSession(sessionId)

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSession(sessionId)
        }
    }

    override fun onCleared() {
        super.onCleared()
        sensorCollector.stop()
        timerJob?.cancel()
        classifier?.close()
    }
}
