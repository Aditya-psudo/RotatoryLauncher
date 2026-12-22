package com.rotarylauncher.feature.home

import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.OverlayState
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultHomeCoordinator @Inject constructor() : HomeCoordinator {

    private val _overlayState = MutableStateFlow<OverlayState>(OverlayState.None)
    override val overlayState: StateFlow<OverlayState> = _overlayState.asStateFlow()

    private val _splitRatio = MutableStateFlow(DEFAULT_SPLIT_RATIO)
    override val splitRatio: StateFlow<Float> = _splitRatio.asStateFlow()

    private val _homeResetEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val homeResetEvents: SharedFlow<Unit> = _homeResetEvents.asSharedFlow()

    private val _focusNotepadEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val focusNotepadEvents: SharedFlow<Unit> = _focusNotepadEvents.asSharedFlow()

    private val _openWidgetsPageEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val openWidgetsPageEvents: SharedFlow<Unit> = _openWidgetsPageEvents.asSharedFlow()

    private val _settingsRevealOrigin = MutableStateFlow<Pair<Float, Float>?>(null)
    override val settingsRevealOrigin: StateFlow<Pair<Float, Float>?> = _settingsRevealOrigin.asStateFlow()

    override fun showOverlay(state: OverlayState) {
        val current = _overlayState.value
        if (state == OverlayState.None || state.priority >= current.priority) {
            if (state !is OverlayState.SettingsSheet) {
                _settingsRevealOrigin.value = null
            }
            _overlayState.value = state
        }
    }

    override fun showSettingsSheet(originX: Float?, originY: Float?) {
        _settingsRevealOrigin.value = if (originX != null && originY != null) {
            originX to originY
        } else {
            null
        }
        showOverlay(OverlayState.SettingsSheet)
    }

    override fun dismissOverlay() {
        _settingsRevealOrigin.value = null
        _overlayState.value = OverlayState.None
    }

    override fun dismissTopOverlay(): Boolean {
        if (_overlayState.value == OverlayState.None) return false
        _settingsRevealOrigin.value = null
        _overlayState.value = OverlayState.None
        return true
    }

    override fun onHomePressed() {
        _settingsRevealOrigin.value = null
        _overlayState.value = OverlayState.None
        _homeResetEvents.tryEmit(Unit)
    }

    override fun requestFocusNotepad() {
        _focusNotepadEvents.tryEmit(Unit)
    }

    override fun requestOpenWidgetsPage() {
        dismissOverlay()
        _openWidgetsPageEvents.tryEmit(Unit)
    }

    override fun setSplitRatio(ratio: Float) {
        _splitRatio.value = ratio.coerceIn(MIN_SPLIT_RATIO, MAX_SPLIT_RATIO)
    }

    companion object {
        const val DEFAULT_SPLIT_RATIO = 0.45f
        const val MIN_SPLIT_RATIO = 0.30f
        const val MAX_SPLIT_RATIO = 0.70f
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class HomeModule {
    @Binds
    abstract fun bindHomeCoordinator(impl: DefaultHomeCoordinator): HomeCoordinator
}
