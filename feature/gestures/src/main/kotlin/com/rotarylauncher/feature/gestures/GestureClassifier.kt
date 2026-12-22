package com.rotarylauncher.feature.gestures

import com.rotarylauncher.core.model.GestureSensitivity
import com.rotarylauncher.core.model.GestureTrigger
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

object GestureClassifier {
    const val MIN_SWIPE_DISTANCE_DP = 48f

    fun isInsideSafeArea(xPx: Float, containerWidthPx: Float, edgeMarginPx: Float): Boolean {
        if (containerWidthPx <= 0f) return false
        return xPx >= edgeMarginPx && xPx <= (containerWidthPx - edgeMarginPx)
    }

    /**
     * Classifies a single-finger drag into one of the 4 cardinal or 4 diagonal swipes
     * using a 45-degree tolerance cone (+-22.5 deg around each axis) and a 48 dp minimum distance.
     */
    fun classifySwipe(
        dxPx: Float,
        dyPx: Float,
        durationMs: Long,
        density: Float,
        sensitivity: GestureSensitivity
    ): GestureTrigger? {
        val distPx = hypot(dxPx, dyPx)
        val distDp = distPx / density.coerceAtLeast(0.5f)
        if (distDp < MIN_SWIPE_DISTANCE_DP) return null

        val safeDurationSec = (durationMs.coerceAtLeast(16L)) / 1000f
        val velocityDpPerSec = distDp / safeDurationSec
        // Allow slow deliberate long drags (>= 96 dp) even if below flick velocity
        if (velocityDpPerSec < sensitivity.minVelocityDpPerSec && distDp < 96f) {
            return null
        }

        val angleDeg = (atan2(dyPx.toDouble(), dxPx.toDouble()) * 180.0 / PI).toFloat()
        val cone = sensitivity.coneHalfAngleDeg.coerceAtMost(22.5f)

        return when {
            abs(angleDeg) <= cone -> GestureTrigger.SwipeRight
            abs(angleDeg - 45f) <= cone -> GestureTrigger.DiagonalSwipeDownRight
            abs(angleDeg - 90f) <= cone -> GestureTrigger.SwipeDown
            abs(angleDeg - 135f) <= cone -> GestureTrigger.DiagonalSwipeDownLeft
            abs(angleDeg - 180f) <= cone || abs(angleDeg + 180f) <= cone -> GestureTrigger.SwipeLeft
            abs(angleDeg + 135f) <= cone -> GestureTrigger.DiagonalSwipeUpLeft
            abs(angleDeg + 90f) <= cone -> GestureTrigger.SwipeUp
            abs(angleDeg + 45f) <= cone -> GestureTrigger.DiagonalSwipeUpRight
            else -> null
        }
    }

    /**
     * Classifies a two-finger horizontal swipe when both fingers travel >= 48 dp
     * in the same horizontal direction (left or right).
     */
    fun classifyTwoFingerSwipe(
        dx1Px: Float,
        dy1Px: Float,
        dx2Px: Float,
        dy2Px: Float,
        durationMs: Long,
        density: Float,
        sensitivity: GestureSensitivity
    ): GestureTrigger? {
        val first = classifySwipe(dx1Px, dy1Px, durationMs, density, sensitivity) ?: return null
        val second = classifySwipe(dx2Px, dy2Px, durationMs, density, sensitivity) ?: return null
        return when {
            first == GestureTrigger.SwipeLeft && second == GestureTrigger.SwipeLeft -> GestureTrigger.TwoFingerSwipeLeft
            first == GestureTrigger.SwipeRight && second == GestureTrigger.SwipeRight -> GestureTrigger.TwoFingerSwipeRight
            else -> null
        }
    }
}
