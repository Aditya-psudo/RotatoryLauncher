package com.rotarylauncher.feature.home

import com.rotarylauncher.core.model.OverlayState
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultHomeCoordinatorTest {

    @Test
    fun `overlay priority prevents lower priority overlay from replacing higher priority`() {
        val coordinator = DefaultHomeCoordinator()

        coordinator.showOverlay(OverlayState.SettingsSheet)
        assertEquals(OverlayState.SettingsSheet, coordinator.overlayState.value)

        coordinator.showOverlay(OverlayState.LetterDrawer("A"))
        assertEquals(OverlayState.SettingsSheet, coordinator.overlayState.value)

        coordinator.showOverlay(OverlayState.AlphabetRing)
        assertEquals(OverlayState.SettingsSheet, coordinator.overlayState.value)
    }

    @Test
    fun `higher priority overlay replaces lower priority overlay`() {
        val coordinator = DefaultHomeCoordinator()

        coordinator.showOverlay(OverlayState.AlphabetRing)
        assertEquals(OverlayState.AlphabetRing, coordinator.overlayState.value)

        coordinator.showOverlay(OverlayState.LetterDrawer("B"))
        assertEquals(OverlayState.LetterDrawer("B"), coordinator.overlayState.value)

        coordinator.showOverlay(OverlayState.SettingsSheet)
        assertEquals(OverlayState.SettingsSheet, coordinator.overlayState.value)
    }

    @Test
    fun `dismissTopOverlay returns true when overlay active and false when none`() {
        val coordinator = DefaultHomeCoordinator()
        assertFalse(coordinator.dismissTopOverlay())

        coordinator.showOverlay(OverlayState.AlphabetRing)
        assertTrue(coordinator.dismissTopOverlay())
        assertEquals(OverlayState.None, coordinator.overlayState.value)
        assertFalse(coordinator.dismissTopOverlay())
    }

    @Test
    fun `onHomePressed dismisses overlays and emits reset event`() = runTest {
        val coordinator = DefaultHomeCoordinator()
        coordinator.showOverlay(OverlayState.SettingsSheet)

        val deferredReset = async(start = CoroutineStart.UNDISPATCHED) {
            coordinator.homeResetEvents.first()
        }
        coordinator.onHomePressed()

        deferredReset.await()
        assertEquals(OverlayState.None, coordinator.overlayState.value)
    }

    @Test
    fun `split ratio clamps within blueprint bounds`() {
        val coordinator = DefaultHomeCoordinator()
        assertEquals(0.45f, coordinator.splitRatio.value)

        coordinator.setSplitRatio(0.10f)
        assertEquals(0.30f, coordinator.splitRatio.value)

        coordinator.setSplitRatio(0.90f)
        assertEquals(0.70f, coordinator.splitRatio.value)

        coordinator.setSplitRatio(0.60f)
        assertEquals(0.60f, coordinator.splitRatio.value)
    }
}
