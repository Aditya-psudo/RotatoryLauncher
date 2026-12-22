package com.rotarylauncher.feature.settings

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rotarylauncher.core.apps.AppIconPipeline
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppPreferencesRepository
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.AppSortOrder
import com.rotarylauncher.core.model.BackupRepository
import com.rotarylauncher.core.model.DialDisplayMode
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialMapping
import com.rotarylauncher.core.model.DialMappingRepository
import com.rotarylauncher.core.model.DialRingSpec
import com.rotarylauncher.core.model.DialRingStyle
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureBindingRepository
import com.rotarylauncher.core.model.GestureConfigValidator
import com.rotarylauncher.core.model.GestureSensitivity
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.model.HiddenAppEntry
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.RenamedAppEntry
import com.rotarylauncher.core.model.SettingsLongPressOption
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.model.WidgetIdDeleter
import com.rotarylauncher.core.model.WidgetRepository
import com.rotarylauncher.core.ui.dial.DialRingDefaults
import com.rotarylauncher.core.ui.dial.DialSlotState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val dialMappings: Map<Int, DialMapping> = emptyMap(),
    val dialPreviewSlots: Map<Int, DialSlotState> = emptyMap(),
    val similarColorPairs: List<Pair<Int, Int>> = emptyList(),
    val gestureBindings: Map<GestureTrigger, GestureAction> = GestureConfigValidator.defaultBindings(),
    val allApps: List<AppEntry> = emptyList(),
    val hiddenApps: List<HiddenAppEntry> = emptyList(),
    val renamedApps: List<RenamedAppEntry> = emptyList(),
    val warningMessage: String? = null,
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val dialMappingRepository: DialMappingRepository,
    private val gestureBindingRepository: GestureBindingRepository,
    private val appCatalog: AppCatalog,
    private val iconPipeline: AppIconPipeline,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val backupRepository: BackupRepository,
    private val widgetRepository: WidgetRepository,
    private val widgetIdDeleter: WidgetIdDeleter,
    private val coordinator: HomeCoordinator
) : ViewModel() {

    private val _warningMessage = MutableStateFlow<String?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private val coreFlows = combine(
        settingsRepository.observeSettings(),
        dialMappingRepository.observeMappings(),
        gestureBindingRepository.observe(),
        appCatalog.allApps
    ) { settings, mappings, bindings, apps ->
        Quad(settings, mappings, bindings, apps)
    }

    private val prefFlows = combine(
        appPreferencesRepository.observeHiddenApps(),
        appPreferencesRepository.observeRenamedApps(),
        _warningMessage,
        _statusMessage
    ) { hidden, renamed, warning, status ->
        Quad(hidden, renamed, warning, status)
    }

    val uiState: StateFlow<SettingsUiState> = combine(coreFlows, prefFlows) { core, prefs ->
        val settings = core.first
        val mappings = core.second
        val apps = core.fourth
        val appByComponent = apps.associateBy { Triple(it.packageName, it.activityName, it.userSerial) }
        val previewSlots = (0..9).associateWith { digit ->
            val m = mappings[digit]
            if (m == null) {
                DialSlotState(digit = digit, mapping = null, appEntry = null, isInstalled = false)
            } else {
                val installed = appCatalog.isTargetInstalled(m.target)
                val entry = when (val t = m.target) {
                    is LaunchTarget.App -> appByComponent[Triple(t.packageName, t.activityName, t.userSerial)]
                    is LaunchTarget.Shortcut -> apps.firstOrNull {
                        it.packageName == t.packageName && it.userSerial == t.userSerial
                    }
                }
                val color = when {
                    !installed -> DialRingDefaults.GHOST_RING_COLOR_ARGB
                    m.ringColorArgb != null -> m.ringColorArgb
                    entry != null -> iconPipeline.extractDominantColor(entry)
                    else -> DialRingDefaults.DEFAULT_RING_COLOR_ARGB
                }
                DialSlotState(
                    digit = digit,
                    mapping = m,
                    appEntry = entry,
                    isInstalled = installed,
                    ringColorArgb = color
                )
            }
        }
        val slotColors = previewSlots.mapNotNull { (digit, s) ->
            val color = s.ringColorArgb
            if (s.mapping != null && s.isInstalled && color != null) digit to color else null
        }.toMap()
        val similarPairs = DialRingSpec.findSimilarColorPairs(
            slotColors = slotColors,
            checkAllPairs = settings.checkAllRingColorPairs
        )

        SettingsUiState(
            settings = settings,
            dialMappings = mappings,
            dialPreviewSlots = previewSlots,
            similarColorPairs = similarPairs,
            gestureBindings = core.third,
            allApps = apps,
            hiddenApps = prefs.first,
            renamedApps = prefs.second,
            warningMessage = prefs.third,
            statusMessage = prefs.fourth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    suspend fun loadIcon(entry: AppEntry, shapeConfig: IconShapeConfig, sizePx: Int): Bitmap? {
        return iconPipeline.loadIcon(entry, shapeConfig, sizePx)
    }

    fun getShortcutsForApp(app: AppEntry): List<AppShortcutEntry> {
        return appCatalog.getShortcuts(app.packageName, app.userSerial)
    }

    fun isTargetInstalled(target: LaunchTarget): Boolean {
        return appCatalog.isTargetInstalled(target)
    }

    fun updateSplitRatio(ratio: Float) {
        val clamped = ratio.coerceIn(0.30f, 0.70f)
        coordinator.setSplitRatio(clamped)
        updateSettings { it.copy(splitRatio = clamped) }
    }

    fun updateDialScale(scale: Float) = updateSettings { it.copy(dialScale = scale.coerceIn(0.75f, 1.25f)) }
    fun updateNotepadFontSize(sp: Float) = updateSettings { it.copy(notepadFontSizeSp = sp.coerceIn(12f, 24f)) }
    fun updateNotepadMonospace(mono: Boolean) = updateSettings { it.copy(notepadMonospace = mono) }
    fun updateNotepadPageCount(count: Int) = updateSettings { it.copy(notepadPageCount = count.coerceIn(1, 10)) }
    fun updateWidgetsPageEnabled(enabled: Boolean) = updateSettings { it.copy(widgetsPageEnabled = enabled) }

    fun manageWidgets() {
        viewModelScope.launch {
            if (!uiState.value.settings.widgetsPageEnabled) {
                settingsRepository.update { it.copy(widgetsPageEnabled = true) }
            }
            coordinator.requestOpenWidgetsPage()
        }
    }

    fun resetWidgets() {
        viewModelScope.launch {
            val saved = widgetRepository.getAll()
            saved.forEach { widgetIdDeleter.deleteAppWidgetId(it.appWidgetId) }
            widgetRepository.deleteAll()
            _warningMessage.value = null
            _statusMessage.value = "All widgets removed."
        }
    }

    fun updateDialInteractionMode(mode: DialInteractionMode) = updateSettings { it.copy(dialInteractionMode = mode) }
    fun updateDialDisplayMode(mode: DialDisplayMode) = updateSettings { it.copy(dialDisplayMode = mode) }
    fun updateDialSkin(skin: DialSkinId) {
        iconPipeline.bumpThemeVersion()
        updateSettings { it.copy(dialSkin = skin) }
    }
    fun updateHapticProfile(profile: HapticProfile) = updateSettings { it.copy(hapticProfile = profile) }
    fun updateDialRingEnabled(enabled: Boolean) = updateSettings { it.copy(dialRingEnabled = enabled) }
    fun updateDialRingStyle(style: DialRingStyle) = updateSettings { it.copy(dialRingStyle = style) }
    fun updateRevealAppsOnMove(enabled: Boolean) = updateSettings { it.copy(revealAppsOnMove = enabled) }
    fun updateCheckAllRingColorPairs(enabled: Boolean) = updateSettings { it.copy(checkAllRingColorPairs = enabled) }

    fun assignDialSlot(digit: Int, app: AppEntry) {
        viewModelScope.launch {
            val dominant = iconPipeline.extractDominantColor(app)
            dialMappingRepository.assignMapping(
                DialMapping(
                    digit = digit,
                    target = LaunchTarget.App(app.packageName, app.activityName, app.userSerial),
                    label = app.label,
                    ringColorArgb = dominant
                )
            )
        }
    }

    fun updateSlotRingColor(digit: Int, colorArgb: Int?) {
        val current = uiState.value.dialMappings[digit] ?: return
        viewModelScope.launch {
            dialMappingRepository.assignMapping(current.copy(ringColorArgb = colorArgb))
        }
    }

    fun clearDialSlot(digit: Int) {
        viewModelScope.launch {
            dialMappingRepository.clearMapping(digit)
        }
    }

    fun updateMagnifierHoldTime(ms: Int) = updateSettings { it.copy(magnifierHoldTimeMs = ms.coerceIn(200, 800)) }
    fun updateAlphabetRingScale(scale: Float) = updateSettings { it.copy(alphabetRingScale = scale.coerceIn(0.75f, 1.25f)) }
    fun updateAutoLaunchSingleResult(enabled: Boolean) = updateSettings { it.copy(autoLaunchSingleLetterResult = enabled) }
    fun updateWebSearchFallback(enabled: Boolean) = updateSettings { it.copy(webSearchFallback = enabled) }
    fun updateLetterDrawerGrid(grid: Boolean) = updateSettings { it.copy(letterDrawerGrid = grid) }

    fun updateSettingsHoldTime(ms: Int) = updateSettings { it.copy(settingsHoldTimeMs = ms.coerceIn(300, 1000)) }
    fun updateGestureSensitivity(sens: GestureSensitivity) = updateSettings { it.copy(gestureSensitivity = sens) }

    fun updateSettingsLongPressOption(option: SettingsLongPressOption) {
        viewModelScope.launch {
            val result = gestureBindingRepository.setSettingsLongPressOption(option)
            if (result.isSuccess) {
                _warningMessage.value = null
                settingsRepository.update { it.copy(settingsLongPressOption = option) }
            } else {
                _warningMessage.value = result.exceptionOrNull()?.message
            }
        }
    }

    fun updateGestureBinding(trigger: GestureTrigger, action: GestureAction) {
        viewModelScope.launch {
            val result = gestureBindingRepository.bind(trigger, action)
            _warningMessage.value = if (result.isFailure) {
                result.exceptionOrNull()?.message ?: "Cannot remove the last route to Launcher Settings."
            } else {
                null
            }
        }
    }

    fun updateIconShape(shapeId: IconShapeId) {
        iconPipeline.bumpThemeVersion()
        updateSettings { it.copy(iconShapeConfig = it.iconShapeConfig.copy(shapeId = shapeId)) }
    }

    fun updateSquareCornerPercent(percent: Float) {
        iconPipeline.bumpThemeVersion()
        updateSettings {
            it.copy(iconShapeConfig = it.iconShapeConfig.copy(squareCornerPercent = percent.coerceIn(0f, 0.12f)))
        }
    }

    fun updateSquircleExponent(exponent: Float) {
        iconPipeline.bumpThemeVersion()
        updateSettings {
            it.copy(iconShapeConfig = it.iconShapeConfig.copy(squircleExponent = exponent.coerceIn(2f, 8f)))
        }
    }

    fun updateAutoBackdrop(enabled: Boolean) {
        iconPipeline.bumpThemeVersion()
        updateSettings { it.copy(iconShapeConfig = it.iconShapeConfig.copy(autoBackdrop = enabled)) }
    }

    fun updateThemedIcons(enabled: Boolean) {
        iconPipeline.bumpThemeVersion()
        updateSettings { it.copy(iconShapeConfig = it.iconShapeConfig.copy(themedIcons = enabled)) }
    }

    fun updateAppSortOrder(sortOrder: AppSortOrder) = updateSettings { it.copy(appSortOrder = sortOrder) }

    fun setAppHidden(entry: AppEntry, hidden: Boolean) {
        viewModelScope.launch {
            if (hidden) {
                appPreferencesRepository.hideApp(entry.packageName, entry.activityName, entry.userSerial)
            } else {
                appPreferencesRepository.unhideApp(entry.packageName, entry.activityName, entry.userSerial)
            }
        }
    }

    fun renameApp(entry: AppEntry, customLabel: String) {
        viewModelScope.launch {
            appPreferencesRepository.renameApp(entry.packageName, entry.activityName, entry.userSerial, customLabel)
        }
    }

    fun clearRename(entry: AppEntry) {
        viewModelScope.launch {
            appPreferencesRepository.clearRename(entry.packageName, entry.activityName, entry.userSerial)
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { backupRepository.exportJson() }
                .onSuccess { json ->
                    _statusMessage.value = "Backup ready (${json.length} chars)."
                    onReady(json)
                }
                .onFailure { e ->
                    _warningMessage.value = "Export failed: ${e.message}"
                }
        }
    }

    fun importBackup(json: String) {
        viewModelScope.launch {
            val result = backupRepository.importJson(json)
            if (result.isSuccess) {
                _warningMessage.value = null
                val pendingRebind = widgetRepository.getAll().filter { it.needsRebind }
                _statusMessage.value = if (pendingRebind.isEmpty()) {
                    "Backup restored successfully."
                } else {
                    val names = pendingRebind.joinToString(", ") {
                        it.providerClass.substringAfterLast('.')
                    }
                    "Backup restored. Re-add widgets on the Widgets page: $names"
                }
            } else {
                _warningMessage.value = "Restore failed: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearMessages() {
        _warningMessage.value = null
        _statusMessage.value = null
    }

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        viewModelScope.launch {
            settingsRepository.update(transform)
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
