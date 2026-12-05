package com.vierro.app

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.navigation.VierroNavShell
import com.vierro.app.ui.theme.VierroTheme
import org.junit.Rule
import org.junit.Test

class VierroUiPrototypeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun navigatesAcrossAllFiveTabs() {
        composeRule.setContent {
            VierroTheme {
                VierroNavShell(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }

        composeRule.onNodeWithText("Adeliyo Litter Box").assertIsDisplayed()
        composeRule.onNodeWithText("Controls").performClick()
        composeRule.onNodeWithText("Unlocked Calibration & Tuning").assertIsDisplayed()

        composeRule.onNodeWithText("Cats").performClick()
        composeRule.onNodeWithText("Weight Bands & Logged Visits").assertIsDisplayed()

        composeRule.onNodeWithText("DP Lab").performClick()
        composeRule.onNodeWithText("DP 6 · cat_weight").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Local Tuya v3.3 (TCP 6668)").assertIsDisplayed()
    }

    @Test
    fun emptyAllLitterRequiresConfirmationDialog() {
        val controller = VierroMockController()
        composeRule.setContent {
            VierroTheme {
                VierroNavShell(
                    widthSizeClass = WindowWidthSizeClass.Compact,
                    controller = controller,
                )
            }
        }

        composeRule.onNodeWithText("Controls").performClick()
        composeRule.onNodeWithText("Empty All Litter").performClick()
        composeRule.onNodeWithText("Confirm Empty All Litter?").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
    }

    @Test
    fun ambiguousVisitCanBeReassignedToCat() {
        composeRule.setContent {
            VierroTheme {
                VierroNavShell(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }

        composeRule.onNodeWithText("Cats").performClick()
        composeRule.onNodeWithText("Unassigned — Tap to Assign").performClick()
        composeRule.onNodeWithText("Mochi").performClick()
    }
}
