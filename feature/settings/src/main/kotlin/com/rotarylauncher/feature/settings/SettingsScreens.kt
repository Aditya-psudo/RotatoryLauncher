package com.rotarylauncher.feature.settings

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.AppSortOrder
import com.rotarylauncher.core.model.DialDisplayMode
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialRingStyle
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.GestureAction
import com.rotarylauncher.core.model.GestureSensitivity
import com.rotarylauncher.core.model.GestureTrigger
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.model.IconShapeId
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.SettingsLongPressOption
import com.rotarylauncher.core.model.SettingsZone
import com.rotarylauncher.core.ui.dial.RotaryDialCanvas
import com.rotarylauncher.core.ui.icons.ShapedAppIcon
import com.rotarylauncher.core.ui.theme.RotaryLauncherTheme
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class SettingsSection(val title: String) {
    HomeLayout("Home layout"),
    Dial("Dial"),
    SearchAndAlphabet("Search & alphabet"),
    Gestures("Gestures"),
    Icons("Icons"),
    Apps("Apps"),
    BackupAndAbout("Backup & about")
}

@Composable
fun SettingsSheetOverlay(
    revealOrigin: Pair<Float, Float>?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val progress by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.05f,
        animationSpec = tween(durationMillis = 260),
        label = "settings_radial_reveal"
    )

    val revealShape = remember(progress, revealOrigin) {
        GenericShape { size, _ ->
            val ox = revealOrigin?.first?.coerceIn(0f, size.width) ?: (size.width / 2f)
            val oy = revealOrigin?.second?.coerceIn(0f, size.height) ?: (size.height * 0.45f)
            val maxRadius = hypot(
                maxOf(ox, size.width - ox),
                maxOf(oy, size.height - oy)
            ).coerceAtLeast(1f)
            val r = maxRadius * progress
            addPath(Path().apply { addOval(Rect(ox - r, oy - r, ox + r, oy + r)) })
        }
    }

    RotaryLauncherTheme(dynamicColor = true) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f * progress))
                .clickable { onDismiss() }
                .testTag("settings_sheet_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
                    .clip(revealShape)
                    .clickable(enabled = false) {}
                    .safeDrawingPadding(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                SettingsContent(
                    onClose = onDismiss,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun SettingsFullScreen(
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
    viewModel: SettingsViewModel = viewModel()
) {
    RotaryLauncherTheme(dynamicColor = true) {
        Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                SettingsContent(
                    onClose = onClose,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun SettingsContent(
    onClose: (() -> Unit)?,
    viewModel: SettingsViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedSection by remember { mutableIntStateOf(0) }
    val sections = SettingsSection.entries

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Launcher Settings",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            if (onClose != null) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close Settings")
                }
            }
        }

        uiState.warningMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("settings_warning_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.clearMessages() }) {
                        Text("OK")
                    }
                }
            }
        }

        uiState.statusMessage?.let { msg ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { viewModel.clearMessages() }) {
                        Text("OK")
                    }
                }
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedSection,
            edgePadding = 12.dp
        ) {
            sections.forEachIndexed { index, section ->
                Tab(
                    selected = selectedSection == index,
                    onClick = { selectedSection = index },
                    text = { Text(section.title) }
                )
            }
        }

        when (sections[selectedSection]) {
            SettingsSection.HomeLayout -> HomeLayoutSection(uiState, viewModel)
            SettingsSection.Dial -> DialSection(uiState, viewModel)
            SettingsSection.SearchAndAlphabet -> SearchAndAlphabetSection(uiState, viewModel)
            SettingsSection.Gestures -> GesturesSection(uiState, viewModel)
            SettingsSection.Icons -> IconsSection(uiState, viewModel)
            SettingsSection.Apps -> AppsSection(uiState, viewModel)
            SettingsSection.BackupAndAbout -> BackupAndAboutSection(viewModel)
        }
    }
}

