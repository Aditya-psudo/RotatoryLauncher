package com.rotarylauncher.feature.gestures

import com.rotarylauncher.core.model.GestureSensitivity
import com.rotarylauncher.core.model.GestureTrigger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureClassifierTest {

    @Test
    fun `24dp edge margin excludes system back gesture regions`() {
        val density = 3f
        val edgePx = 24f * density
        val widthPx = 1080f

        assertFalse(GestureClassifier.isInsideSafeArea(10f, widthPx, edgePx))
        assertFalse(GestureClassifier.isInsideSafeArea(widthPx - 10f, widthPx, edgePx))
        assertTrue(GestureClassifier.isInsideSafeArea(widthPx / 2f, widthPx, edgePx))
    }

    @Test
    fun `swipe classifier detects all four cardinal and four diagonal directions within 45 deg cones`() {
        val density = 2f
        val sens = GestureSensitivity.Medium

        // Cardinals
        assertEquals(GestureTrigger.SwipeRight, GestureClassifier.classifySwipe(160f, 0f, 150L, density, sens))
        assertEquals(GestureTrigger.SwipeLeft, GestureClassifier.classifySwipe(-160f, 0f, 150L, density, sens))
        assertEquals(GestureTrigger.SwipeDown, GestureClassifier.classifySwipe(0f, 160f, 150L, density, sens))
        assertEquals(GestureTrigger.SwipeUp, GestureClassifier.classifySwipe(0f, -160f, 150L, density, sens))

        // Diagonals (45 deg axes)
        assertEquals(GestureTrigger.DiagonalSwipeDownRight, GestureClassifier.classifySwipe(140f, 140f, 150L, density, sens))
        assertEquals(GestureTrigger.DiagonalSwipeDownLeft, GestureClassifier.classifySwipe(-140f, 140f, 150L, density, sens))
        assertEquals(GestureTrigger.DiagonalSwipeUpLeft, GestureClassifier.classifySwipe(-140f, -140f, 150L, density, sens))
        assertEquals(GestureTrigger.DiagonalSwipeUpRight, GestureClassifier.classifySwipe(140f, -140f, 150L, density, sens))

        // Boundary check near 45 deg +- 20 deg (~25 deg -> still DiagonalSwipeDownRight)
        assertEquals(
            GestureTrigger.DiagonalSwipeDownRight,
            GestureClassifier.classifySwipe(180f, 84f, 150L, density, sens) // atan2(84,180) ≈ 25 deg
        )
        // Below 48 dp returns null
        assertNull(GestureClassifier.classifySwipe(60f, 60f, 80L, density, sens))
    }

    @Test
    fun `two-finger classifier requires both fingers moving horizontally in the same direction`() {
        val density = 2f
        val sens = GestureSensitivity.Medium

        assertEquals(
            GestureTrigger.TwoFingerSwipeLeft,
            GestureClassifier.classifyTwoFingerSwipe(-160f, 10f, -150f, -10f, 160L, density, sens)
        )
        assertEquals(
            GestureTrigger.TwoFingerSwipeRight,
            GestureClassifier.classifyTwoFingerSwipe(160f, 5f, 150f, -5f, 160L, density, sens)
        )
        // Opposing directions must not trigger
        assertNull(
            GestureClassifier.classifyTwoFingerSwipe(-160f, 0f, 160f, 0f, 160L, density, sens)
        )
        // Single finger short (< 48dp) must not trigger
        assertNull(
            GestureClassifier.classifyTwoFingerSwipe(160f, 0f, 30f, 0f, 160L, density, sens)
        )
    }
}
