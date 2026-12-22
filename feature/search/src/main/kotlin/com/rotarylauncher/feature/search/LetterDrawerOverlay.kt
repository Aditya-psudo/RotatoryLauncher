package com.rotarylauncher.feature.search

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.ui.icons.ShapedAppIcon
import com.rotarylauncher.core.ui.theme.RotaryTheme

@Composable
fun LetterDrawerOverlay(
    selectedLetter: String?,
    isSearchMode: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val skin = RotaryTheme.skin
    val context = LocalContext.current
    var searchQuery by remember(isSearchMode) { mutableStateOf("") }
    var contextMenuApp by remember { mutableStateOf<AppEntry?>(null) }
    val focusRequester = remember { FocusRequester() }

    val nonEmptyOrder = remember(uiState.bucketOrder, uiState.buckets) {
        uiState.bucketOrder.filter { !uiState.buckets[it].isNullOrEmpty() }
    }

    val displayedApps = remember(selectedLetter, isSearchMode, searchQuery, uiState.apps, uiState.buckets) {
        when {
            isSearchMode -> SearchUtils.filterAndRank(searchQuery, uiState.apps)
            selectedLetter != null -> uiState.buckets[selectedLetter].orEmpty()
            else -> uiState.apps
        }
    }

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
        if (isSearchMode) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val scaleAnim by animateFloatAsState(
        targetValue = if (entered) 1f else 0.88f,
        animationSpec = tween(durationMillis = 180),
        label = "drawer_scale"
    )
    val alphaAnim by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "drawer_alpha"
    )

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f * alphaAnim))
            .clickable { onDismiss() }
            .testTag(if (isSearchMode) "search_overlay" else "letter_drawer_overlay")
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .graphicsLayer {
                    scaleX = scaleAnim
                    scaleY = scaleAnim
                    alpha = alphaAnim
                }
                .clickable(enabled = false) {}
                .pointerInput(onDismiss) {
                    detectVerticalDragGestures(
                        onDragStart = { verticalDragAccum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            verticalDragAccum += dragAmount
                            if (verticalDragAccum > 180f) {
                                onDismiss()
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(24.dp),
            color = skin.notepadSurface.copy(alpha = 0.96f),
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                DrawerHeader(
                    selectedLetter = selectedLetter,
                    isSearchMode = isSearchMode,
                    isGrid = uiState.settings.letterDrawerGrid,
                    nonEmptyOrder = nonEmptyOrder,
                    onSwitchLetter = { viewModel.switchLetter(it) },
                    onToggleGrid = { viewModel.toggleDrawerGrid() },
                    onDismiss = onDismiss
                )

                if (isSearchMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search apps…") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                            .testTag("search_input")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (displayedApps.isEmpty() && !isSearchMode) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No apps found",
                            color = skin.notepadHint
                        )
                    }
                } else if (uiState.settings.letterDrawerGrid && !isSearchMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 84.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(
                            items = displayedApps,
                            key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }
                        ) { app ->
                            GridAppItem(
                                entry = app,
                                shapeConfig = uiState.settings.iconShapeConfig,
                                loadIcon = viewModel::loadIcon,
                                onClick = { viewModel.launchApp(app) },
                                onLongClick = { contextMenuApp = app }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = displayedApps,
                            key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }
                        ) { app ->
                            ListAppItem(
                                entry = app,
                                shapeConfig = uiState.settings.iconShapeConfig,
                                loadIcon = viewModel::loadIcon,
                                onClick = { viewModel.launchApp(app) },
                                onLongClick = { contextMenuApp = app }
                            )
                        }

                        if (isSearchMode && uiState.settings.webSearchFallback && searchQuery.isNotBlank()) {
                            item(key = "web_search_fallback") {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.launchWebSearch(context, searchQuery)
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = skin.numeralColor
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Search the web for \"$searchQuery\"",
                                        color = skin.numeralColor,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    contextMenuApp?.let { entry ->
        val shortcuts = remember(entry) { viewModel.getShortcuts(entry) }
        AppContextMenuDialog(
            entry = entry,
            shortcuts = shortcuts,
            onLaunchShortcut = {
                viewModel.launchShortcut(it)
                contextMenuApp = null
            },
            onAppInfo = {
                viewModel.openAppInfo(entry)
                contextMenuApp = null
            },
            onHide = {
                viewModel.hideApp(entry)
                contextMenuApp = null
            },
            onUninstall = {
                viewModel.requestUninstall(entry)
                contextMenuApp = null
            },
            onDismiss = { contextMenuApp = null }
        )
    }
}

@Composable
private fun DrawerHeader(
    selectedLetter: String?,
    isSearchMode: Boolean,
    isGrid: Boolean,
    nonEmptyOrder: List<String>,
    onSwitchLetter: (String) -> Unit,
    onToggleGrid: () -> Unit,
    onDismiss: () -> Unit
) {
    val skin = RotaryTheme.skin
    var dragX by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (selectedLetter != null && nonEmptyOrder.size > 1) {
                    Modifier.pointerInput(selectedLetter, nonEmptyOrder) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragX = 0f },
                            onHorizontalDrag = { _, amount -> dragX += amount },
                            onDragEnd = {
                                val currentIdx = nonEmptyOrder.indexOf(selectedLetter)
                                if (currentIdx >= 0 && kotlin.math.abs(dragX) > 64f) {
                                    val nextIdx = if (dragX < 0f) {
                                        (currentIdx + 1) % nonEmptyOrder.size
                                    } else {
                                        (currentIdx - 1 + nonEmptyOrder.size) % nonEmptyOrder.size
                                    }
                                    onSwitchLetter(nonEmptyOrder[nextIdx])
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when {
                isSearchMode -> "Search"
                selectedLetter != null -> selectedLetter
                else -> "All Apps"
            },
            style = if (selectedLetter != null) {
                MaterialTheme.typography.displaySmall
            } else {
                MaterialTheme.typography.headlineSmall
            },
            fontWeight = FontWeight.Bold,
            color = skin.numeralColor,
            modifier = Modifier
                .weight(1f)
                .testTag("drawer_header_title")
        )

        if (!isSearchMode) {
            IconButton(onClick = onToggleGrid) {
                Icon(
                    imageVector = if (isGrid) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                    contentDescription = if (isGrid) "List view" else "Grid view",
                    tint = skin.notepadText
                )
            }
        }
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = skin.notepadText
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ListAppItem(
    entry: AppEntry,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val skin = RotaryTheme.skin
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShapedAppIcon(
            entry = entry,
            shapeConfig = shapeConfig,
            loadIcon = loadIcon,
            size = 44.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.label,
                color = skin.notepadText,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (entry.isWorkProfile) {
                Text(
                    text = "Work profile",
                    color = skin.numeralColor,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridAppItem(
    entry: AppEntry,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val skin = RotaryTheme.skin
    Column(
        modifier = Modifier
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ShapedAppIcon(
            entry = entry,
            shapeConfig = shapeConfig,
            loadIcon = loadIcon,
            size = 52.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.label,
            color = skin.notepadText,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AppContextMenuDialog(
    entry: AppEntry,
    shortcuts: List<AppShortcutEntry>,
    onLaunchShortcut: (AppShortcutEntry) -> Unit,
    onAppInfo: () -> Unit,
    onHide: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(entry.label) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (shortcuts.isNotEmpty()) {
                    Text(
                        text = "Shortcuts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    shortcuts.take(5).forEach { shortcut ->
                        Text(
                            text = shortcut.label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLaunchShortcut(shortcut) }
                                .padding(vertical = 8.dp)
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                }
                Text(
                    text = "App Info",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAppInfo() }
                        .padding(vertical = 10.dp)
                )
                Text(
                    text = "Hide from launcher",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onHide() }
                        .padding(vertical = 10.dp)
                )
                Text(
                    text = "Uninstall",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onUninstall() }
                        .padding(vertical = 10.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
