package uz.sozlab.vocab.core.domain.usecase

import uz.sozlab.vocab.core.domain.model.DailyActivity
import javax.inject.Inject
import javax.inject.Singleton

data class StreakSummary(
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val todayXp: Int,
    val totalXp: Int,
    val totalReviews: Int,
    val goalCompletedToday: Boolean
)

@Singleton
class StreakCalculator @Inject constructor() {

    fun calculate(
        activities: List<DailyActivity>,
        todayEpochDay: Long,
        dailyGoalXp: Int
    ): StreakSummary {
        if (activities.isEmpty()) {
            return StreakSummary(
                currentStreakDays = 0,
                longestStreakDays = 0,
                todayXp = 0,
                totalXp = 0,
                totalReviews = 0,
                goalCompletedToday = false
            )
        }

        val byDay = activities.associateBy { it.epochDay }
        val activeDays = activities.filter { it.xpEarned > 0 }.map { it.epochDay }.toSortedSet()

        val todayActivity = byDay[todayEpochDay]
        val todayXp = todayActivity?.xpEarned ?: 0
        val goalCompletedToday = todayXp >= dailyGoalXp

        var currentStreak = 0
        var cursor = if (activeDays.contains(todayEpochDay)) {
            todayEpochDay
        } else if (activeDays.contains(todayEpochDay - 1)) {
            todayEpochDay - 1
        } else {
            Long.MIN_VALUE
        }

        if (cursor != Long.MIN_VALUE) {
            while (activeDays.contains(cursor)) {
                currentStreak++
                cursor--
            }
        }

        var longestStreak = 0
        var run = 0
        var prevDay: Long? = null
        for (day in activeDays) {
            run = if (prevDay != null && day == prevDay + 1) run + 1 else 1
            if (run > longestStreak) longestStreak = run
            prevDay = day
        }

        return StreakSummary(
            currentStreakDays = currentStreak,
            longestStreakDays = longestStreak,
            todayXp = todayXp,
            totalXp = activities.sumOf { it.xpEarned },
            totalReviews = activities.sumOf { it.wordsReviewed },
            goalCompletedToday = goalCompletedToday
        )
    }
}
