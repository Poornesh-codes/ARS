package com.ars.activityrecognition.ml

import android.content.Context
import android.os.SystemClock
import com.ars.activityrecognition.domain.ActivityType
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

data class ClassificationResult(
    val activity: ActivityType,
    val topScore: Float,
    val allScores: FloatArray,
    val inferenceTimeMs: Float
)

/**
 * Offline TensorFlow Lite inference engine for `cnn_normalized.tflite`.
 * Input tensor:  [1, 128, 9] float32
 * Output tensor: [1, 6] float32 (uncalibrated softmax scores)
 */
class HarClassifier(context: Context) : AutoCloseable {

    companion object {
        private const val MODEL_FILE = "cnn_normalized.tflite"
    }

    private val interpreter: Interpreter

    init {
        val options = Interpreter.Options().apply {
            setNumThreads(2)
        }
        interpreter = Interpreter(loadModelFile(context), options)
    }

    private fun loadModelFile(context: Context): MappedByteBuffer {
        val fd = context.assets.openFd(MODEL_FILE)
        FileInputStream(fd.fileDescriptor).use { input ->
            val channel = input.channel
            return channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        }
    }

    fun classify(normalizedInput: Array<Array<FloatArray>>): ClassificationResult {
        val output = Array(1) { FloatArray(ActivityType.entries.size) }
        val startNs = SystemClock.elapsedRealtimeNanos()
        interpreter.run(normalizedInput, output)
        val elapsedMs = (SystemClock.elapsedRealtimeNanos() - startNs) / 1_000_000f

        val scores = output[0]
        var bestIdx = 0
        var bestScore = scores[0]
        for (i in 1 until scores.size) {
            if (scores[i] > bestScore) {
                bestScore = scores[i]
                bestIdx = i
            }
        }

        return ClassificationResult(
            activity = ActivityType.fromIndex(bestIdx),
            topScore = bestScore,
            allScores = scores,
            inferenceTimeMs = elapsedMs
        )
    }

    override fun close() {
        interpreter.close()
    }
}