@Composable
private fun HomeLayoutSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val s = uiState.settings
    var showResetWidgetsConfirm by remember { mutableStateOf(false) }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SliderSetting(
                title = "Notepad / Dial Split Ratio",
                valueLabel = "${(s.splitRatio * 100).roundToInt()}% / ${((1f - s.splitRatio) * 100).roundToInt()}%",
                value = s.splitRatio,
                valueRange = 0.30f..0.70f,
                onValueChange = viewModel::updateSplitRatio
            )
        }
        item {
            SliderSetting(
                title = "Dial Size",
                valueLabel = "${(s.dialScale * 100).roundToInt()}%",
                value = s.dialScale,
                valueRange = 0.75f..1.25f,
                onValueChange = viewModel::updateDialScale
            )
        }
        item {
            SliderSetting(
                title = "Notepad Font Size",
                valueLabel = "${s.notepadFontSizeSp.roundToInt()} sp",
                value = s.notepadFontSizeSp,
                valueRange = 12f..24f,
                onValueChange = viewModel::updateNotepadFontSize
            )
        }
        item {
            SliderSetting(
                title = "Notepad Pages",
                valueLabel = "${s.notepadPageCount} pages",
                value = s.notepadPageCount.toFloat(),
                valueRange = 1f..10f,
                onValueChange = { viewModel.updateNotepadPageCount(it.roundToInt()) }
            )
        }
        item {
            SwitchSetting(
                title = "Monospace Notepad Font",
                subtitle = "Use fixed-width font for checklists and notes",
                checked = s.notepadMonospace,
                onCheckedChange = viewModel::updateNotepadMonospace
            )
        }
        item {
            SwitchSetting(
                title = "Widgets page",
                subtitle = "Add a Widgets page after your notepad pages (keeps saved widgets when off)",
                checked = s.widgetsPageEnabled,
                onCheckedChange = viewModel::updateWidgetsPageEnabled
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = viewModel::manageWidgets,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_manage_widgets_button")
                ) {
                    Text("Manage widgets")
                }
                OutlinedButton(
                    onClick = { showResetWidgetsConfirm = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_reset_widgets_button")
                ) {
                    Text("Reset widgets")
                }
            }
        }
    }

    if (showResetWidgetsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetWidgetsConfirm = false },
            title = { Text("Reset widgets?") },
            text = { Text("Remove all home-screen widgets from the Widgets page and release their widget IDs?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetWidgets()
                        showResetWidgetsConfirm = false
                    }
                ) {
                    Text("Remove all")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWidgetsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val s = uiState.settings
    var pickingDigit by remember { mutableIntStateOf(-1) }
    var colorEditingDigit by remember { mutableIntStateOf(-1) }
    var previewRevealSignal by remember { mutableIntStateOf(0) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RotaryDialCanvas(
                            slots = uiState.dialPreviewSlots,
                            settings = s,
                            loadIcon = viewModel::loadIcon,
                            interactive = false,
                            maxDiameter = 200.dp,
                            previewRevealSignal = previewRevealSignal
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { previewRevealSignal++ },
                        enabled = s.revealAppsOnMove,
                        modifier = Modifier.testTag("preview_reveal_button")
                    ) {
                        Text("Preview reveal animation")
                    }
                }
            }
        }
        item {
            SwitchSetting(
                title = "Reveal apps while moving the dial",
                subtitle = "Show app icon & short name inside holes while rotating or sliding",
                checked = s.revealAppsOnMove,
                onCheckedChange = viewModel::updateRevealAppsOnMove
            )
        }
        item {
            SwitchSetting(
                title = "Dial ring",
                subtitle = "Show colour rings on mapped dial slots with distinct edge styles",
                checked = s.dialRingEnabled,
                onCheckedChange = viewModel::updateDialRingEnabled
            )
        }
        if (s.dialRingEnabled) {
            item {
                Text("Ring style", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DialRingStyle.entries.forEach { style ->
                        FilterChip(
                            selected = s.dialRingStyle == style,
                            onClick = { viewModel.updateDialRingStyle(style) },
                            label = {
                                Text(
                                    when (style) {
                                        DialRingStyle.Individual -> "Individual"
                                        DialRingStyle.EntireRing -> "Entire ring"
                                        DialRingStyle.Both -> "Both"
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
        if (uiState.similarColorPairs.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("similar_color_warning")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.width(8.dp))
                        val pairsLabel = uiState.similarColorPairs.joinToString(", ") { (a, b) -> "$a & $b" }
                        Text(
                            text = "Similar ring colours detected on digits: $pairsLabel. Edge styles keep them distinct, or tap a slot colour to override.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }
        if (s.dialRingEnabled) {
            item {
                SwitchSetting(
                    title = "Check all pairs for similar colours",
                    subtitle = "By default only adjacent slots (including 9 & 0) are checked",
                    checked = s.checkAllRingColorPairs,
                    onCheckedChange = viewModel::updateCheckAllRingColorPairs
                )
            }
        }
        item {
            Text("Interaction Mode", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DialInteractionMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.dialInteractionMode == mode,
                        onClick = { viewModel.updateDialInteractionMode(mode) },
                        label = {
                            Text(if (mode == DialInteractionMode.QuickTap) "Quick tap" else "Authentic rotary")
                        }
                    )
                }
            }
        }
        item {
            Text("Slot Display Mode", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DialDisplayMode.entries.forEach { mode ->
                    FilterChip(
                        selected = s.dialDisplayMode == mode,
                        onClick = { viewModel.updateDialDisplayMode(mode) },
                        label = {
                            Text(
                                when (mode) {
                                    DialDisplayMode.NumeralOnly -> "Numeral only"
                                    DialDisplayMode.IconOnly -> "Icon only"
                                    DialDisplayMode.NumeralWithIcon -> "Numeral + icon"
                                }
                            )
                        }
                    )
                }
            }
        }
        item {
            Text("Skin", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DialSkinId.entries.forEach { skinId ->
                    FilterChip(
                        selected = s.dialSkin == skinId,
                        onClick = { viewModel.updateDialSkin(skinId) },
                        label = {
                            Text(
                                when (skinId) {
                                    DialSkinId.IronAndGold -> "Iron & Gold"
                                    DialSkinId.MinimalDark -> "Minimal Dark"
                                    DialSkinId.MinimalLight -> "Minimal Light"
                                }
                            )
                        }
                    )
                }
            }
        }
        item {
            Text("Haptic Profile", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HapticProfile.entries.forEach { profile ->
                    FilterChip(
                        selected = s.hapticProfile == profile,
                        onClick = { viewModel.updateHapticProfile(profile) },
                        label = { Text(profile.name) }
                    )
                }
            }
        }
        item {
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text("0–9 Dial Mappings", style = MaterialTheme.typography.titleSmall)
        }
        items((1..9).toList() + listOf(0)) { digit ->
            val mapping = uiState.dialMappings[digit]
            val slotColor = uiState.dialPreviewSlots[digit]?.ringColorArgb
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { pickingDigit = digit }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = digit.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(32.dp)
                )
                if (mapping != null && slotColor != null) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(slotColor))
                            .clickable { colorEditingDigit = digit }
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    text = mapping?.label ?: "Unassigned (tap to set)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (mapping != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (mapping != null) {
                    TextButton(onClick = { viewModel.clearDialSlot(digit) }) {
                        Text("Clear")
                    }
                }
            }
        }
    }

    if (pickingDigit in 0..9) {
        SimpleAppPickerDialog(
            title = "Assign Digit $pickingDigit",
            apps = uiState.allApps,
            shapeConfig = s.iconShapeConfig,
            loadIcon = viewModel::loadIcon,
            onPick = { app ->
                viewModel.assignDialSlot(pickingDigit, app)
                pickingDigit = -1
            },
            onDismiss = { pickingDigit = -1 }
        )
    }

    if (colorEditingDigit in 0..9) {
        val digit = colorEditingDigit
        val presets = listOf(
            0xFFD4AF37.toInt(), // Gold
            0xFFE06C5A.toInt(), // Terracotta
            0xFF4CAF50.toInt(), // Emerald
            0xFF42A5F5.toInt(), // Azure
            0xFFAB47BC.toInt(), // Plum
            0xFFFF9800.toInt(), // Amber
            0xFF26A69A.toInt()  // Teal
        )
        AlertDialog(
            onDismissRequest = { colorEditingDigit = -1 },
            title = { Text("Digit $digit Ring Colour") },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    presets.forEach { argb ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(Color(argb))
                                .clickable {
                                    viewModel.updateSlotRingColor(digit, argb)
                                    colorEditingDigit = -1
                                }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateSlotRingColor(digit, null)
                    colorEditingDigit = -1
                }) { Text("Auto from icon") }
            },
            dismissButton = {
                TextButton(onClick = { colorEditingDigit = -1 }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SearchAndAlphabetSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val s = uiState.settings
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SliderSetting(
                title = "Magnifier Hold Time",
                valueLabel = "${s.magnifierHoldTimeMs} ms",
                value = s.magnifierHoldTimeMs.toFloat(),
                valueRange = 200f..800f,
                onValueChange = { viewModel.updateMagnifierHoldTime(it.roundToInt()) }
            )
        }
        item {
            SliderSetting(
                title = "Alphabet Ring Size",
                valueLabel = "${(s.alphabetRingScale * 100).roundToInt()}%",
                value = s.alphabetRingScale,
                valueRange = 0.75f..1.25f,
                onValueChange = viewModel::updateAlphabetRingScale
            )
        }
        item {
            SwitchSetting(
                title = "Auto-launch single-app letters",
                subtitle = "Immediately launch when a ring letter has exactly one app",
                checked = s.autoLaunchSingleLetterResult,
                onCheckedChange = viewModel::updateAutoLaunchSingleResult
            )
        }
        item {
            SwitchSetting(
                title = "Web search fallback",
                subtitle = "Offer web search at the bottom of the search sheet",
                checked = s.webSearchFallback,
                onCheckedChange = viewModel::updateWebSearchFallback
            )
        }
        item {
            SwitchSetting(
                title = "Grid view in letter drawer",
                subtitle = "Display letter drawer apps as a grid instead of a list",
                checked = s.letterDrawerGrid,
                onCheckedChange = viewModel::updateLetterDrawerGrid
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GesturesSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val s = uiState.settings
    val context = LocalContext.current
    var editingTrigger by remember { mutableStateOf<GestureTrigger?>(null) }

    val triggers = remember {
        listOf(
            GestureTrigger.SwipeLeft,
            GestureTrigger.SwipeRight,
            GestureTrigger.SwipeUp,
            GestureTrigger.SwipeDown,
            GestureTrigger.DoubleTapBackground,
            GestureTrigger.TwoFingerSwipeLeft,
            GestureTrigger.TwoFingerSwipeRight,
            GestureTrigger.DiagonalSwipeUpLeft,
            GestureTrigger.DiagonalSwipeUpRight,
            GestureTrigger.DiagonalSwipeDownLeft,
            GestureTrigger.DiagonalSwipeDownRight,
            GestureTrigger.LongPressBackground,
            GestureTrigger.LongPress(SettingsZone.DividerHandle),
            GestureTrigger.LongPress(SettingsZone.EmptyBackground),
            GestureTrigger.LongPress(SettingsZone.FingerStopOrnament)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Settings Long-Press Zone", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsLongPressOption.entries.forEach { option ->
                    FilterChip(
                        selected = s.settingsLongPressOption == option,
                        onClick = { viewModel.updateSettingsLongPressOption(option) },
                        label = {
                            Text(
                                when (option) {
                                    SettingsLongPressOption.DividerHandle -> "Divider handle"
                                    SettingsLongPressOption.EmptyBackground -> "Empty background"
                                    SettingsLongPressOption.Both -> "Both"
                                    SettingsLongPressOption.FingerStopOrnament -> "Finger-stop"
                                }
                            )
                        }
                    )
                }
            }
        }
        item {
            SliderSetting(
                title = "Settings Hold Time",
                valueLabel = "${s.settingsHoldTimeMs} ms",
                value = s.settingsHoldTimeMs.toFloat(),
                valueRange = 300f..1000f,
                onValueChange = { viewModel.updateSettingsHoldTime(it.roundToInt()) }
            )
        }
        item {
            Text("Swipe Sensitivity", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GestureSensitivity.entries.forEach { sens ->
                    FilterChip(
                        selected = s.gestureSensitivity == sens,
                        onClick = { viewModel.updateGestureSensitivity(sens) },
                        label = { Text(sens.name) }
                    )
                }
            }
        }
        item {
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))
            Text("Trigger Bindings", style = MaterialTheme.typography.titleSmall)
        }
        items(triggers) { trigger ->
            val currentAction = uiState.gestureBindings[trigger] ?: GestureAction.None
            val isGhostTarget = currentAction is GestureAction.Launch &&
                !viewModel.isTargetInstalled(currentAction.target)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { editingTrigger = trigger }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = triggerLabel(trigger), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = if (isGhostTarget) {
                            "App removed (${(currentAction as GestureAction.Launch).label}) — tap to reassign"
                        } else {
                            actionLabel(currentAction)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isGhostTarget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                }
                if (currentAction != GestureAction.None) {
                    TextButton(
                        onClick = { viewModel.updateGestureBinding(trigger, GestureAction.None) }
                    ) {
                        Text("Clear")
                    }
                }
                TextButton(onClick = { editingTrigger = trigger }) {
                    Text("Edit")
                }
            }
        }
        item {
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Accessibility Service Settings (Optional)")
            }
            Text(
                text = "Needed only for Notification Shade and Lock Screen gestures. Off by default.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }

    editingTrigger?.let { trigger ->
        GestureActionPickerDialog(
            trigger = trigger,
            apps = uiState.allApps,
            shapeConfig = s.iconShapeConfig,
            loadIcon = viewModel::loadIcon,
            getShortcuts = viewModel::getShortcutsForApp,
            onSelectAction = { action ->
                viewModel.updateGestureBinding(trigger, action)
                editingTrigger = null
            },
            onDismiss = { editingTrigger = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconsSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val cfg = uiState.settings.iconShapeConfig
    val sampleApps = remember(uiState.allApps) { uiState.allApps.take(5) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Live Shape Preview", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (sampleApps.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(sampleApps, key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }) { app ->
                            ShapedAppIcon(
                                entry = app,
                                shapeConfig = cfg,
                                loadIcon = viewModel::loadIcon,
                                size = 52.dp
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Install or refresh apps to preview shapes.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        item {
            Text("Icon Shape", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconShapeId.entries.forEach { shape ->
                    FilterChip(
                        selected = cfg.shapeId == shape,
                        onClick = { viewModel.updateIconShape(shape) },
                        label = { Text(shape.name) }
                    )
                }
            }
        }
        if (cfg.shapeId == IconShapeId.Square) {
            item {
                SliderSetting(
                    title = "Square Corner Radius",
                    valueLabel = "${(cfg.squareCornerPercent * 100).roundToInt()}%",
                    value = cfg.squareCornerPercent,
                    valueRange = 0f..0.12f,
                    onValueChange = viewModel::updateSquareCornerPercent
                )
            }
        }
        if (cfg.shapeId == IconShapeId.Squircle) {
            item {
                SliderSetting(
                    title = "Squircle Superellipse Exponent",
                    valueLabel = String.format("%.1f", cfg.squircleExponent),
                    value = cfg.squircleExponent,
                    valueRange = 2f..8f,
                    onValueChange = viewModel::updateSquircleExponent
                )
            }
        }
        item {
            SwitchSetting(
                title = "Auto backdrop for legacy icons",
                subtitle = "Place legacy icons on a dominant-colour card inside the shape",
                checked = cfg.autoBackdrop,
                onCheckedChange = viewModel::updateAutoBackdrop
            )
        }
        item {
            SwitchSetting(
                title = "Themed monochrome icons (Android 13+)",
                subtitle = "Tint adaptive monochrome layers with the launcher palette",
                checked = cfg.themedIcons,
                onCheckedChange = viewModel::updateThemedIcons
            )
        }
        item {
            Text(
                text = "Icon packs: Nova/ADW appfilter.xml support planned for v2.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppsSection(uiState: SettingsUiState, viewModel: SettingsViewModel) {
    val hiddenKeys = remember(uiState.hiddenApps) {
        uiState.hiddenApps.mapTo(HashSet()) { Triple(it.packageName, it.activityName, it.userSerial) }
    }
    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Sort Order", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppSortOrder.entries.forEach { order ->
                    FilterChip(
                        selected = uiState.settings.appSortOrder == order,
                        onClick = { viewModel.updateAppSortOrder(order) },
                        label = {
                            Text(if (order == AppSortOrder.Alphabetical) "A → Z" else "Z → A")
                        }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
        }

        items(
            items = uiState.allApps,
            key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }
        ) { app ->
            val isHidden = Triple(app.packageName, app.activityName, app.userSerial) in hiddenKeys
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShapedAppIcon(
                    entry = app,
                    shapeConfig = uiState.settings.iconShapeConfig,
                    loadIcon = viewModel::loadIcon,
                    size = 38.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (app.label != app.originalLabel) {
                        Text(
                            text = "Original: ${app.originalLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { renameTarget = app }) {
                    Icon(Icons.Default.Edit, contentDescription = "Rename ${app.label}")
                }
                Switch(
                    checked = !isHidden,
                    onCheckedChange = { visible -> viewModel.setAppHidden(app, hidden = !visible) }
                )
            }
        }
    }

    renameTarget?.let { app ->
        var text by remember(app) { mutableStateOf(app.label) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename ${app.originalLabel}") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Custom label") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.renameApp(app, text)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.clearRename(app)
                    renameTarget = null
                }) { Text("Reset") }
            }
        )
    }
}

@Composable
private fun BackupAndAboutSection(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val json = pendingExportJson ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
        pendingExportJson = null
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    input.readBytes().toString(Charsets.UTF_8)
                }
            }.getOrNull()?.let { json ->
                viewModel.importBackup(json)
            }
        }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {}

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Backup & Restore", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    viewModel.exportBackup { json ->
                        pendingExportJson = json
                        exportLauncher.launch("rotary-launcher-backup.json")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Export JSON Backup")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Import JSON Backup")
            }
        }
        item {
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    roleLauncher.launch(DefaultHomeHelper.createRequestDefaultHomeIntent(context))
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Set as Default Home App")
            }
        }
        item {
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))
            Text("Rotary Launcher", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Cast-iron & gold rotary app switcher + persistent notepad.\nAll notes stay strictly on-device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SliderSetting(
    title: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange)
    }
}

