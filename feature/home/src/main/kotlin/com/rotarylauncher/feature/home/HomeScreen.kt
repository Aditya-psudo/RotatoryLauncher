package com.rotarylauncher.feature.home

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rotarylauncher.core.model.HomeCoordinator
import com.rotarylauncher.core.model.OverlayState
import com.rotarylauncher.core.ui.theme.RotaryTheme

/**
 * Root home screen composable with adjustable split (45% notepad / 55% dial by default;
 * side-by-side in landscape) and a single [HomeOverlayHost] owning overlays in strict priority order.
 */
@Composable
fun HomeScreen(
    coordinator: HomeCoordinator,
    modifier: Modifier = Modifier,
    onZonesPositioned: (notepadBounds: Rect, dividerBounds: Rect) -> Unit = { _, _ -> },
    notepadContent: @Composable () -> Unit = { BlankZonePlaceholder() },
    dialContent: @Composable () -> Unit = { BlankZonePlaceholder() },
    settingsOverlayContent: @Composable (revealOrigin: Pair<Float, Float>?) -> Unit = {},
    letterDrawerOverlayContent: @Composable (String) -> Unit = {},
    searchOverlayContent: @Composable () -> Unit = {},
    fullAppDrawerOverlayContent: @Composable () -> Unit = {},
    alphabetRingOverlayContent: @Composable () -> Unit = {}
) {
    val overlayState by coordinator.overlayState.collectAsStateWithLifecycle()
    val splitRatio by coordinator.splitRatio.collectAsStateWithLifecycle()
    val revealOrigin by coordinator.settingsRevealOrigin.collectAsStateWithLifecycle()
    val skin = RotaryTheme.skin
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    var notepadBounds by remember { mutableStateOf(Rect.Zero) }
    var dividerBounds by remember { mutableStateOf(Rect.Zero) }

    // Predictive back closes the topmost overlay first; on root home, consume back.
    BackHandler {
        coordinator.dismissTopOverlay()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(skin.homeBackground)
            .safeDrawingPadding()
    ) {
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(splitRatio)
                        .background(skin.notepadSurface)
                        .onGloballyPositioned { coords ->
                            notepadBounds = coords.boundsInRoot()
                            onZonesPositioned(notepadBounds, dividerBounds)
                        }
                        .testTag("notepad_zone")
                ) {
                    notepadContent()
                }

                VerticalDividerHandle(
                    modifier = Modifier
                        .fillMaxHeight()
                        .onGloballyPositioned { coords ->
                            dividerBounds = coords.boundsInRoot()
                            onZonesPositioned(notepadBounds, dividerBounds)
                        }
                        .testTag("divider_handle")
                )

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f - splitRatio)
                        .background(skin.homeBackground)
                        .testTag("dial_zone")
                ) {
                    dialContent()
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(splitRatio)
                        .background(skin.notepadSurface)
                        .onGloballyPositioned { coords ->
                            notepadBounds = coords.boundsInRoot()
                            onZonesPositioned(notepadBounds, dividerBounds)
                        }
                        .testTag("notepad_zone")
                ) {
                    notepadContent()
                }

                DividerHandle(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coords ->
                            dividerBounds = coords.boundsInRoot()
                            onZonesPositioned(notepadBounds, dividerBounds)
                        }
                        .testTag("divider_handle")
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f - splitRatio)
                        .background(skin.homeBackground)
                        .testTag("dial_zone")
                ) {
                    dialContent()
                }
            }
        }

        HomeOverlayHost(
            overlayState = overlayState,
            revealOrigin = revealOrigin,
            settingsOverlayContent = settingsOverlayContent,
            letterDrawerOverlayContent = letterDrawerOverlayContent,
            searchOverlayContent = searchOverlayContent,
            fullAppDrawerOverlayContent = fullAppDrawerOverlayContent,
            alphabetRingOverlayContent = alphabetRingOverlayContent
        )
    }
}

@Composable
private fun DividerHandle(modifier: Modifier = Modifier) {
    val skin = RotaryTheme.skin
    Box(
        modifier = modifier
            .height(48.dp)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = skin.dividerColor
        )
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(4.dp)
                .background(
                    color = skin.filigreeAccent,
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}

@Composable
private fun VerticalDividerHandle(modifier: Modifier = Modifier) {
    val skin = RotaryTheme.skin
    Box(
        modifier = modifier
            .width(48.dp)
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        VerticalDivider(
            thickness = 1.dp,
            color = skin.dividerColor
        )
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(44.dp)
                .background(
                    color = skin.filigreeAccent,
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}

@Composable
private fun BlankZonePlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0f))
    )
}

/**
 * Renders at most one active overlay in priority order:
 * Settings sheet -> Letter drawer / Search / Full drawer -> Alphabet ring -> none.
 */
@Composable
fun HomeOverlayHost(
    overlayState: OverlayState,
    revealOrigin: Pair<Float, Float>?,
    settingsOverlayContent: @Composable (Pair<Float, Float>?) -> Unit,
    letterDrawerOverlayContent: @Composable (String) -> Unit,
    searchOverlayContent: @Composable () -> Unit,
    fullAppDrawerOverlayContent: @Composable () -> Unit,
    alphabetRingOverlayContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (overlayState) {
            OverlayState.SettingsSheet -> settingsOverlayContent(revealOrigin)
            is OverlayState.LetterDrawer -> letterDrawerOverlayContent(overlayState.letter)
            OverlayState.Search -> searchOverlayContent()
            OverlayState.FullAppDrawer -> fullAppDrawerOverlayContent()
            OverlayState.AlphabetRing -> alphabetRingOverlayContent()
            OverlayState.None -> Unit
        }
    }
}
