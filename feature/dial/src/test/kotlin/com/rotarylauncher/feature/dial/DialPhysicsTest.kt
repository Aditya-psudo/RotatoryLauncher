package com.rotarylauncher.feature.dial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DialPhysicsTest {

    @Test
    fun `target throw distance matches authentic phone geometry`() {
        assertEquals(45f, DialPhysics.targetThrowDeg(1), 0.001f)
        assertEquals(165f, DialPhysics.targetThrowDeg(5), 0.001f)
        assertEquals(315f, DialPhysics.targetThrowDeg(0), 0.001f)
    }

    @Test
    fun `clockwise drag across zero degree wrap accumulates positively`() {
        // Dragging digit 0 from 315 deg clockwise across 0 deg to 345 deg? Wait:
        // Clockwise from 315 deg goes 315 -> 270 -> 180 -> 90 -> 45 -> 0
        // Crossing 0 deg from 15 deg clockwise to 345 deg is a +30 deg clockwise step.
        val next = DialPhysics.stepClockwiseRotation(
            currentRotationDeg = 270f,
            prevPointerAngleDeg = 15f,
            nextPointerAngleDeg = 345f,
            digit = 0
        )
        assertEquals(300f, next, 0.001f)
    }

    @Test
    fun `finger stop detection honors 12 degree tolerance`() {
        assertFalse(DialPhysics.hasReachedFingerStop(302f, digit = 0))
        assertTrue(DialPhysics.hasReachedFingerStop(303f, digit = 0))
        assertTrue(DialPhysics.hasReachedFingerStop(315f, digit = 0))
    }

    @Test
    fun `crossedTickBoundary fires every 30 degrees`() {
        assertFalse(DialPhysics.crossedTickBoundary(10f, 25f))
        assertTrue(DialPhysics.crossedTickBoundary(28f, 32f))
        assertTrue(DialPhysics.crossedTickBoundary(62f, 58f))
    }
}
