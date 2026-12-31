package net.hawkins.gamescore.ui.gameplaysetup

import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import net.hawkins.gamescore.data.model.Game
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GamePlaySetupScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun gamePlaySetupScreen_displaysPlayerChips() {
        val uiState = GamePlaySetupUiState(
            selectedGame = Game(name = "Test Game"),
            playerNames = listOf("Sheldon", "Leonard")
        )

        composeTestRule.setContent {
            GamePlaySetupScreenContent(
                uiState = uiState,
                onEvent = {},
                onStartGame = { _, _ -> },
                modifier = Modifier
            )
        }

        // Verify player chips are displayed
        composeTestRule.onNodeWithText("Sheldon").assertIsDisplayed()
        composeTestRule.onNodeWithText("Leonard").assertIsDisplayed()
    }

    @Test
    fun gamePlaySetupScreen_clickPlayerChip_showsRemoveDialog() {
        val uiState = GamePlaySetupUiState(
            selectedGame = Game(name = "Test Game"),
            playerNames = listOf("Sheldon")
        )

        composeTestRule.setContent {
            GamePlaySetupScreenContent(
                uiState = uiState,
                onEvent = {},
                onStartGame = { _, _ -> },
                modifier = Modifier
            )
        }

        // Click on the player chip
        composeTestRule.onNodeWithText("Sheldon").performClick()

        // Verify the confirmation dialog pops up
        composeTestRule.onNodeWithText("Remove Player?").assertIsDisplayed()
    }

    @Test
    fun gamePlaySetupScreen_startGameButton_isVisiblyDisplayedAndDisabled_whenPrerequisitesMissing() {
        val uiState = GamePlaySetupUiState(
            selectedGame = Game(name = ""), // No game selected
            playerNames = emptyList() // No players selected
        )

        composeTestRule.setContent {
            GamePlaySetupScreenContent(
                uiState = uiState,
                onEvent = {},
                onStartGame = { _, _ -> },
                modifier = Modifier
            )
        }

        // Verify "Start Game" button is visibly displayed but disabled
        composeTestRule.onNodeWithText("Start Game")
            .assertIsDisplayed()
            .assertIsNotEnabled()
    }

    @Test
    fun gamePlaySetupScreen_startGameButton_isEnabledAndTriggersAction_whenPrerequisitesMet() {
        var startGameTriggered = false
        val selectedGame = Game(name = "Test Game")
        val playerNames = listOf("Sheldon", "Leonard")
        val uiState = GamePlaySetupUiState(
            selectedGame = selectedGame,
            playerNames = playerNames
        )

        composeTestRule.setContent {
            GamePlaySetupScreenContent(
                uiState = uiState,
                onEvent = {},
                onStartGame = { game, players ->
                    startGameTriggered = true
                    org.junit.Assert.assertEquals("Test Game", game.name)
                    org.junit.Assert.assertEquals(2, players.size)
                },
                modifier = Modifier
            )
        }

        // Verify "Start Game" button is displayed and enabled
        composeTestRule.onNodeWithText("Start Game")
            .assertIsDisplayed()
            .assertIsEnabled()
            .performClick()

        org.junit.Assert.assertTrue(startGameTriggered)
    }
}
