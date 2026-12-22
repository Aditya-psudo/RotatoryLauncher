package com.rotarylauncher.core.data

import androidx.datastore.core.DataStore
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureBindingRepository
import com.rotarylauncher.core.model.GestureConfigValidator
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.SettingsLongPressOption
import com.rotarylauncher.core.model.SettingsZone
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProtoGestureBindingRepository @Inject constructor(
    private val dataStore: DataStore<Map<GestureTrigger, GestureAction>>
) : GestureBindingRepository {

    override fun observe(): Flow<Map<GestureTrigger, GestureAction>> = dataStore.data

    override suspend fun bind(trigger: GestureTrigger, action: GestureAction): Result<Unit> {
        var validationResult: Result<Map<GestureTrigger, GestureAction>> = Result.failure(IllegalStateException())
        dataStore.updateData { currentMap ->
            val candidate = GestureConfigValidator.validateUpdate(currentMap, trigger, action)
            validationResult = candidate
            candidate.getOrNull() ?: currentMap
        }
        return validationResult.map { }
    }

    override suspend fun setSettingsLongPressOption(option: SettingsLongPressOption): Result<Unit> {
        var validationResult: Result<Map<GestureTrigger, GestureAction>> = Result.failure(IllegalStateException())
        dataStore.updateData { currentMap ->
            val updated = currentMap.toMutableMap()
            val dividerAction = when (option) {
                SettingsLongPressOption.DividerHandle, SettingsLongPressOption.Both -> GestureAction.OpenLauncherSettings
                SettingsLongPressOption.EmptyBackground, SettingsLongPressOption.FingerStopOrnament -> GestureAction.None
            }
            val backgroundAction = when (option) {
                SettingsLongPressOption.EmptyBackground, SettingsLongPressOption.Both -> GestureAction.OpenLauncherSettings
                SettingsLongPressOption.DividerHandle, SettingsLongPressOption.FingerStopOrnament -> GestureAction.None
            }
            val ornamentAction = when (option) {
                SettingsLongPressOption.FingerStopOrnament -> GestureAction.OpenLauncherSettings
                else -> GestureAction.None
            }

            updated[GestureTrigger.LongPress(SettingsZone.DividerHandle)] = dividerAction
            updated[GestureTrigger.LongPress(SettingsZone.EmptyBackground)] = backgroundAction
            updated[GestureTrigger.LongPress(SettingsZone.FingerStopOrnament)] = ornamentAction

            val emptyBgCustom = updated[GestureTrigger.LongPressBackground] ?: GestureAction.None
            if (backgroundAction != GestureAction.None && emptyBgCustom != GestureAction.None) {
                validationResult = Result.failure(
                    IllegalStateException("Conflict: Clear Long-press Empty Background gesture first before binding Settings to Empty Background.")
                )
                currentMap
            } else if (GestureConfigValidator.hasSettingsRoute(updated)) {
                validationResult = Result.success(updated)
                updated
            } else {
                validationResult = Result.failure(IllegalStateException("Cannot remove the last route to Launcher Settings."))
                currentMap
            }
        }
        return validationResult.map { }
    }

    suspend fun replaceAll(bindings: Map<GestureTrigger, GestureAction>): Result<Unit> {
        if (!GestureConfigValidator.hasSettingsRoute(bindings)) {
            return Result.failure(IllegalStateException("Imported bindings must retain at least one route to Settings."))
        }
        dataStore.updateData { bindings }
        return Result.success(Unit)
    }
}
