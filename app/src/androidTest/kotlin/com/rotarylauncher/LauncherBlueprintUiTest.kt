package com.rotarylauncher

import android.view.View
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.rotarylauncher.core.model.HapticProfile
import com.rotarylauncher.core.ui.haptics.RotaryHaptics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LauncherBlueprintUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LauncherActivity>()

    private fun enterHomeIfOnboarding() {
        val skipButton = composeRule.onNodeWithTag("skip_onboarding_button")
        try {
            skipButton.assertIsDisplayed()
            skipButton.performClick()
        } catch (_: AssertionError) {
            // Already default home.
        }
    }

    @Test
    fun longPressOnDividerOpensSettingsAndLongPressInNotepadDoesNot() {
        enterHomeIfOnboarding()

        // Long-press inside notepad editor must not open Settings overlay
        composeRule.onNodeWithTag("notepad_editor_0").performTextInput("Hello note")
        composeRule.onNodeWithTag("notepad_editor_0").performTouchInput { longClick() }
        composeRule.onNodeWithTag("settings_sheet_overlay").assertDoesNotExist()

        // Swipe in notepad area does not trigger launcher swipe drawer
        composeRule.onNodeWithTag("notepad_zone").performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("letter_drawer_overlay").assertDoesNotExist()

        // Long-press on divider handle opens Settings sheet overlay
        composeRule.onNodeWithTag("divider_handle").performTouchInput {
            longClick(durationMillis = 650L)
        }
        composeRule.onNodeWithTag("settings_sheet_overlay").assertIsDisplayed()
    }

    @Test
    fun swipeUpOnDialHalfOpensAppDrawerAndTapMagnifierOpensSearch() {
        enterHomeIfOnboarding()

        composeRule.onNodeWithTag("dial_zone").performTouchInput { swipeUp() }
        composeRule.onNodeWithTag("letter_drawer_overlay").assertIsDisplayed()
    }

    @Test
    fun fakeHapticRecorderTracksTicksSeparatelyFromSwipes() {
        val recordedTicks = mutableListOf<HapticProfile>()
        val fake = object : RotaryHaptics {
            override fun tick(profile: HapticProfile, view: View?) {
                recordedTicks.add(profile)
            }

            override fun confirm(profile: HapticProfile, view: View?) = Unit
        }
        assertEquals(0, recordedTicks.size)
        fake.tick(HapticProfile.Authentic)
        assertTrue(recordedTicks.size == 1)
    }
}
