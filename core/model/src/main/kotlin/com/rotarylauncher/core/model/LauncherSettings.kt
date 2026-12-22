package com.rotarylauncher.core.model

import kotlinx.coroutines.flow.Flow

enum class HapticProfile {
    Off,
    Subtle,
    Authentic
}

data class LauncherSettings(
    val splitRatio: Float = 0.45f,
    val dialScale: Float = 1.0f,
    val dialInteractionMode: DialInteractionMode = DialInteractionMode.QuickTap,
    val dialDisplayMode: DialDisplayMode = DialDisplayMode.NumeralOnly,
    val dialSkin: DialSkinId = DialSkinId.IronAndGold,
    val hapticProfile: HapticProfile = HapticProfile.Authentic,
    val magnifierHoldTimeMs: Int = 350,
    val settingsHoldTimeMs: Int = 500,
    val settingsLongPressOption: SettingsLongPressOption = SettingsLongPressOption.DividerHandle,
    val swipesAnywhereOnDialHalf: Boolean = true,
    val gestureSensitivity: GestureSensitivity = GestureSensitivity.Medium,
    val notepadPageCount: Int = 5,
    val notepadFontSizeSp: Float = 16f,
    val notepadMonospace: Boolean = false,
    val iconShapeConfig: IconShapeConfig = IconShapeConfig(),
    val autoLaunchSingleLetterResult: Boolean = false,
    val webSearchFallback: Boolean = true,
    val letterDrawerGrid: Boolean = false,
    val alphabetRingScale: Float = 1.0f,
    val appSortOrder: AppSortOrder = AppSortOrder.Alphabetical,
    val dialRingEnabled: Boolean = false,
    val dialRingStyle: DialRingStyle = DialRingStyle.Individual,
    val revealAppsOnMove: Boolean = true,
    val checkAllRingColorPairs: Boolean = false,
    val widgetsPageEnabled: Boolean = true
)

interface SettingsRepository {
    fun observeSettings(): Flow<LauncherSettings>
    suspend fun update(transform: (LauncherSettings) -> LauncherSettings)
}
