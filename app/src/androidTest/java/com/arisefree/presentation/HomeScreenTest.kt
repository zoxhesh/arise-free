package com.arisefree.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_DisplaysAppName() {
        composeTestRule.setContent {
            AriseFreeTheme {
                HomeScreen(
                    onProgramClick = {},
                    onWorkoutClick = {},
                    onContinueWorkout = {},
                    onViewAllPrograms = {},
                    onViewProgress = {},
                    onProfileClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Arise Free")
            .assertExists()
    }
}