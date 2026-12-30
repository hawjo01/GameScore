package net.hawkins.gamescore.ui.leaderboard

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class LeaderboardScreenTest {

    @Test
    fun leaderboardTextColor_rankOneWithoutWinner_isLeaderGreen() {
        val color = leaderboardTextColor(
            rank = "1",
            hasWinner = false,
            isNegative = false,
            rankColor = Color.Yellow
        )

        assertEquals(LeaderGreen, color)
    }

    @Test
    fun leaderboardTextColor_nonFirstRankWithoutWinner_isUnspecified() {
        val color = leaderboardTextColor(
            rank = "4",
            hasWinner = false,
            isNegative = false,
            rankColor = Color.Unspecified
        )

        assertEquals(Color.Unspecified, color)
    }

    @Test
    fun leaderboardTextColor_negativeScore_isRed() {
        val color = leaderboardTextColor(
            rank = "1",
            hasWinner = false,
            isNegative = true,
            rankColor = Color.Yellow,
            hasSparkleBrush = true
        )

        assertEquals(Color.Red, color)
    }

    @Test
    fun leaderboardTextColor_withWinnerAndNoSparkle_isRankColor() {
        val color = leaderboardTextColor(
            rank = "1",
            hasWinner = true,
            isNegative = false,
            rankColor = Color.Yellow
        )

        assertEquals(Color.Yellow, color)
    }

    @Test
    fun leaderboardTextColor_withWinnerAndSparkle_isUnspecified() {
        val color = leaderboardTextColor(
            rank = "1",
            hasWinner = true,
            isNegative = false,
            rankColor = Color.Yellow,
            hasSparkleBrush = true
        )

        assertEquals(Color.Unspecified, color)
    }
}
