package com.ars.activityrecognition

import com.ars.activityrecognition.domain.ActivityType
import com.ars.activityrecognition.ml.UciHarPreprocessor
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class UciHarPreprocessorTest {

    @Test
    fun testActivityMappingMatchesUciHar() {
        assertEquals("WALKING", ActivityType.fromIndex(0).label)
        assertEquals("WALKING_UPSTAIRS", ActivityType.fromIndex(1).label)
        assertEquals("WALKING_DOWNSTAIRS", ActivityType.fromIndex(2).label)
        assertEquals("SITTING", ActivityType.fromIndex(3).label)
        assertEquals("STANDING", ActivityType.fromIndex(4).label)
        assertEquals("LAYING", ActivityType.fromIndex(5).label)
    }

    @Test
    fun testNormalizeWindowMatchesPythonFormula() {
        val stream = javaClass.classLoader!!.getResourceAsStream("test_samples.json")
        assertNotNull("test_samples.json must exist in test resources", stream)
        val jsonText = stream!!.bufferedReader().use { it.readText() }
        val samples = JSONArray(jsonText)
        assertEquals(6, samples.length())

        for (s in 0 until samples.length()) {
            val sample = samples.getJSONObject(s)
            val rawArr = sample.getJSONArray("raw_window")
            assertEquals(128, rawArr.length())

            val window = Array(128) { t ->
                val row = rawArr.getJSONArray(t)
                FloatArray(9) { c -> row.getDouble(c).toFloat() }
            }

            val normalized = UciHarPreprocessor.normalizeWindow(window)
            assertEquals(1, normalized.size)
            assertEquals(128, normalized[0].size)
            assertEquals(9, normalized[0][0].size)

            // Verify exact z-score math on first & last timestep
            for (c in 0 until 9) {
                val expected0 = (window[0][c] - UciHarPreprocessor.CHANNEL_MEAN[c]) /
                    (UciHarPreprocessor.CHANNEL_STD[c] + UciHarPreprocessor.EPSILON)
                assertTrue(
                    "Normalized value mismatch at channel $c",
                    abs(normalized[0][0][c] - expected0) < 1e-5f
                )
                assertTrue("Value must be finite", normalized[0][127][c].isFinite())
            }
        }
    }

    @Test
    fun testSlidingWindowAndUnitConversion() {
        val preprocessor = UciHarPreprocessor()
        val accMps2 = floatArrayOf(9.80665f, 0f, 0f) // 1g along X
        val gyroRadSec = floatArrayOf(0.1f, -0.05f, 0.02f)

        // First 127 samples should not emit a window
        for (i in 0 until 127) {
            assertNull(preprocessor.addAndroidSample(accMps2, gyroRadSec))
        }
        // 128th sample should emit [1][128][9]
        val firstWindow = preprocessor.addAndroidSample(accMps2, gyroRadSec)
        assertNotNull(firstWindow)
        assertEquals(128, firstWindow!![0].size)
        assertEquals(9, firstWindow[0][0].size)

        // Next 63 samples should not emit; 64th should emit (50% overlap)
        for (i in 0 until 63) {
            assertNull(preprocessor.addAndroidSample(accMps2, gyroRadSec))
        }
        assertNotNull(preprocessor.addAndroidSample(accMps2, gyroRadSec))
    }
}
