package com.rotarylauncher

import android.view.View
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.rotarylauncher.core.model.AppEntry
import com.rotarylauncher.core.model.DialGeometry
import com.rotarylauncher.core.model.DialInteractionMode
import com.rotarylauncher.core.model.DialMapping
import com.rotarylauncher.core.model.DialRingStyle
import com.rotarylauncher.core.model.DialSkinId
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.model.LaunchTarget
import com.rotarylauncher.core.model.LauncherSettings
import com.rotarylauncher.core.ui.dial.DialRingDefaults
import com.rotarylauncher.core.ui.dial.DialSlotState
import com.rotarylauncher.core.ui.dial.RotaryDialCanvas
import com.rotarylauncher.core.ui.haptics.LocalHapticEngine
import com.rotarylauncher.core.ui.haptics.RotaryHaptics
import com.rotarylauncher.core.ui.theme.RotaryLauncherTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DialRingAndRevealTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSlots(): Map<Int, DialSlotState> {
        fun app(pkg: String, label: String) =
            AppEntry(pkg, "$pkg.Main", label, 0L, false, false, label.take(1))
        return mapOf(
            1 to DialSlotState(1, DialMapping(1, LaunchTarget.App("com.c1", "com.c1.Main", 0L), "Creative Studio"), app("com.c1", "Creative Studio"), true, 0xFFD4AF37.toInt()),
            2 to DialSlotState(2, DialMapping(2, LaunchTarget.App("com.c2", "com.c2.Main", 0L), "Calendar Pro"), app("com.c2", "Calendar Pro"), true, 0xFFD4AF37.toInt()),
            3 to DialSlotState(3, DialMapping(3, LaunchTarget.App("com.c3", "com.c3.Main", 0L), "Camera"), app("com.c3", "Camera"), true, 0xFF42A5F5.toInt()),
            8 to DialSlotState(8, DialMapping(8, LaunchTarget.App("com.c8", "com.c8.Main", 0L), "Messages"), app("com.c8", "Messages"), true, 0xFF4CAF50.toInt()),
            9 to DialSlotState(9, DialMapping(9, LaunchTarget.App("com.c9", "com.c9.Main", 0L), "Navigator"), app("com.c9", "Navigator"), true, 0xFFFF9800.toInt()),
            0 to DialSlotState(0, DialMapping(0, LaunchTarget.App("com.c0", "com.c0.Main", 0L), "Phone"), app("com.c0", "Phone"), true, 0xFFE06C5A.toInt()),
            4 to DialSlotState(4, DialMapping(4, LaunchTarget.App("com.gone", "com.gone.Main", 0L), "Removed"), null, false, DialRingDefaults.GHOST_RING_COLOR_ARGB)
        )
    }

    @Test
    fun allRingAndRevealCombinationsWorkAndRevealSlotsDoNotOverlap() {
        var tickCount = 0
        var confirmCount = 0
        val fakeHaptics = object : RotaryHaptics {
            override fun tick(profile: HapticProfile, view: View?) { tickCount++ }
            override fun confirm(profile: HapticProfile, view: View?) { confirmCount++ }
        }
        var currentStyle by mutableStateOf(DialRingStyle.Individual)
        var ringEnabled by mutableStateOf(false)
        var revealEnabled by mutableStateOf(false)
        var previewSignal by mutableIntStateOf(0)
        val launched = mutableListOf<Int>()

        composeRule.setContent {
            CompositionLocalProvider(LocalHapticEngine provides fakeHaptics) {
                RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                    RotaryDialCanvas(
                        slots = sampleSlots(),
                        settings = LauncherSettings(
                            dialSkin = DialSkinId.IronAndGold,
                            dialRingEnabled = ringEnabled,
                            dialRingStyle = currentStyle,
                            revealAppsOnMove = revealEnabled
                        ),
                        loadIcon = { _, _, _ -> null },
                        previewRevealSignal = previewSignal,
                        onLaunchSlot = { digit -> launched.add(digit); true }
                    )
                }
            }
        }

        // Screenshot test: default gold look (ring OFF, reveal OFF)
        composeRule.onNodeWithTag("rotary_dial").assertIsDisplayed().captureToImage()

        // Test all 4 (ring on/off, reveal on/off) combinations & all 3 ring styles
        for (rOn in listOf(false, true)) {
            for (revOn in listOf(false, true)) {
                composeRule.runOnIdle {
                    ringEnabled = rOn
                    revealEnabled = revOn
                    currentStyle = DialRingStyle.Both
                }
                composeRule.onNodeWithTag("rotary_dial").assertIsDisplayed()
            }
        }
        for (style in DialRingStyle.entries) {
            composeRule.runOnIdle {
                ringEnabled = true
                currentStyle = style
            }
            composeRule.onNodeWithTag("rotary_dial").assertIsDisplayed().captureToImage()
        }

        assertEquals(0, tickCount)
        assertEquals(0, confirmCount)

        // Trigger reveal ON and verify 1-2-3 and 8-9-0 bounds do not overlap each other
        composeRule.runOnIdle {
            revealEnabled = true
            previewSignal++
        }
        composeRule.onNodeWithTag("dial_reveal_layer").assertIsDisplayed()
        val b1 = composeRule.onNodeWithTag("dial_reveal_slot_1").getBoundsInRoot()
        val b2 = composeRule.onNodeWithTag("dial_reveal_slot_2").getBoundsInRoot()
        val b3 = composeRule.onNodeWithTag("dial_reveal_slot_3").getBoundsInRoot()
        val b8 = composeRule.onNodeWithTag("dial_reveal_slot_8").getBoundsInRoot()
        val b9 = composeRule.onNodeWithTag("dial_reveal_slot_9").getBoundsInRoot()
        val b0 = composeRule.onNodeWithTag("dial_reveal_slot_0").getBoundsInRoot()

        assertFalse("Slot 1 and 2 must not overlap", b1.overlaps(b2))
        assertFalse("Slot 2 and 3 must not overlap", b2.overlaps(b3))
        assertFalse("Slot 8 and 9 must not overlap", b8.overlaps(b9))
        assertFalse("Slot 9 and 0 must not overlap", b9.overlaps(b0))

        // Verify revealed slot centers align within 2 dp of their hole centers
        val hole1 = composeRule.onNodeWithTag("dial_hole_1").getBoundsInRoot()
        val reveal1CenterX = (b1.left.value + b1.right.value) / 2f
        val reveal1CenterY = (b1.top.value + b1.bottom.value) / 2f
        val hole1CenterX = (hole1.left.value + hole1.right.value) / 2f
        val hole1CenterY = (hole1.top.value + hole1.bottom.value) / 2f
        assertTrue(
            "Reveal slot 1 X ($reveal1CenterX) must match hole 1 X ($hole1CenterX)",
            kotlin.math.abs(reveal1CenterX - hole1CenterX) <= 2f
        )
        assertTrue(
            "Reveal slot 1 Y ($reveal1CenterY) must match hole 1 Y ($hole1CenterY)",
            kotlin.math.abs(reveal1CenterY - hole1CenterY) <= 2f
        )
        // Empty slot 5 reveals nothing
        composeRule.onNodeWithTag("dial_reveal_slot_5").assertDoesNotExist()
        assertEquals(0, tickCount)

        // Tap still launches immediately
        composeRule.onNodeWithTag("dial_hole_1").performClick()
        assertTrue(1 in launched)
    }

    @Test
    fun revealOffShowsNothingWhileDraggingInAuthenticRotaryMode() {
        val launched = mutableListOf<Int>()

        composeRule.setContent {
            RotaryLauncherTheme(darkTheme = true, dialSkinId = DialSkinId.IronAndGold) {
                RotaryDialCanvas(
                    slots = sampleSlots(),
                    settings = LauncherSettings(
                        dialSkin = DialSkinId.IronAndGold,
                        dialInteractionMode = DialInteractionMode.AuthenticRotary,
                        dialRingEnabled = false,
                        revealAppsOnMove = false
                    ),
                    loadIcon = { _, _, _ -> null },
                    onLaunchSlot = { digit -> launched.add(digit); true }
                )
            }
        }

        composeRule.onNodeWithTag("rotary_dial").performTouchInput {
            val radius = visibleSize.width / 2f
            val (nx1, ny1) = DialGeometry.holeCenterNormalized(1)
            val start = Offset(radius + nx1 * radius, radius + ny1 * radius)
            val end = Offset(radius + 0.72f * radius, radius)
            down(start)
            moveTo(end)
            composeRule.onNodeWithTag("dial_reveal_layer").assertDoesNotExist()
            up()
        }

        composeRule.onNodeWithTag("dial_reveal_layer").assertDoesNotExist()
        assertTrue("Expected digit 1 to launch after rotating to finger stop", 1 in launched)
    }
}

private fun androidx.compose.ui.unit.DpRect.overlaps(other: androidx.compose.ui.unit.DpRect): Boolean {
    return left < other.right && right > other.left && top < other.bottom && bottom > other.top
}
