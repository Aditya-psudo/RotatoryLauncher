package com.rotarylauncher.core.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureConfigValidatorTest {

    @Test
    fun `validator rejects removing the last route to Launcher Settings`() {
        val defaults = GestureConfigValidator.defaultBindings()
        val result = GestureConfigValidator.validateUpdate(
            current = defaults,
            trigger = GestureTrigger.LongPress(SettingsZone.DividerHandle),
            newAction = GestureAction.None
        )
        assertTrue(result.isFailure)
    }

    @Test
    fun `validator allows removing divider route when another trigger still opens Settings`() {
        val withBackupRoute = GestureConfigValidator.defaultBindings().toMutableMap().apply {
            this[GestureTrigger.LongPress(SettingsZone.EmptyBackground)] = GestureAction.OpenLauncherSettings
        }
        val result = GestureConfigValidator.validateUpdate(
            current = withBackupRoute,
            trigger = GestureTrigger.LongPress(SettingsZone.DividerHandle),
            newAction = GestureAction.None
        )
        assertTrue(result.isSuccess)
        assertFalse(result.getOrThrow().values.none { it is GestureAction.OpenLauncherSettings })
    }

    @Test
    fun `validator rejects conflicting empty background long-press bindings`() {
        val current = GestureConfigValidator.defaultBindings().toMutableMap().apply {
            this[GestureTrigger.LongPress(SettingsZone.EmptyBackground)] = GestureAction.OpenLauncherSettings
        }
        val conflict = GestureConfigValidator.validateUpdate(
            current = current,
            trigger = GestureTrigger.LongPressBackground,
            newAction = GestureAction.OpenSearch
        )
        assertTrue(conflict.isFailure)
    }

    @Test
    fun `default bindings keep all new triggers unbound`() {
        val defaults = GestureConfigValidator.defaultBindings()
        assertTrue(defaults[GestureTrigger.TwoFingerSwipeLeft] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.TwoFingerSwipeRight] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.DiagonalSwipeUpLeft] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.DiagonalSwipeUpRight] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.DiagonalSwipeDownLeft] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.DiagonalSwipeDownRight] == GestureAction.None)
        assertTrue(defaults[GestureTrigger.LongPressBackground] == GestureAction.None)
    }
}
