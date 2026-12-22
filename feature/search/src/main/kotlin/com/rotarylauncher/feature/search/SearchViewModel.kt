package com.rotarylauncher.feature.search

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rotarylauncher.core.apps.AppIconPipeline
import com.rotarylauncher.core.model.AppCatalog
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppPreferencesRepository
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.model.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val apps: List<AppEntry> = emptyList(),
    val buckets: Map<String, List<AppEntry>> = emptyMap(),
    val bucketOrder: List<String> = emptyList(),
    val settings: LauncherSettings = LauncherSettings()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val appCatalog: AppCatalog,
    private val iconPipeline: AppIconPipeline,
    private val settingsRepository: SettingsRepository,
    private val appPreferencesRepository: AppPreferencesRepository,
    private val coordinator: HomeCoordinator
) : ViewModel() {

    val uiState: StateFlow<SearchUiState> = combine(
        appCatalog.apps,
        appCatalog.buckets,
        appCatalog.bucketOrder,
        settingsRepository.observeSettings()
    ) { apps, buckets, order, settings ->
        SearchUiState(
            apps = apps,
            buckets = buckets,
            bucketOrder = order,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState()
    )

    suspend fun loadIcon(entry: AppEntry, shapeConfig: IconShapeConfig, sizePx: Int): Bitmap? {
        return iconPipeline.loadIcon(entry, shapeConfig, sizePx)
    }

    fun selectBucketAtOffset(
        offsetX: Float,
        offsetY: Float,
        dialRadiusPx: Float,
        screenWidthPx: Float,
        density: Float
    ) {
        val state = uiState.value
        val radii = AlphabetRingMath.computeRadii(
            dialRadiusPx = dialRadiusPx,
            fullWidthPx = screenWidthPx,
            density = density,
            ringScaleSetting = state.settings.alphabetRingScale
        )
        val nonEmpty = state.buckets.filterValues { it.isNotEmpty() }.keys
        val hit = AlphabetRingMath.hitTestBucket(
            dx = offsetX,
            dy = offsetY,
            innerCancelRadiusPx = radii.innerCancelRadiusPx,
            midRingSplitPx = radii.midRingSplitPx,
            outerCancelRadiusPx = radii.outerCancelRadiusPx,
            buckets = state.bucketOrder,
            nonEmptyBuckets = nonEmpty
        )
        if (hit != null) {
            selectBucketFromRing(hit)
        } else {
            coordinator.dismissOverlay()
        }
    }

    fun selectBucketFromRing(letter: String) {
        val state = uiState.value
        val bucketApps = state.buckets[letter].orEmpty()
        if (bucketApps.isEmpty()) {
            coordinator.dismissOverlay()
            return
        }
        if (state.settings.autoLaunchSingleLetterResult && bucketApps.size == 1) {
            appCatalog.launchApp(bucketApps.first())
            coordinator.dismissOverlay()
        } else {
            coordinator.showOverlay(OverlayState.LetterDrawer(letter))
        }
    }

    fun switchLetter(letter: String) {
        coordinator.showOverlay(OverlayState.LetterDrawer(letter))
    }

    fun launchApp(entry: AppEntry) {
        appCatalog.launchApp(entry)
        coordinator.dismissOverlay()
    }

    fun launchShortcut(shortcut: AppShortcutEntry) {
        appCatalog.launch(
            LaunchTarget.Shortcut(
                packageName = shortcut.packageName,
                shortcutId = shortcut.shortcutId,
                userSerial = shortcut.userSerial
            )
        )
        coordinator.dismissOverlay()
    }

    fun getShortcuts(entry: AppEntry): List<AppShortcutEntry> {
        return appCatalog.getShortcuts(entry.packageName, entry.userSerial)
    }

    fun openAppInfo(entry: AppEntry) {
        appCatalog.openAppInfo(entry)
    }

    fun hideApp(entry: AppEntry) {
        viewModelScope.launch {
            appPreferencesRepository.hideApp(entry.packageName, entry.activityName, entry.userSerial)
        }
    }

    fun requestUninstall(entry: AppEntry) {
        appCatalog.requestUninstall(entry)
    }

    fun toggleDrawerGrid() {
        viewModelScope.launch {
            settingsRepository.update { it.copy(letterDrawerGrid = !it.letterDrawerGrid) }
        }
    }

    fun launchWebSearch(context: Context, query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val uri = Uri.parse("https://www.google.com/search?q=" + Uri.encode(trimmed))
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
        coordinator.dismissOverlay()
    }

    fun dismiss() {
        coordinator.dismissOverlay()
    }
}
