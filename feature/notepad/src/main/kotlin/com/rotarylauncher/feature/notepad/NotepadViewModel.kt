package com.rotarylauncher.feature.notepad

import android.appwidget.AppWidgetProviderInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.NotePage
import com.rotarylauncher.core.model.NoteRepository
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.model.WidgetGridMath
import com.rotarylauncher.core.model.WidgetPlacement
import com.rotarylauncher.core.model.WidgetRepository
import com.rotarylauncher.core.model.WidgetSizeConstraints
import com.rotarylauncher.feature.notepad.widgets.WidgetAppGroup
import com.rotarylauncher.feature.notepad.widgets.WidgetHostController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotepadUiState(
    val pages: List<NotePage> = emptyList(),
    val settings: LauncherSettings = LauncherSettings()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotepadViewModel @Inject constructor(
    private val noteRepository: NoteRepository,
    private val settingsRepository: SettingsRepository,
    private val widgetRepository: WidgetRepository,
    val widgetHostController: WidgetHostController
) : ViewModel() {

    private val settingsFlow = settingsRepository.observeSettings()

    val pages: StateFlow<List<NotePage>> = settingsFlow
        .flatMapLatest { settings ->
            noteRepository.observePages(settings.notepadPageCount)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = (0 until 5).map {
                NotePage(pageIndex = it, title = "Page ${it + 1}", body = "", pinned = false, updatedAt = 0L)
            }
        )

    val settings: StateFlow<LauncherSettings> = settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherSettings()
    )

    val widgets: StateFlow<List<WidgetPlacement>> = widgetRepository.observeWidgets()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _searchResults = MutableStateFlow<List<NotePage>>(emptyList())
    val searchResults: StateFlow<List<NotePage>> = _searchResults.asStateFlow()

    private val _showWidgetPicker = MutableStateFlow(false)
    val showWidgetPicker: StateFlow<Boolean> = _showWidgetPicker.asStateFlow()

    private val _isPickerLoading = MutableStateFlow(false)
    val isPickerLoading: StateFlow<Boolean> = _isPickerLoading.asStateFlow()

    private val _widgetGroups = MutableStateFlow<List<WidgetAppGroup>>(emptyList())
    val widgetGroups: StateFlow<List<WidgetAppGroup>> = _widgetGroups.asStateFlow()

    private val _widgetStatusMessage = MutableStateFlow<String?>(null)
    val widgetStatusMessage: StateFlow<String?> = _widgetStatusMessage.asStateFlow()

    private val _editingWidgetId = MutableStateFlow<Int?>(null)
    val editingWidgetId: StateFlow<Int?> = _editingWidgetId.asStateFlow()

    private val _providerChangeTick = MutableStateFlow(0)
    val providerChangeTick: StateFlow<Int> = _providerChangeTick.asStateFlow()

    private val pendingSaveJobs = mutableMapOf<Int, Job>()

    init {
        viewModelScope.launch {
            widgetHostController.providerChanges.collect {
                _providerChangeTick.value += 1
            }
        }
    }

    fun onBodyChanged(page: NotePage, newBody: String) {
        val derivedTitle = newBody.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.take(40)
            ?: "Page ${page.pageIndex + 1}"

        pendingSaveJobs[page.pageIndex]?.cancel()
        pendingSaveJobs[page.pageIndex] = viewModelScope.launch {
            delay(500L)
            noteRepository.savePage(
                page.copy(
                    title = derivedTitle,
                    body = newBody,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun saveImmediate(page: NotePage, newBody: String) {
        pendingSaveJobs[page.pageIndex]?.cancel()
        val derivedTitle = newBody.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.take(40)
            ?: "Page ${page.pageIndex + 1}"
        viewModelScope.launch {
            noteRepository.savePage(
                page.copy(
                    title = derivedTitle,
                    body = newBody,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun togglePinned(page: NotePage) {
        viewModelScope.launch {
            noteRepository.setPinned(page.pageIndex, !page.pinned)
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            _searchResults.value = noteRepository.searchNotes(query)
        }
    }

    fun openWidgetPicker() {
        val current = widgets.value
        if (current.size >= WidgetGridMath.MAX_WIDGETS) {
            _widgetStatusMessage.value = "Widget limit reached (${WidgetGridMath.MAX_WIDGETS} max). Remove a widget to add another."
            return
        }
        _editingWidgetId.value = null
        _showWidgetPicker.value = true
        _isPickerLoading.value = true
        viewModelScope.launch {
            _widgetGroups.value = widgetHostController.loadInstalledWidgetGroups()
            _isPickerLoading.value = false
        }
    }

    fun closeWidgetPicker() {
        _showWidgetPicker.value = false
    }

    fun setEditingWidgetId(appWidgetId: Int?) {
        _editingWidgetId.value = appWidgetId
    }

    fun dismissWidgetStatusMessage() {
        _widgetStatusMessage.value = null
    }

    fun showWidgetStatusMessage(message: String) {
        _widgetStatusMessage.value = message
    }

    fun cancelPendingWidgetAllocation(appWidgetId: Int) {
        widgetHostController.deleteAppWidgetId(appWidgetId)
    }

    fun commitAddedWidget(
        appWidgetId: Int,
        info: AppWidgetProviderInfo,
        userSerial: Long,
        replacingPlaceholderId: Int? = null
    ) {
        viewModelScope.launch {
            val current = widgetRepository.getAll()
            val constraints = widgetHostController.getSizeConstraints(info)
            if (replacingPlaceholderId != null) {
                val existingPlaceholder = current.firstOrNull { it.appWidgetId == replacingPlaceholderId }
                val remaining = current.filterNot { it.appWidgetId == replacingPlaceholderId }
                val placement = if (existingPlaceholder != null &&
                    WidgetGridMath.canPlace(
                        col = existingPlaceholder.col,
                        row = existingPlaceholder.row,
                        widthCells = existingPlaceholder.widthCells,
                        heightCells = existingPlaceholder.heightCells,
                        existing = remaining
                    )
                ) {
                    existingPlaceholder.copy(
                        appWidgetId = appWidgetId,
                        userSerial = userSerial,
                        needsRebind = false
                    )
                } else {
                    val (col, row) = WidgetGridMath.findFirstAvailableSlot(
                        remaining,
                        constraints.defaultWidthCells,
                        constraints.defaultHeightCells
                    )
                    WidgetPlacement(
                        appWidgetId = appWidgetId,
                        providerPackage = info.provider.packageName,
                        providerClass = info.provider.className,
                        userSerial = userSerial,
                        col = col,
                        row = row,
                        widthCells = constraints.defaultWidthCells,
                        heightCells = constraints.defaultHeightCells,
                        orderIndex = (remaining.maxOfOrNull { it.orderIndex } ?: -1) + 1,
                        needsRebind = false
                    )
                }
                widgetRepository.deleteByAppWidgetId(replacingPlaceholderId)
                widgetRepository.upsert(placement)
            } else {
                if (current.size >= WidgetGridMath.MAX_WIDGETS) {
                    widgetHostController.deleteAppWidgetId(appWidgetId)
                    _widgetStatusMessage.value = "Widget limit reached (${WidgetGridMath.MAX_WIDGETS} max)."
                    return@launch
                }
                val (col, row) = WidgetGridMath.findFirstAvailableSlot(
                    existing = current,
                    widthCells = constraints.defaultWidthCells,
                    heightCells = constraints.defaultHeightCells
                )
                val order = (current.maxOfOrNull { it.orderIndex } ?: -1) + 1
                widgetRepository.upsert(
                    WidgetPlacement(
                        appWidgetId = appWidgetId,
                        providerPackage = info.provider.packageName,
                        providerClass = info.provider.className,
                        userSerial = userSerial,
                        col = col,
                        row = row,
                        widthCells = constraints.defaultWidthCells,
                        heightCells = constraints.defaultHeightCells,
                        orderIndex = order,
                        needsRebind = false
                    )
                )
            }
        }
    }

    fun moveWidget(appWidgetId: Int, targetCol: Int, targetRow: Int) {
        viewModelScope.launch {
            val current = widgetRepository.getAll()
            val moved = WidgetGridMath.tryMove(current, appWidgetId, targetCol, targetRow)
            if (moved != null) {
                widgetRepository.upsert(moved)
            }
        }
    }

    fun resizeWidget(
        appWidgetId: Int,
        targetWidthCells: Int,
        targetHeightCells: Int,
        constraints: WidgetSizeConstraints
    ) {
        viewModelScope.launch {
            val current = widgetRepository.getAll()
            val resized = WidgetGridMath.tryResize(
                existing = current,
                appWidgetId = appWidgetId,
                targetWidthCells = targetWidthCells,
                targetHeightCells = targetHeightCells,
                constraints = constraints
            )
            if (resized != null) {
                widgetRepository.upsert(resized)
            }
        }
    }

    fun removeWidget(placement: WidgetPlacement) {
        if (_editingWidgetId.value == placement.appWidgetId) {
            _editingWidgetId.value = null
        }
        viewModelScope.launch {
            widgetRepository.deleteByAppWidgetId(placement.appWidgetId)
            widgetHostController.deleteAppWidgetId(placement.appWidgetId)
        }
    }
}
