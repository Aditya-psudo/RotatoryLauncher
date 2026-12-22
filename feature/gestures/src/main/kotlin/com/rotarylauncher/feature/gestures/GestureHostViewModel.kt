package com.rotarylauncher.feature.gestures

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rotarylauncher.core.model.ExecutionResult
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureBindingRepository
import com.rotarylauncher.core.model.GestureConfigValidator
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class GestureHostUiState(
    val bindings: Map<GestureTrigger, GestureAction> = GestureConfigValidator.defaultBindings(),
    val settings: LauncherSettings = LauncherSettings()
)

@HiltViewModel
class GestureHostViewModel @Inject constructor(
    bindingRepository: GestureBindingRepository,
    settingsRepository: SettingsRepository,
    private val actionExecutor: DefaultGestureActionExecutor
) : ViewModel() {

    val uiState: StateFlow<GestureHostUiState> = combine(
        bindingRepository.observe(),
        settingsRepository.observeSettings()
    ) { bindings, settings ->
        GestureHostUiState(bindings = bindings, settings = settings)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GestureHostUiState()
    )

    private val _pendingPermissionPrompt = MutableStateFlow<ExecutionResult.NeedsPermission?>(null)
    val pendingPermissionPrompt: StateFlow<ExecutionResult.NeedsPermission?> =
        _pendingPermissionPrompt.asStateFlow()

    private val _ghostOrErrorNotice = MutableStateFlow<String?>(null)
    val ghostOrErrorNotice: StateFlow<String?> = _ghostOrErrorNotice.asStateFlow()

    fun dispatchTrigger(
        trigger: GestureTrigger,
        originX: Float? = null,
        originY: Float? = null
    ): Boolean {
        val action = uiState.value.bindings[trigger] ?: GestureAction.None
        if (action == GestureAction.None) return false
        when (val result = actionExecutor.executeAt(action, originX, originY)) {
            is ExecutionResult.NeedsPermission -> _pendingPermissionPrompt.value = result
            is ExecutionResult.Failed -> _ghostOrErrorNotice.value = result.reason
            ExecutionResult.Success -> Unit
        }
        return true
    }

    fun dismissPermissionPrompt() {
        _pendingPermissionPrompt.value = null
    }

    fun dismissNotice() {
        _ghostOrErrorNotice.value = null
    }
}
