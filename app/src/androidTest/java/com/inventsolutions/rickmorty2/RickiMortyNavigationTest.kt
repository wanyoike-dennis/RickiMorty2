package com.inventsolutions.rickimorty

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inventsolutions.rickimorty.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RickiMortyNavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreenShowsPrimaryExploreAction() {
        composeRule.onNodeWithText("EXPLORE THE MULTIVERSE").assertExists()
        composeRule.onNodeWithText("Where to, traveler?").assertExists()
    }

    @Test
    fun exploreActionOpensCharacterExplorerWithLabeledSearch() {
        composeRule.onNodeWithText("EXPLORE THE MULTIVERSE").performClick()

        composeRule.onNodeWithText("Characters").assertExists()
        composeRule.onNodeWithText("Search characters").assertExists()
        composeRule.onNodeWithContentDescription("Settings").assertExists()
    }

    @Test
    fun settingsActionOpensSettingsScreen() {
        composeRule.onNodeWithContentDescription("Settings").performClick()

        composeRule.onNodeWithText("Settings").assertExists()
    }
}
