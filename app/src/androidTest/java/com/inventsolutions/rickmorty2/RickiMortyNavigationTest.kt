package com.inventsolutions.rickimorty

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RickiMortyNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsPrimaryExploreAction() {
        composeRule.onNodeWithText("EXPLORE THE MULTIVERSE").assertIsDisplayed()
        composeRule.onNodeWithText("Where to, traveler?").assertIsDisplayed()
    }

    @Test
    fun exploreActionOpensCharacterExplorerWithLabeledSearch() {
        composeRule.onNodeWithText("EXPLORE THE MULTIVERSE").performClick()

        composeRule.onNodeWithText("Characters").assertIsDisplayed()
        composeRule.onNodeWithText("Search characters").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun settingsActionOpensSettingsScreen() {
        composeRule.onNodeWithContentDescription("Settings").performClick()

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }
}
