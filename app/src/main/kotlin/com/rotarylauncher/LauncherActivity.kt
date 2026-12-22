package com.rotarylauncher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.model.SettingsRepository
import com.rotarylauncher.core.ui.theme.RotaryLauncherTheme
import com.rotarylauncher.feature.dial.DialRoute
import com.rotarylauncher.feature.gestures.LauncherGestureHost
import com.rotarylauncher.feature.home.HomeScreen
import com.rotarylauncher.feature.notepad.NotepadRoute
import com.rotarylauncher.feature.notepad.widgets.WidgetActivityResultBridge
import com.rotarylauncher.feature.search.AlphabetRingOverlay
import com.rotarylauncher.feature.search.LetterDrawerOverlay
import com.rotarylauncher.feature.search.SearchViewModel
import com.rotarylauncher.feature.settings.DefaultHomeHelper
import com.rotarylauncher.feature.settings.OnboardingScreen
import com.rotarylauncher.feature.settings.SettingsSheetOverlay
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LauncherActivity : ComponentActivity() {

    @Inject
    lateinit var homeCoordinator: HomeCoordinator

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var widgetActivityResultBridge: WidgetActivityResultBridge

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            homeCoordinator.dismissOverlay()
        }
        enableEdgeToEdge()
        setContent {
            var isDefaultHome by remember {
                mutableStateOf(DefaultHomeHelper.isDefaultHome(this))
            }
            var previewSplitScreen by remember { mutableStateOf(false) }

            val roleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                isDefaultHome = DefaultHomeHelper.isDefaultHome(this)
            }

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                isDefaultHome = DefaultHomeHelper.isDefaultHome(this)
            }

            if (isDefaultHome || previewSplitScreen) {
                val settings by settingsRepository.observeSettings()
                    .collectAsStateWithLifecycle(initialValue = LauncherSettings())

                LaunchedEffect(settings.splitRatio) {
                    homeCoordinator.setSplitRatio(settings.splitRatio)
                }

                RotaryLauncherTheme(
                    darkTheme = settings.dialSkin != DialSkinId.MinimalLight,
                    dynamicColor = false,
                    dialSkinId = settings.dialSkin
                ) {
                    RotaryHomeRoot(coordinator = homeCoordinator)
                }
            } else {
                RotaryLauncherTheme(dynamicColor = true) {
                    OnboardingScreen(
                        onRequestDefaultHome = {
                            val intent = DefaultHomeHelper.createRequestDefaultHomeIntent(this)
                            roleLauncher.launch(intent)
                        },
                        onContinuePreview = {
                            previewSplitScreen = true
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        homeCoordinator.onHomePressed()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetActivityResultBridge.onActivityResult(requestCode, resultCode)
    }
}

@Composable
private fun RotaryHomeRoot(
    coordinator: HomeCoordinator,
    searchViewModel: SearchViewModel = viewModel()
) {
    val overlayState by coordinator.overlayState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }

    var notepadBounds by remember { mutableStateOf(Rect.Zero) }
    var dividerBounds by remember { mutableStateOf(Rect.Zero) }
    var dialCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var dialRadiusPx by remember { mutableFloatStateOf(0f) }
    var ringDragOffset by remember { mutableStateOf<Offset?>(null) }

    LauncherGestureHost(
        overlayState = overlayState,
        notepadBoundsInRoot = notepadBounds,
        dividerBoundsInRoot = dividerBounds,
        dialCenterInRoot = dialCenterInRoot,
        dialRadiusPx = dialRadiusPx
    ) { onFingerStopLongPress, onDialHalfSwipe ->
        HomeScreen(
            coordinator = coordinator,
            onZonesPositioned = { notepad, divider ->
                notepadBounds = notepad
                dividerBounds = divider
            },
            notepadContent = {
                NotepadRoute(coordinator = coordinator)
            },
            dialContent = {
                DialRoute(
                    coordinator = coordinator,
                    onDialCenterChanged = { center, radius ->
                        dialCenterInRoot = center
                        dialRadiusPx = radius
                    },
                    onMagnifierTap = {
                        coordinator.showOverlay(OverlayState.Search)
                    },
                    onMagnifierHoldStart = { center ->
                        dialCenterInRoot = center
                        ringDragOffset = Offset.Zero
                        coordinator.showOverlay(OverlayState.AlphabetRing)
                    },
                    onMagnifierHoldMove = { relOffset ->
                        ringDragOffset = relOffset
                    },
                    onMagnifierHoldEnd = { relOffset ->
                        ringDragOffset = null
                        searchViewModel.selectBucketAtOffset(
                            offsetX = relOffset.x,
                            offsetY = relOffset.y,
                            dialRadiusPx = dialRadiusPx,
                            screenWidthPx = screenWidthPx,
                            density = density.density
                        )
                    },
                    onMagnifierHoldCancel = {
                        ringDragOffset = null
                        coordinator.dismissOverlay()
                    },
                    onFingerStopLongPress = onFingerStopLongPress,
                    onDialHalfSwipe = onDialHalfSwipe
                )
            },
            settingsOverlayContent = { revealOrigin ->
                SettingsSheetOverlay(
                    revealOrigin = revealOrigin,
                    onDismiss = { coordinator.dismissOverlay() }
                )
            },
            letterDrawerOverlayContent = { letter ->
                LetterDrawerOverlay(
                    selectedLetter = letter,
                    isSearchMode = false,
                    onDismiss = { coordinator.dismissOverlay() }
                )
            },
            searchOverlayContent = {
                LetterDrawerOverlay(
                    selectedLetter = null,
                    isSearchMode = true,
                    onDismiss = { coordinator.dismissOverlay() }
                )
            },
            fullAppDrawerOverlayContent = {
                LetterDrawerOverlay(
                    selectedLetter = null,
                    isSearchMode = false,
                    onDismiss = { coordinator.dismissOverlay() }
                )
            },
            alphabetRingOverlayContent = {
                AlphabetRingOverlay(
                    dialCenterInRoot = dialCenterInRoot,
                    dialRadiusPx = dialRadiusPx,
                    dragOffsetFromCenter = ringDragOffset,
                    onSelectBucket = { letter ->
                        ringDragOffset = null
                        searchViewModel.selectBucketFromRing(letter)
                    },
                    onDismiss = {
                        ringDragOffset = null
                        coordinator.dismissOverlay()
                    }
                )
            }
        )
    }
}
