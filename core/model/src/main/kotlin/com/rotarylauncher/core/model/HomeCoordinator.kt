package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Coordinates cross-feature state and single-overlay ownership on the home screen.
 * Feature modules depend only on :core:model and communicate through this interface.
 */
interface HomeCoordinator {
    val overlayState: StateFlow<OverlayState>
    val splitRatio: StateFlow<Float>
    val homeResetEvents: SharedFlow<Unit>
    val focusNotepadEvents: SharedFlow<Unit>
    val openWidgetsPageEvents: SharedFlow<Unit>
    val settingsRevealOrigin: StateFlow<Pair<Float, Float>?>

    fun showOverlay(state: OverlayState)
    fun showSettingsSheet(originX: Float? = null, originY: Float? = null)
    fun dismissOverlay()
    fun dismissTopOverlay(): Boolean
    fun onHomePressed()
    fun requestFocusNotepad()
    fun requestOpenWidgetsPage()
    fun setSplitRatio(ratio: Float)
}
