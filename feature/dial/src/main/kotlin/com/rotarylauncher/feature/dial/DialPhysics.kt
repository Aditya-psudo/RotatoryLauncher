package com.rotarylauncher.feature.dial

import com.rotarylauncher.core.model.DialGeometry
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.floor

object DialPhysics {
    const val STOP_TOLERANCE_DEG = 12f
    const val HAPTIC_TICK_STEP_DEG = 30f

    /**
     * Target clockwise throw distance (in degrees) for [digit] to reach the finger stop at 0 deg.
     */
    fun targetThrowDeg(digit: Int): Float = DialGeometry.angleForDigitDeg(digit)

    /**
     * Math-convention angle in [0, 360) where 0 deg = east, CCW positive.
     */
    fun pointerAngleDeg(dx: Float, dy: Float): Float {
        val raw = (-atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
        return DialGeometry.normalizeAngleDeg(raw)
    }

    /**
     * Signed shortest angular delta in [-180, 180] moving from [fromDeg] to [toDeg] in CCW-positive space.
     */
    fun shortestDeltaDeg(fromDeg: Float, toDeg: Float): Float {
        var diff = (toDeg - fromDeg) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return diff
    }

    /**
     * Converts a CCW-positive pointer step into a clockwise dial rotation increment and clamps
     * cumulative rotation to [0f, targetThrowDeg].
     */
    fun stepClockwiseRotation(
        currentRotationDeg: Float,
        prevPointerAngleDeg: Float,
        nextPointerAngleDeg: Float,
        digit: Int
    ): Float {
        val ccwDelta = shortestDeltaDeg(prevPointerAngleDeg, nextPointerAngleDeg)
        val cwDelta = -ccwDelta
        val maxThrow = targetThrowDeg(digit)
        return (currentRotationDeg + cwDelta).coerceIn(0f, maxThrow)
    }

    fun hasReachedFingerStop(rotationDeg: Float, digit: Int, toleranceDeg: Float = STOP_TOLERANCE_DEG): Boolean {
        return rotationDeg >= (targetThrowDeg(digit) - toleranceDeg)
    }

    /**
     * Returns true if [prevDeg] and [nextDeg] cross a 30-degree haptic detent boundary.
     */
    fun crossedTickBoundary(prevDeg: Float, nextDeg: Float, stepDeg: Float = HAPTIC_TICK_STEP_DEG): Boolean {
        val prevBucket = floor(prevDeg / stepDeg).toInt()
        val nextBucket = floor(nextDeg / stepDeg).toInt()
        return prevBucket != nextBucket
    }
}
