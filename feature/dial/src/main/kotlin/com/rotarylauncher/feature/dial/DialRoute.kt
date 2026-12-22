package com.rotarylauncher.feature.dial

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.ui.dial.RotaryDialCanvas
import com.rotarylauncher.core.ui.theme.RotaryTheme

@Composable
fun DialRoute(
    coordinator: HomeCoordinator,
    modifier: Modifier = Modifier,
    onMagnifierHoldStart: (dialCenterInRoot: Offset) -> Unit = {},
    onMagnifierHoldMove: (offsetFromDialCenter: Offset) -> Unit = {},
    onMagnifierHoldEnd: (offsetFromDialCenter: Offset) -> Unit = {},
    onMagnifierHoldCancel: () -> Unit = {},
    onMagnifierTap: () -> Unit = { coordinator.showOverlay(OverlayState.Search) },
    onFingerStopLongPress: (rootOffset: Offset) -> Unit = {},
    onDialHalfSwipe: (dxPx: Float, dyPx: Float, durationMs: Long) -> Boolean = { _, _, _ -> false },
    onDialCenterChanged: (dialCenterInRoot: Offset, dialRadiusPx: Float) -> Unit = { _, _ -> },
    viewModel: DialViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = uiState.settings
    var assignDialogDigit by remember { mutableIntStateOf(-1) }
    var ghostNoticeDigit by remember { mutableIntStateOf(-1) }
    var externalResetSignal by remember { mutableIntStateOf(0) }

    LaunchedEffect(coordinator) {
        coordinator.homeResetEvents.collect {
            externalResetSignal++
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        RotaryDialCanvas(
            slots = uiState.slots,
            settings = settings,
            loadIcon = viewModel::loadIcon,
            onLaunchSlot = { digit -> viewModel.launchSlot(digit) },
            onRequestAssignSlot = { digit, isGhost ->
                if (isGhost) ghostNoticeDigit = digit
                assignDialogDigit = digit
            },
            onMagnifierHoldStart = onMagnifierHoldStart,
            onMagnifierHoldMove = onMagnifierHoldMove,
            onMagnifierHoldEnd = onMagnifierHoldEnd,
            onMagnifierHoldCancel = onMagnifierHoldCancel,
            onMagnifierTap = onMagnifierTap,
            onLongPressAlphabetRingFallback = {
                coordinator.showOverlay(OverlayState.AlphabetRing)
            },
            onFingerStopLongPress = onFingerStopLongPress,
            onDialHalfSwipe = onDialHalfSwipe,
            onDialCenterChanged = onDialCenterChanged,
            homeResetSignal = externalResetSignal
        )

        if (ghostNoticeDigit in 0..9) {
            Text(
                text = "App removed. Tap to reassign.",
                color = RotaryTheme.skin.numeralGlowColor,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            )
        }
    }

    if (assignDialogDigit in 0..9) {
        val digit = assignDialogDigit
        AssignAppDialog(
            digit = digit,
            slotState = uiState.slots[digit],
            apps = uiState.allApps,
            shapeConfig = settings.iconShapeConfig,
            loadIcon = viewModel::loadIcon,
            getShortcuts = viewModel::getShortcutsForApp,
            onPickApp = { app ->
                viewModel.assignApp(digit, app)
                ghostNoticeDigit = -1
                assignDialogDigit = -1
            },
            onPickShortcut = { shortcut, appLabel ->
                viewModel.assignShortcut(digit, shortcut, appLabel)
                ghostNoticeDigit = -1
                assignDialogDigit = -1
            },
            onClear = {
                viewModel.clearSlot(digit)
                ghostNoticeDigit = -1
                assignDialogDigit = -1
            },
            onDismiss = {
                assignDialogDigit = -1
            }
        )
    }
}
