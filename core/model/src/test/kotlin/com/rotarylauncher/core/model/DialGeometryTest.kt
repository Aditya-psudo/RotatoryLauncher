package com.rotarylauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DialGeometryTest {

    @Test
    fun `digit angles match blueprint specification`() {
        assertEquals(45f, DialGeometry.angleForDigitDeg(1), 0.001f)
        assertEquals(75f, DialGeometry.angleForDigitDeg(2), 0.001f)
        assertEquals(165f, DialGeometry.angleForDigitDeg(5), 0.001f)
        assertEquals(285f, DialGeometry.angleForDigitDeg(9), 0.001f)
        assertEquals(315f, DialGeometry.angleForDigitDeg(0), 0.001f)
    }

    @Test
    fun `polar hit test resolves centre cap, every digit hole, finger stop, and outside`() {
        val radius = 500f

        assertEquals(DialHit.CentreCap, DialGeometry.hitTest(0f, 0f, radius))
        assertEquals(DialHit.CentreCap, DialGeometry.hitTest(100f, -80f, radius))

        for (digit in 0..9) {
            val (nx, ny) = DialGeometry.holeCenterNormalized(digit)
            val hit = DialGeometry.hitTest(nx * radius, ny * radius, radius)
            assertEquals("Expected digit $digit", DialHit.DigitHole(digit), hit)
        }

        // East (0 deg) in the 90-degree gap holds the finger stop
        assertEquals(DialHit.FingerStop, DialGeometry.hitTest(0.75f * radius, 0f, radius))

        // Outside the dial circle
        assertEquals(DialHit.Outside, DialGeometry.hitTest(radius * 1.1f, 0f, radius))
    }
}
