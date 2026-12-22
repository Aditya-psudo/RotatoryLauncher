package com.rotarylauncher.feature.notepad

import android.app.Activity
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.NotePage
import com.rotarylauncher.core.model.WidgetGridMath
import com.rotarylauncher.core.ui.theme.RotaryTheme
import com.rotarylauncher.feature.notepad.widgets.BindWidgetResult
import com.rotarylauncher.feature.notepad.widgets.WidgetPickerDialog
import com.rotarylauncher.feature.notepad.widgets.WidgetsPageContent
import kotlinx.coroutines.launch

private data class PendingWidgetFlow(
    val appWidgetId: Int,
    val info: AppWidgetProviderInfo,
    val userSerial: Long,
    val replacingPlaceholderId: Int?
)

@Composable
fun NotepadRoute(
    coordinator: HomeCoordinator,
    modifier: Modifier = Modifier,
    viewModel: NotepadViewModel = viewModel()
) {
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val widgets by viewModel.widgets.collectAsStateWithLifecycle()
    val showWidgetPicker by viewModel.showWidgetPicker.collectAsStateWithLifecycle()
    val isPickerLoading by viewModel.isPickerLoading.collectAsStateWithLifecycle()
    val widgetGroups by viewModel.widgetGroups.collectAsStateWithLifecycle()
    val widgetStatusMessage by viewModel.widgetStatusMessage.collectAsStateWithLifecycle()
    val editingWidgetId by viewModel.editingWidgetId.collectAsStateWithLifecycle()
    val providerChangeTick by viewModel.providerChangeTick.collectAsStateWithLifecycle()

    val skin = RotaryTheme.skin
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hostController = viewModel.widgetHostController

    val showWidgetsPage = settings.widgetsPageEnabled
    val notePageCount = pages.size.coerceAtLeast(1)
    val totalPageCount = notePageCount + if (showWidgetsPage) 1 else 0
    val widgetsPageIndex = if (showWidgetsPage) notePageCount else -1

    val pagerState = rememberPagerState(pageCount = { totalPageCount })
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var checklistMode by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val scrollStates = remember(notePageCount) { List(notePageCount) { ScrollState(0) } }
    val widgetsScrollState = remember { ScrollState(0) }
    var pendingBind by remember { mutableStateOf<PendingWidgetFlow?>(null) }

    val latestNotePageCount by rememberUpdatedState(notePageCount)
    val latestShowWidgets by rememberUpdatedState(showWidgetsPage)
    var pendingScrollToWidgets by remember { mutableStateOf(false) }

    // Defer startListening until after first frame to protect cold-start latency
    DisposableEffect(lifecycleOwner, hostController) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    scope.launch {
                        withFrameNanos { }
                        hostController.startListening()
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    hostController.stopListening()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            scope.launch {
                withFrameNanos { }
                hostController.startListening()
            }
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            hostController.stopListening()
        }
    }

    fun finishOrConfigureWidget(flow: PendingWidgetFlow) {
        if (flow.info.configure == null) {
            viewModel.commitAddedWidget(
                appWidgetId = flow.appWidgetId,
                info = flow.info,
                userSerial = flow.userSerial,
                replacingPlaceholderId = flow.replacingPlaceholderId
            )
            return
        }
        val activity = context.findActivity()
        if (activity == null) {
            viewModel.cancelPendingWidgetAllocation(flow.appWidgetId)
            viewModel.showWidgetStatusMessage("Cannot launch widget configuration outside an activity.")
            return
        }
        scope.launch {
            val configured = hostController.launchConfigureActivity(activity, flow.appWidgetId)
            if (configured) {
                viewModel.commitAddedWidget(
                    appWidgetId = flow.appWidgetId,
                    info = flow.info,
                    userSerial = flow.userSerial,
                    replacingPlaceholderId = flow.replacingPlaceholderId
                )
            } else {
                viewModel.cancelPendingWidgetAllocation(flow.appWidgetId)
            }
        }
    }

    val bindConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val flow = pendingBind
        pendingBind = null
        if (flow != null) {
            if (result.resultCode == Activity.RESULT_OK) {
                finishOrConfigureWidget(flow)
            } else {
                viewModel.cancelPendingWidgetAllocation(flow.appWidgetId)
            }
        }
    }

    fun startAddWidgetFlow(
        info: AppWidgetProviderInfo,
        profile: android.os.UserHandle,
        userSerial: Long,
        replacingPlaceholderId: Int? = null
    ) {
        val allocatedId = runCatching { hostController.allocateAppWidgetId() }.getOrElse { -1 }
        if (allocatedId < 0) {
            viewModel.showWidgetStatusMessage("Could not allocate widget ID.")
            return
        }
        val flow = PendingWidgetFlow(
            appWidgetId = allocatedId,
            info = info,
            userSerial = userSerial,
            replacingPlaceholderId = replacingPlaceholderId
        )
        when (val bindResult = hostController.bindAppWidgetIdIfAllowed(allocatedId, profile, info.provider)) {
            BindWidgetResult.Bound -> finishOrConfigureWidget(flow)
            is BindWidgetResult.NeedsConsent -> {
                pendingBind = flow
                runCatching {
                    bindConsentLauncher.launch(bindResult.intent)
                }.onFailure {
                    pendingBind = null
                    viewModel.cancelPendingWidgetAllocation(allocatedId)
                    viewModel.showWidgetStatusMessage("Could not open widget permission prompt.")
                }
            }
        }
    }

    LaunchedEffect(totalPageCount) {
        if (pagerState.currentPage >= totalPageCount) {
            pagerState.scrollToPage((totalPageCount - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != widgetsPageIndex && editingWidgetId != null) {
            viewModel.setEditingWidgetId(null)
        }
    }

    LaunchedEffect(coordinator) {
        coordinator.homeResetEvents.collect {
            if (editingWidgetId != null) {
                viewModel.setEditingWidgetId(null)
            }
            val currentIdx = pagerState.currentPage
            if (currentIdx in scrollStates.indices) {
                scrollStates[currentIdx].animateScrollTo(0)
            } else if (currentIdx == latestNotePageCount) {
                widgetsScrollState.animateScrollTo(0)
            }
        }
    }

    LaunchedEffect(coordinator) {
        coordinator.focusNotepadEvents.collect {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(coordinator) {
        coordinator.openWidgetsPageEvents.collect {
            if (latestShowWidgets) {
                pagerState.animateScrollToPage(latestNotePageCount)
            } else {
                pendingScrollToWidgets = true
            }
        }
    }

    LaunchedEffect(showWidgetsPage, pendingScrollToWidgets, notePageCount) {
        if (pendingScrollToWidgets && showWidgetsPage) {
            pendingScrollToWidgets = false
            pagerState.animateScrollToPage(notePageCount)
        }
    }

    val isOnWidgetsPage = showWidgetsPage && pagerState.currentPage == widgetsPageIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(skin.notepadSurface)
            .padding(vertical = 8.dp)
            .testTag("notepad_root")
    ) {
        val currentPage = if (!isOnWidgetsPage) pages.getOrNull(pagerState.currentPage) else null

        // Compact header with title/pin, checklist insert/toggle, and note search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    isOnWidgetsPage -> "Widgets (${widgets.size}/${WidgetGridMath.MAX_WIDGETS})"
                    currentPage != null -> "Note ${currentPage.pageIndex + 1}"
                    else -> "Notes"
                },
                style = MaterialTheme.typography.labelLarge,
                color = skin.numeralColor,
                modifier = Modifier
                    .weight(1f)
                    .testTag("notepad_header_title")
            )

            if (!isOnWidgetsPage) {
                IconButton(
                    onClick = { checklistMode = !checklistMode },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (checklistMode) skin.numeralColor.copy(alpha = 0.16f)
                            else skin.notepadSurface
                        )
                        .testTag("notepad_checklist_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Default.Checklist,
                        contentDescription = "Toggle checklist view",
                        tint = if (checklistMode) skin.numeralColor else skin.notepadHint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (currentPage != null) {
                    IconButton(
                        onClick = { viewModel.togglePinned(currentPage) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (currentPage.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (currentPage.pinned) "Unpin note" else "Pin note",
                            tint = if (currentPage.pinned) skin.numeralColor else skin.notepadHint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
                        showSearch = !showSearch
                        if (!showSearch) searchQuery = ""
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("notepad_search_button")
                ) {
                    Icon(
                        imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Search notes",
                        tint = if (showSearch) skin.numeralColor else skin.notepadHint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (showSearch && !isOnWidgetsPage) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { q ->
                    searchQuery = q
                    viewModel.search(q)
                },
                placeholder = { Text("Search within notes…") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
                    .testTag("notepad_search_input")
            )
            if (searchQuery.isNotBlank() && searchResults.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    searchResults.forEach { hit ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = skin.plateBase,
                            modifier = Modifier.clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(hit.pageIndex.coerceIn(0, notePageCount - 1))
                                }
                                showSearch = false
                            }
                        ) {
                            Text(
                                text = "Page ${hit.pageIndex + 1}: ${hit.title}",
                                color = skin.numeralColor,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("notepad_pager")
        ) { pageIdx ->
            if (showWidgetsPage && pageIdx == widgetsPageIndex) {
                WidgetsPageContent(
                    widgets = widgets,
                    hostController = hostController,
                    providerChangeTick = providerChangeTick,
                    editingWidgetId = editingWidgetId,
                    onEditingWidgetChange = viewModel::setEditingWidgetId,
                    statusMessage = widgetStatusMessage,
                    onDismissStatusMessage = viewModel::dismissWidgetStatusMessage,
                    onAddWidgetClick = viewModel::openWidgetPicker,
                    onRebindWidgetClick = { placeholder ->
                        val info = hostController.findProviderInfo(
                            placeholder.providerPackage,
                            placeholder.providerClass,
                            placeholder.userSerial
                        )
                        if (info == null) {
                            viewModel.showWidgetStatusMessage("Provider app is not installed.")
                        } else {
                            val profile = hostController.getUserHandleForSerial(placeholder.userSerial)
                            startAddWidgetFlow(
                                info = info,
                                profile = profile,
                                userSerial = placeholder.userSerial,
                                replacingPlaceholderId = placeholder.appWidgetId
                            )
                        }
                    },
                    onRemoveWidget = viewModel::removeWidget,
                    onMoveWidget = viewModel::moveWidget,
                    onResizeWidget = viewModel::resizeWidget,
                    scrollState = widgetsScrollState
                )
            } else {
                val page = pages.getOrNull(pageIdx)
                    ?: NotePage(pageIndex = pageIdx, title = "Page ${pageIdx + 1}", body = "", pinned = false, updatedAt = 0L)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                ) {
                    NotepadPageEditor(
                        page = page,
                        fontSizeSp = settings.notepadFontSizeSp,
                        monospace = settings.notepadMonospace,
                        checklistMode = checklistMode,
                        scrollState = scrollStates[pageIdx],
                        focusRequester = if (pageIdx == pagerState.currentPage) focusRequester else null,
                        onBodyChanged = { newBody ->
                            viewModel.onBodyChanged(page, newBody)
                        },
                        onBodyImmediate = { newBody ->
                            viewModel.saveImmediate(page, newBody)
                        }
                    )
                }
            }
        }

        // Small page indicator dots + distinct Widgets icon at end
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(notePageCount) { idx ->
                val isCurrent = idx == pagerState.currentPage
                val isPinned = pages.getOrNull(idx)?.pinned == true
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (isCurrent) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> skin.numeralColor
                                isPinned -> skin.numeralColor.copy(alpha = 0.5f)
                                else -> skin.notepadHint.copy(alpha = 0.35f)
                            }
                        )
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                        .testTag("notepad_indicator_dot_$idx")
                )
            }
            if (showWidgetsPage) {
                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(widgetsPageIndex) }
                        }
                        .semantics { contentDescription = "Widgets page" }
                        .testTag("notepad_indicator_widgets"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = "Widgets page",
                        tint = if (isOnWidgetsPage) skin.numeralColor else skin.notepadHint.copy(alpha = 0.55f),
                        modifier = Modifier.size(if (isOnWidgetsPage) 14.dp else 12.dp)
                    )
                }
            }
        }
    }

    if (showWidgetPicker) {
        WidgetPickerDialog(
            groups = widgetGroups,
            isLoading = isPickerLoading,
            onSelect = { entry ->
                viewModel.closeWidgetPicker()
                startAddWidgetFlow(
                    info = entry.providerInfo,
                    profile = entry.profile,
                    userSerial = entry.userSerial
                )
            },
            onDismiss = viewModel::closeWidgetPicker
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun NotepadPageEditor(
    page: NotePage,
    fontSizeSp: Float,
    monospace: Boolean,
    checklistMode: Boolean,
    scrollState: ScrollState,
    focusRequester: FocusRequester?,
    onBodyChanged: (String) -> Unit,
    onBodyImmediate: (String) -> Unit
) {
    val skin = RotaryTheme.skin
    var localBody by remember(page.pageIndex) { mutableStateOf(page.body) }
    var lastLocalEditMs by remember(page.pageIndex) { mutableStateOf(0L) }
    var newChecklistItem by remember(page.pageIndex) { mutableStateOf("") }

    LaunchedEffect(page.body, page.updatedAt) {
        // Accept external DB updates (e.g. restore or initial load) without clobbering active typing
        val recentlyEdited = System.currentTimeMillis() - lastLocalEditMs < 800L
        if (page.body != localBody && (!recentlyEdited || lastLocalEditMs == 0L)) {
            localBody = page.body
        }
    }

    val textStyle = TextStyle(
        color = skin.notepadText,
        fontSize = fontSizeSp.sp,
        fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default,
        lineHeight = (fontSizeSp * 1.35f).sp
    )

    if (checklistMode) {
        val items = remember(localBody) { NotepadChecklistHelper.extractInteractiveLines(localBody) }
        val commitNewItem = {
            val trimmed = newChecklistItem.trim()
            if (trimmed.isNotEmpty()) {
                val updated = NotepadChecklistHelper.addChecklistItem(localBody, trimmed)
                lastLocalEditMs = System.currentTimeMillis()
                localBody = updated
                newChecklistItem = ""
                onBodyImmediate(updated)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 4.dp)
                .testTag("notepad_checklist_${page.pageIndex}")
        ) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val updated = NotepadChecklistHelper.toggleLine(localBody, item.lineIndex)
                            lastLocalEditMs = System.currentTimeMillis()
                            localBody = updated
                            onBodyImmediate(updated)
                        }
                        .padding(vertical = 4.dp)
                        .testTag("notepad_checklist_item_${item.lineIndex}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                        contentDescription = if (item.checked) "Checked" else "Unchecked",
                        tint = if (item.checked) skin.numeralColor else skin.notepadHint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.text,
                        style = textStyle.copy(
                            color = if (item.checked) skin.notepadHint else skin.notepadText,
                            textDecoration = if (item.checked) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val updated = NotepadChecklistHelper.removeLine(localBody, item.lineIndex)
                            lastLocalEditMs = System.currentTimeMillis()
                            localBody = updated
                            onBodyImmediate(updated)
                        },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("notepad_checklist_remove_${item.lineIndex}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove checklist item",
                            tint = skin.notepadHint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Inline new-item entry so checklist mode always works on empty or plain notes too
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckBoxOutlineBlank,
                    contentDescription = null,
                    tint = skin.notepadHint.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = newChecklistItem,
                    onValueChange = { newChecklistItem = it },
                    textStyle = textStyle,
                    cursorBrush = SolidColor(skin.numeralColor),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { commitNewItem() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("notepad_checklist_add_input_${page.pageIndex}"),
                    decorationBox = { innerTextField ->
                        if (newChecklistItem.isEmpty()) {
                            Text(
                                text = "Add checklist item…",
                                style = textStyle.copy(color = skin.notepadHint)
                            )
                        }
                        innerTextField()
                    }
                )
                if (newChecklistItem.isNotBlank()) {
                    IconButton(
                        onClick = commitNewItem,
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("notepad_checklist_add_button_${page.pageIndex}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add checklist item",
                            tint = skin.numeralColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(vertical = 4.dp)
        ) {
            BasicTextField(
                value = localBody,
                onValueChange = { updated ->
                    lastLocalEditMs = System.currentTimeMillis()
                    localBody = updated
                    onBodyChanged(updated)
                },
                textStyle = textStyle,
                cursorBrush = SolidColor(skin.numeralColor),
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (focusRequester != null) Modifier.focusRequester(focusRequester)
                        else Modifier
                    )
                    .testTag("notepad_editor_${page.pageIndex}"),
                decorationBox = { innerTextField ->
                    if (localBody.isEmpty()) {
                        Text(
                            text = "Page ${page.pageIndex + 1} — tap to jot down a note…",
                            style = textStyle.copy(color = skin.notepadHint)
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}