@Composable
private fun SwitchSetting(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SimpleAppPickerDialog(
    title: String,
    apps: List<AppEntry>,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    getShortcuts: ((AppEntry) -> List<AppShortcutEntry>)? = null,
    onPick: (AppEntry) -> Unit,
    onPickShortcut: ((AppShortcutEntry, String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var pickShortcutsMode by remember { mutableStateOf(false) }
    var selectedAppForShortcuts by remember { mutableStateOf<AppEntry?>(null) }

    val filtered = remember(apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) apps else apps.filter { it.label.lowercase().contains(q) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                if (getShortcuts != null && onPickShortcut != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !pickShortcutsMode,
                            onClick = {
                                pickShortcutsMode = false
                                selectedAppForShortcuts = null
                            },
                            label = { Text("Pick app") }
                        )
                        FilterChip(
                            selected = pickShortcutsMode,
                            onClick = {
                                pickShortcutsMode = true
                                selectedAppForShortcuts = null
                            },
                            label = { Text("Pick shortcut") }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                if (selectedAppForShortcuts == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search apps") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(filtered, key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (pickShortcutsMode && getShortcuts != null && onPickShortcut != null) {
                                            selectedAppForShortcuts = app
                                        } else {
                                            onPick(app)
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShapedAppIcon(app, shapeConfig, loadIcon, size = 32.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                } else {
                    val app = selectedAppForShortcuts!!
                    val shortcuts = remember(app) { getShortcuts?.invoke(app).orEmpty() }
                    if (shortcuts.isEmpty()) {
                        Text(
                            text = "No shortcuts available for ${app.label}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                            items(shortcuts, key = { it.shortcutId }) { shortcut ->
                                Text(
                                    text = shortcut.label,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPickShortcut?.invoke(shortcut, app.label) }
                                        .padding(vertical = 10.dp)
                                )
                            }
                        }
                    }
                    TextButton(onClick = { selectedAppForShortcuts = null }) {
                        Text("Back to apps")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        dismissButton = {
            if (onClear != null) {
                TextButton(onClick = onClear) { Text("Clear") }
            }
        }
    )
}

@Composable
private fun GestureActionPickerDialog(
    trigger: GestureTrigger,
    apps: List<AppEntry>,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    getShortcuts: (AppEntry) -> List<AppShortcutEntry>,
    onSelectAction: (GestureAction) -> Unit,
    onDismiss: () -> Unit
) {
    var pickingApp by remember { mutableStateOf(false) }

    if (pickingApp) {
        SimpleAppPickerDialog(
            title = "Launch App on ${triggerLabel(trigger)}",
            apps = apps,
            shapeConfig = shapeConfig,
            loadIcon = loadIcon,
            getShortcuts = getShortcuts,
            onPick = { app ->
                onSelectAction(
                    GestureAction.Launch(
                        target = LaunchTarget.App(app.packageName, app.activityName, app.userSerial),
                        label = app.label
                    )
                )
            },
            onPickShortcut = { shortcut, appLabel ->
                onSelectAction(
                    GestureAction.Launch(
                        target = LaunchTarget.Shortcut(shortcut.packageName, shortcut.shortcutId, shortcut.userSerial),
                        label = "$appLabel: ${shortcut.label}"
                    )
                )
            },
            onClear = { onSelectAction(GestureAction.None) },
            onDismiss = { pickingApp = false }
        )
        return
    }

    val actions = listOf(
        GestureAction.OpenLauncherSettings,
        GestureAction.OpenSearch,
        GestureAction.OpenAppDrawer,
        GestureAction.ExpandNotifications,
        GestureAction.LockScreen,
        GestureAction.ToggleFlashlight,
        GestureAction.FocusNotepad,
        GestureAction.None
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(triggerLabel(trigger)) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                item {
                    Text(
                        text = "Launch app or shortcut…",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { pickingApp = true }
                            .padding(vertical = 10.dp)
                    )
                    HorizontalDivider()
                }
                items(actions) { action ->
                    Text(
                        text = actionLabel(action),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAction(action) }
                            .padding(vertical = 10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = {
            TextButton(onClick = { onSelectAction(GestureAction.None) }) { Text("Clear") }
        }
    )
}

private fun triggerLabel(trigger: GestureTrigger): String = when (trigger) {
    GestureTrigger.SwipeLeft -> "Swipe left"
    GestureTrigger.SwipeRight -> "Swipe right"
    GestureTrigger.SwipeDown -> "Swipe down"
    GestureTrigger.SwipeUp -> "Swipe up"
    GestureTrigger.DoubleTapBackground -> "Double-tap background"
    GestureTrigger.TwoFingerSwipeLeft -> "Two-finger swipe left"
    GestureTrigger.TwoFingerSwipeRight -> "Two-finger swipe right"
    GestureTrigger.DiagonalSwipeUpLeft -> "Diagonal swipe up-left"
    GestureTrigger.DiagonalSwipeUpRight -> "Diagonal swipe up-right"
    GestureTrigger.DiagonalSwipeDownLeft -> "Diagonal swipe down-left"
    GestureTrigger.DiagonalSwipeDownRight -> "Diagonal swipe down-right"
    GestureTrigger.LongPressBackground -> "Long-press empty background"
    is GestureTrigger.LongPress -> when (trigger.zone) {
        SettingsZone.DividerHandle -> "Settings: Long-press divider handle"
        SettingsZone.EmptyBackground -> "Settings: Long-press empty background"
        SettingsZone.FingerStopOrnament -> "Settings: Long-press finger-stop"
    }
}

private fun actionLabel(action: GestureAction): String = when (action) {
    is GestureAction.Launch -> "Launch ${action.label.ifBlank { "App" }}"
    GestureAction.OpenLauncherSettings -> "Open Launcher Settings"
    GestureAction.OpenSearch -> "Open Search"
    GestureAction.OpenAppDrawer -> "Open App Drawer"
    GestureAction.ExpandNotifications -> "Expand Notification Shade"
    GestureAction.LockScreen -> "Lock Screen"
    GestureAction.ToggleFlashlight -> "Toggle Flashlight"
    GestureAction.FocusNotepad -> "Focus Notepad"
    GestureAction.None -> "None"
}
