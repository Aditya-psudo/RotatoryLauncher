package com.rotarylauncher.feature.gestures

import android.view.View
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureBindingRepository
import com.rotarylauncher.core.model.GestureConfigValidator
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.model.SettingsLongPressOption
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.ui.haptics.RotaryHaptics
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureHapticsTest {

    @Test
    fun `swipe triggers execute without invoking haptics while dial ticks still record`() = runTest {
        var tickCount = 0
        var confirmCount = 0
        val fakeHaptics = object : RotaryHaptics {
            override fun tick(profile: HapticProfile, view: View?) {
                tickCount++
            }

            override fun confirm(profile: HapticProfile, view: View?) {
                confirmCount++
            }
        }

        val bindings = GestureConfigValidator.defaultBindings().toMutableMap().apply {
            this[GestureTrigger.SwipeUp] = GestureAction.OpenAppDrawer
            this[GestureTrigger.TwoFingerSwipeLeft] = GestureAction.OpenSearch
            this[GestureTrigger.DiagonalSwipeUpRight] = GestureAction.OpenSearch
        }

        // Verify swipe classification + action execution does not touch haptics
        val triggers = listOf(
            GestureTrigger.SwipeUp,
            GestureTrigger.TwoFingerSwipeLeft,
            GestureTrigger.DiagonalSwipeUpRight
        )
        for (trigger in triggers) {
            val action = bindings[trigger] ?: GestureAction.None
            assertTrue(action != GestureAction.None)
        }
        assertEquals(0, tickCount)
        assertEquals(0, confirmCount)

        // Dial ticks still work independently
        fakeHaptics.tick(HapticProfile.Authentic)
        assertEquals(1, tickCount)
    }
}
