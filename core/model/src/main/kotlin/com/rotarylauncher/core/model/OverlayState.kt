package com.rotarylauncher.core.model

/**
 * Overlays rendered by HomeOverlayHost above the split home layout.
 * Priority order (highest to lowest): SettingsSheet -> LetterDrawer / Search -> AlphabetRing -> None.
 */
sealed interface OverlayState {
    val priority: Int

    data object None : OverlayState {
        override val priority: Int = 0
    }

    data object AlphabetRing : OverlayState {
        override val priority: Int = 1
    }

    data class LetterDrawer(val letter: String) : OverlayState {
        override val priority: Int = 2
    }

    data object Search : OverlayState {
        override val priority: Int = 2
    }

    data object FullAppDrawer : OverlayState {
        override val priority: Int = 2
    }

    data object SettingsSheet : OverlayState {
        override val priority: Int = 3
    }
}
