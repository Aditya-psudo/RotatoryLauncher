package com.rotarylauncher.feature.dial

import android.graphics.Bitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.AppShortcutEntry
import com.rotarylauncher.core.model.IconShapeConfig
import com.rotarylauncher.core.ui.dial.DialSlotState
import com.rotarylauncher.core.ui.icons.ShapedAppIcon

private enum class PickerMode {
    PickApp,
    PickShortcut
}

@Composable
fun AssignAppDialog(
    digit: Int,
    slotState: DialSlotState?,
    apps: List<AppEntry>,
    shapeConfig: IconShapeConfig,
    loadIcon: suspend (AppEntry, IconShapeConfig, Int) -> Bitmap?,
    getShortcuts: (AppEntry) -> List<AppShortcutEntry>,
    onPickApp: (AppEntry) -> Unit,
    onPickShortcut: (AppShortcutEntry, String) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(PickerMode.PickApp) }
    var selectedShortcutApp by remember { mutableStateOf<AppEntry?>(null) }

    val filteredApps = remember(apps, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) apps
        else apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(text = "Assign Digit $digit")
                val mapping = slotState?.mapping
                if (mapping != null && !slotState.isInstalled) {
                    Text(
                        text = "App removed (${mapping.label}). Tap to reassign.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = mode == PickerMode.PickApp,
                        onClick = {
                            mode = PickerMode.PickApp
                            selectedShortcutApp = null
                        },
                        label = { Text("Pick app") }
                    )
                    FilterChip(
                        selected = mode == PickerMode.PickShortcut,
                        onClick = {
                            mode = PickerMode.PickShortcut
                            selectedShortcutApp = null
                        },
                        label = { Text("Pick shortcut") }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (selectedShortcutApp == null) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search apps") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assign_app_search")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        items(
                            items = filteredApps,
                            key = { "${it.userSerial}:${it.packageName}:${it.activityName}" }
                        ) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (mode == PickerMode.PickApp) {
                                            onPickApp(app)
                                        } else {
                                            selectedShortcutApp = app
                                        }
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShapedAppIcon(
                                    entry = app,
                                    shapeConfig = shapeConfig,
                                    loadIcon = loadIcon,
                                    size = 36.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (app.isWorkProfile) {
                                        Text(
                                            text = "Work",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val app = selectedShortcutApp!!
                    val shortcuts = remember(app) { getShortcuts(app) }
                    Text(
                        text = "${app.label} shortcuts",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (shortcuts.isEmpty()) {
                        Text(
                            text = "No shortcuts available for ${app.label}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                        ) {
                            items(shortcuts, key = { it.shortcutId }) { shortcut ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPickShortcut(shortcut, app.label) }
                                        .padding(vertical = 10.dp)
                                ) {
                                    Text(text = shortcut.label, style = MaterialTheme.typography.bodyMedium)
                                    HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }
                    TextButton(onClick = { selectedShortcutApp = null }) {
                        Text("Back to apps")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        },
        dismissButton = {
            if (slotState?.mapping != null) {
                TextButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("clear_dial_slot_button")
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear")
                }
            }
        }
    )
}
