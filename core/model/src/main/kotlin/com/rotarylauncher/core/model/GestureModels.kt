package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow

enum class SettingsZone {
    DividerHandle,
    EmptyBackground,
    FingerStopOrnament
}

enum class SettingsLongPressOption {
    DividerHandle,
    EmptyBackground,
    Both,
    FingerStopOrnament
}

sealed interface GestureTrigger {
    data object SwipeLeft : GestureTrigger
    data object SwipeRight : GestureTrigger
    data object SwipeDown : GestureTrigger
    data object SwipeUp : GestureTrigger
    data object DoubleTapBackground : GestureTrigger
    data object TwoFingerSwipeLeft : GestureTrigger
    data object TwoFingerSwipeRight : GestureTrigger
    data object DiagonalSwipeUpLeft : GestureTrigger
    data object DiagonalSwipeUpRight : GestureTrigger
    data object DiagonalSwipeDownLeft : GestureTrigger
    data object DiagonalSwipeDownRight : GestureTrigger
    data object LongPressBackground : GestureTrigger
    data class LongPress(val zone: SettingsZone) : GestureTrigger
}

sealed interface GestureAction {
    data class Launch(val target: LaunchTarget, val label: String = "") : GestureAction
    data object OpenLauncherSettings : GestureAction
    data object OpenSearch : GestureAction
    data object OpenAppDrawer : GestureAction
    data object ExpandNotifications : GestureAction
    data object LockScreen : GestureAction
    data object ToggleFlashlight : GestureAction
    data object FocusNotepad : GestureAction
    data object None : GestureAction
}

sealed interface ExecutionResult {
    data object Success : ExecutionResult
    data class NeedsPermission(
        val permissionTitle: String,
        val explanation: String,
        val permissionType: PermissionType
    ) : ExecutionResult
    data class Failed(val reason: String) : ExecutionResult
}

enum class PermissionType {
    AccessibilityService
}

enum class GestureSensitivity(val minVelocityDpPerSec: Float, val coneHalfAngleDeg: Float) {
    Low(minVelocityDpPerSec = 420f, coneHalfAngleDeg = 18f),
    Medium(minVelocityDpPerSec = 240f, coneHalfAngleDeg = 22.5f),
    High(minVelocityDpPerSec = 120f, coneHalfAngleDeg = 22.5f)
}

object GestureConfigValidator {
    fun hasSettingsRoute(bindings: Map<GestureTrigger, GestureAction>): Boolean {
        return bindings.values.any { it is GestureAction.OpenLauncherSettings }
    }

    fun validateUpdate(
        current: Map<GestureTrigger, GestureAction>,
        trigger: GestureTrigger,
        newAction: GestureAction
    ): Result<Map<GestureTrigger, GestureAction>> {
        val updated = current.toMutableMap().apply {
            this[trigger] = newAction
        }
        if (!hasSettingsRoute(updated)) {
            return Result.failure(
                IllegalStateException(
                    "Cannot remove the last route to Launcher Settings."
                )
            )
        }
        val emptyBgSettingsAction = updated[GestureTrigger.LongPress(SettingsZone.EmptyBackground)] ?: GestureAction.None
        val emptyBgCustomAction = updated[GestureTrigger.LongPressBackground] ?: GestureAction.None
        if (emptyBgSettingsAction != GestureAction.None && emptyBgCustomAction != GestureAction.None) {
            return Result.failure(
                IllegalStateException(
                    "Conflict: Empty background long-press cannot have both a Settings binding and a background gesture binding. Clear one first."
                )
            )
        }
        return Result.success(updated)
    }

    fun defaultBindings(): Map<GestureTrigger, GestureAction> = mapOf(
        GestureTrigger.LongPress(SettingsZone.DividerHandle) to GestureAction.OpenLauncherSettings,
        GestureTrigger.LongPress(SettingsZone.EmptyBackground) to GestureAction.None,
        GestureTrigger.LongPress(SettingsZone.FingerStopOrnament) to GestureAction.None,
        GestureTrigger.SwipeLeft to GestureAction.None,
        GestureTrigger.SwipeRight to GestureAction.None,
        GestureTrigger.SwipeDown to GestureAction.ExpandNotifications,
        GestureTrigger.SwipeUp to GestureAction.OpenAppDrawer,
        GestureTrigger.DoubleTapBackground to GestureAction.LockScreen,
        GestureTrigger.TwoFingerSwipeLeft to GestureAction.None,
        GestureTrigger.TwoFingerSwipeRight to GestureAction.None,
        GestureTrigger.DiagonalSwipeUpLeft to GestureAction.None,
        GestureTrigger.DiagonalSwipeUpRight to GestureAction.None,
        GestureTrigger.DiagonalSwipeDownLeft to GestureAction.None,
        GestureTrigger.DiagonalSwipeDownRight to GestureAction.None,
        GestureTrigger.LongPressBackground to GestureAction.None
    )
}

interface GestureBindingRepository {
    fun observe(): Flow<Map<GestureTrigger, GestureAction>>
    suspend fun bind(trigger: GestureTrigger, action: GestureAction): Result<Unit>
    suspend fun setSettingsLongPressOption(option: SettingsLongPressOption): Result<Unit>
}

interface GestureActionExecutor {
    suspend fun execute(action: GestureAction): ExecutionResult
}
