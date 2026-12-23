package uz.sozlab.vocab.core.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.sozlab.vocab.core.domain.model.DailyActivity

class StreakCalculatorTest {

    private val calculator = StreakCalculator()

    @Test
    fun consecutiveDaysEndingYesterday_preservesActiveStreak() {
        val today = 20_000L
        val activities = listOf(
            DailyActivity(epochDay = today - 3, xpEarned = 30, wordsReviewed = 5),
            DailyActivity(epochDay = today - 2, xpEarned = 50, wordsReviewed = 8),
            DailyActivity(epochDay = today - 1, xpEarned = 40, wordsReviewed = 6)
        )

        val summary = calculator.calculate(activities, todayEpochDay = today, dailyGoalXp = 50)
        assertEquals(3, summary.currentStreakDays)
        assertEquals(3, summary.longestStreakDays)
        assertEquals(0, summary.todayXp)
        assertEquals(120, summary.totalXp)
        assertFalse(summary.goalCompletedToday)
    }

    @Test
    fun missedYesterday_resetsCurrentStreakButKeepsLongest() {
        val today = 20_000L
        val activities = listOf(
            DailyActivity(epochDay = today - 6, xpEarned = 50),
            DailyActivity(epochDay = today - 5, xpEarned = 50),
            DailyActivity(epochDay = today - 4, xpEarned = 50),
            DailyActivity(epochDay = today - 3, xpEarned = 50)
        )

        val summary = calculator.calculate(activities, todayEpochDay = today, dailyGoalXp = 50)
        assertEquals(0, summary.currentStreakDays)
        assertEquals(4, summary.longestStreakDays)
    }

    @Test
    fun goalReachedToday_marksGoalCompletedToday() {
        val today = 20_000L
        val activities = listOf(
            DailyActivity(epochDay = today, xpEarned = 60, wordsReviewed = 10)
        )

        val summary = calculator.calculate(activities, todayEpochDay = today, dailyGoalXp = 50)
        assertEquals(1, summary.currentStreakDays)
        assertTrue(summary.goalCompletedToday)
    }
}
