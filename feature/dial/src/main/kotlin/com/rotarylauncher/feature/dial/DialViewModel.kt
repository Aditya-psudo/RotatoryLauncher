package com.rotarylauncher.feature.dial

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rotarylauncher.core.apps.AppIconPipeline
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.DialMapping
import com.rotarylauncher.core.model.DialMappingRepository
import com.rotarylauncher.core.model.DialRingSpec
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.ui.dial.DialRingDefaults
import com.rotarylauncher.core.ui.dial.DialSlotState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DialUiState(
    val slots: Map<Int, DialSlotState> = emptyMap(),
    val settings: LauncherSettings = LauncherSettings(),
    val allApps: List<AppEntry> = emptyList(),
    val similarColorPairs: List<Pair<Int, Int>> = emptyList()
)

@HiltViewModel
class DialViewModel @Inject constructor(
    private val mappingRepository: DialMappingRepository,
    private val appCatalog: AppCatalog,
    private val iconPipeline: AppIconPipeline,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<DialUiState> = combine(
        mappingRepository.observeMappings(),
        appCatalog.apps,
        appCatalog.allApps,
        settingsRepository.observeSettings()
    ) { mappings, visibleApps, allInstalledApps, settings ->
        val appByComponent = allInstalledApps.associateBy {
            Triple(it.packageName, it.activityName, it.userSerial)
        }
        val slots = (0..9).associateWith { digit ->
            val mapping = mappings[digit]
            if (mapping == null) {
                DialSlotState(digit = digit, mapping = null, appEntry = null, isInstalled = false)
            } else {
                val installed = appCatalog.isTargetInstalled(mapping.target)
                val entry = when (val t = mapping.target) {
                    is LaunchTarget.App -> appByComponent[Triple(t.packageName, t.activityName, t.userSerial)]
                    is LaunchTarget.Shortcut -> allInstalledApps.firstOrNull {
                        it.packageName == t.packageName && it.userSerial == t.userSerial
                    }
                }
                val color = when {
                    !installed -> DialRingDefaults.GHOST_RING_COLOR_ARGB
                    mapping.ringColorArgb != null -> mapping.ringColorArgb
                    entry != null -> iconPipeline.extractDominantColor(entry)
                    else -> DialRingDefaults.DEFAULT_RING_COLOR_ARGB
                }
                DialSlotState(
                    digit = digit,
                    mapping = mapping,
                    appEntry = entry,
                    isInstalled = installed,
                    ringColorArgb = color
                )
            }
        }
        val slotColors = slots.mapNotNull { (digit, s) ->
            val color = s.ringColorArgb
            if (s.mapping != null && s.isInstalled && color != null) digit to color else null
        }.toMap()
        val similarPairs = DialRingSpec.findSimilarColorPairs(
            slotColors = slotColors,
            checkAllPairs = settings.checkAllRingColorPairs
        )
        DialUiState(
            slots = slots,
            settings = settings,
            allApps = visibleApps,
            similarColorPairs = similarPairs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DialUiState()
    )

    suspend fun loadIcon(entry: AppEntry, shapeConfig: IconShapeConfig, sizePx: Int): Bitmap? {
        return iconPipeline.loadIcon(entry, shapeConfig, sizePx)
    }

    fun launchSlot(digit: Int): Boolean {
        val slot = uiState.value.slots[digit] ?: return false
        val mapping = slot.mapping ?: return false
        if (!slot.isInstalled) return false
        return appCatalog.launch(mapping.target)
    }

    fun assignApp(digit: Int, app: AppEntry) {
        viewModelScope.launch {
            val dominant = iconPipeline.extractDominantColor(app)
            mappingRepository.assignMapping(
                DialMapping(
                    digit = digit,
                    target = LaunchTarget.App(app.packageName, app.activityName, app.userSerial),
                    label = app.label,
                    ringColorArgb = dominant
                )
            )
        }
    }

    fun assignShortcut(digit: Int, shortcut: AppShortcutEntry, appLabel: String) {
        viewModelScope.launch {
            mappingRepository.assignMapping(
                DialMapping(
                    digit = digit,
                    target = LaunchTarget.Shortcut(shortcut.packageName, shortcut.shortcutId, shortcut.userSerial),
                    label = "$appLabel: ${shortcut.label}"
                )
            )
        }
    }

    fun clearSlot(digit: Int) {
        viewModelScope.launch {
            mappingRepository.clearMapping(digit)
        }
    }

    fun getShortcutsForApp(app: AppEntry): List<AppShortcutEntry> {
        return appCatalog.getShortcuts(app.packageName, app.userSerial)
    }
}
