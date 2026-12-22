package com.rotarylauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialRingSpecTest {

    @Test
    fun `adjacent holes including 9 and 0 never share an edge style while 0 and 1 are non-adjacent`() {
        for ((a, b) in DialRingSpec.ADJACENT_DIGIT_PAIRS) {
            assertNotEquals(
                "Adjacent digits $a and $b must not share an edge style",
                DialRingSpec.edgeStyleForDigit(a),
                DialRingSpec.edgeStyleForDigit(b)
            )
        }
        assertTrue((9 to 0) in DialRingSpec.ADJACENT_DIGIT_PAIRS)
        assertFalse((0 to 1) in DialRingSpec.ADJACENT_DIGIT_PAIRS)
    }

    @Test
    fun `segment arc angles match DialGeometry and leave finger-stop gap empty`() {
        for (digit in 0..9) {
            val start = DialRingSpec.composeArcStartAngleDeg(digit)
            val center = start + DialRingSpec.SEGMENT_ARC_SWEEP_DEG / 2f
            val expectedCenter = -DialGeometry.angleForDigitDeg(digit)
            assertEquals(expectedCenter, center, 0.001f)
        }

        // Finger-stop gap is [-33, +33] degrees around east (0 deg) in Compose space
        for (digit in 0..9) {
            val start = DialGeometry.normalizeAngleDeg(DialRingSpec.composeArcStartAngleDeg(digit))
            val end = DialGeometry.normalizeAngleDeg(start + DialRingSpec.SEGMENT_ARC_SWEEP_DEG)
            assertFalse("Segment $digit must not overlap 0 deg finger stop", start < 30f || end > 330f && start > 300f && end < 30f)
        }
    }

    @Test
    fun `similar color warning checks adjacent pairs by default and all pairs when enabled`() {
        val red = 0xFFE53935.toInt()
        val nearRed = 0xFFE83C38.toInt()
        // Digits 1 and 5 are non-adjacent
        val colors = mapOf(1 to red, 5 to nearRed)

        assertTrue(DialRingSpec.findSimilarColorPairs(colors, checkAllPairs = false).isEmpty())
        assertEquals(listOf(1 to 5), DialRingSpec.findSimilarColorPairs(colors, checkAllPairs = true))
    }

    @Test
    fun `contrast outline activates when ring color is close to plate color`() {
        val plate = 0xFF17171A.toInt()
        val nearBlack = 0xFF1C1C20.toInt()
        val gold = 0xFFD4AF37.toInt()

        assertTrue(DialRingSpec.needsContrastOutline(nearBlack, plate))
        assertFalse(DialRingSpec.needsContrastOutline(gold, plate))
    }
}
