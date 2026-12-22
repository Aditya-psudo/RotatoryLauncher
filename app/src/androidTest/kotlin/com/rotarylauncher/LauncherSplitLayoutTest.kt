package com.rotarylauncher

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class LauncherSplitLayoutTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LauncherActivity>()

    @Test
    fun onboardingOrPreviewShowsSplitLayout() {
        val skipButton = composeRule.onNodeWithTag("skip_onboarding_button")
        try {
            skipButton.assertIsDisplayed()
            skipButton.performClick()
        } catch (_: AssertionError) {
            // Already default home; split layout should be directly visible.
        }

        composeRule.onNodeWithTag("notepad_zone").assertIsDisplayed()
        composeRule.onNodeWithTag("divider_handle").assertIsDisplayed()
        composeRule.onNodeWithTag("dial_zone").assertIsDisplayed()
    }
}
