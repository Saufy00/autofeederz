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
        composeRule.onNodeWithText("Daily Controls").assertIsDisplayed()

        composeRule.onNodeWithText("Cats").performClick()
        composeRule.onNodeWithText("Cat Profiles & Weight Ranges").assertIsDisplayed()

        composeRule.onNodeWithText("DP Lab").performClick()
        composeRule.onNodeWithText("DP Lab Workbench").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Home Wi-Fi Connection").assertIsDisplayed()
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
        composeRule.onNodeWithText("Empty all litter?").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
    }

    @Test
    fun ambiguousVisitCanBeReassignedToCat() {
        composeRule.setContent {
            VierroTheme {
                VierroNavShell(widthSizeClass = WindowWidthSizeClass.Compact)
            }
        }

        composeRule.onNodeWithText("Cats").performClick()
        composeRule.onNodeWithText("Which cat visited? Tap to choose").performClick()
        composeRule.onNodeWithText("Mochi").performClick()
    }
}
