package uz.sozlab.vocab.core.domain.srs

import uz.sozlab.vocab.core.domain.model.SrsState
import uz.sozlab.vocab.core.domain.model.StudyRating
import uz.sozlab.vocab.core.domain.model.WordProgress
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToLong

data class ReviewScheduleResult(
    val updatedProgress: WordProgress,
    val intervalMs: Long
)

/**
 * Pure Kotlin FSRS-inspired spaced repetition scheduler.
 * Deterministic and unit-testable with zero Android dependencies.
 */
@Singleton
class FsrsScheduler @Inject constructor() {

    companion object {
        const val MINUTE_MS = 60_000L
        const val DAY_MS = 86_400_000L
        private const val REQUEST_RETENTION = 0.90
        private const val DECAY = -0.5
        private const val FACTOR = 19.0 / 81.0 // matches 0.9 retention at elapsed == stability
    }

    fun schedule(
        current: WordProgress?,
        wordId: Long,
        rating: StudyRating,
        nowEpochMs: Long
    ): ReviewScheduleResult {
        val prev = current ?: WordProgress(wordId = wordId)
        val elapsedDays = if (prev.lastReviewedAtEpochMs > 0L && nowEpochMs > prev.lastReviewedAtEpochMs) {
            (nowEpochMs - prev.lastReviewedAtEpochMs).toDouble() / DAY_MS
        } else {
            0.0
        }

        val (nextState, nextStability, nextDifficulty, nextLapses, intervalMs) = when (prev.srsState) {
            SrsState.NEW -> scheduleFromNew(rating)
            SrsState.LEARNING, SrsState.RELEARNING -> scheduleFromLearning(prev, rating)
            SrsState.REVIEW -> scheduleFromReview(prev, rating, elapsedDays)
        }

        val nextReps = prev.reps + 1
        val nextMastery = computeMasteryLevel(nextState, nextStability, nextReps)
        val updated = prev.copy(
            wordId = wordId,
            srsState = nextState,
            stability = nextStability,
            difficulty = nextDifficulty.coerceIn(1.0, 10.0),
            reps = nextReps,
            lapses = nextLapses,
            dueAtEpochMs = nowEpochMs + intervalMs,
            lastReviewedAtEpochMs = nowEpochMs,
            masteryLevel = nextMastery
        )
        return ReviewScheduleResult(updated, intervalMs)
    }

    fun previewIntervals(
        current: WordProgress?,
        wordId: Long,
        nowEpochMs: Long
    ): Map<StudyRating, Long> = StudyRating.entries.associateWith { rating ->
        schedule(current, wordId, rating, nowEpochMs).intervalMs
    }

    private data class ScheduleStep(
        val state: SrsState,
        val stability: Double,
        val difficulty: Double,
        val lapses: Int,
        val intervalMs: Long
    )

    private fun scheduleFromNew(rating: StudyRating): ScheduleStep {
        val initialStability = when (rating) {
            StudyRating.AGAIN -> 0.4
            StudyRating.HARD -> 1.0
            StudyRating.GOOD -> 2.4
            StudyRating.EASY -> 5.0
        }
        val initialDifficulty = when (rating) {
            StudyRating.AGAIN -> 7.2
            StudyRating.HARD -> 6.1
            StudyRating.GOOD -> 5.0
            StudyRating.EASY -> 3.6
        }
        return when (rating) {
            StudyRating.AGAIN -> ScheduleStep(SrsState.LEARNING, initialStability, initialDifficulty, 0, 1 * MINUTE_MS)
            StudyRating.HARD -> ScheduleStep(SrsState.LEARNING, initialStability, initialDifficulty, 0, 10 * MINUTE_MS)
            StudyRating.GOOD -> ScheduleStep(SrsState.REVIEW, initialStability, initialDifficulty, 0, 1 * DAY_MS)
            StudyRating.EASY -> ScheduleStep(SrsState.REVIEW, initialStability, initialDifficulty, 0, 4 * DAY_MS)
        }
    }

    private fun scheduleFromLearning(prev: WordProgress, rating: StudyRating): ScheduleStep {
        val baseStability = max(prev.stability, 0.6)
        val nextDifficulty = adjustDifficulty(prev.difficulty, rating)
        return when (rating) {
            StudyRating.AGAIN -> ScheduleStep(
                SrsState.LEARNING,
                max(0.4, baseStability * 0.6),
                nextDifficulty,
                prev.lapses,
                1 * MINUTE_MS
            )
            StudyRating.HARD -> ScheduleStep(
                SrsState.LEARNING,
                max(1.0, baseStability * 1.15),
                nextDifficulty,
                prev.lapses,
                12 * MINUTE_MS
            )
            StudyRating.GOOD -> {
                val days = max(1, (baseStability * 1.2).roundToLong().toInt())
                ScheduleStep(
                    SrsState.REVIEW,
                    max(1.5, days.toDouble()),
                    nextDifficulty,
                    prev.lapses,
                    days * DAY_MS
                )
            }
            StudyRating.EASY -> {
                val days = max(4, (baseStability * 2.2).roundToLong().toInt())
                ScheduleStep(
                    SrsState.REVIEW,
                    max(4.0, days.toDouble()),
                    nextDifficulty,
                    prev.lapses,
                    days * DAY_MS
                )
            }
        }
    }

    private fun scheduleFromReview(
        prev: WordProgress,
        rating: StudyRating,
        elapsedDays: Double
    ): ScheduleStep {
        val stability = max(1.0, prev.stability)
        val retrievability = (1.0 + FACTOR * (max(0.0, elapsedDays) / stability)).pow(DECAY)
        val nextDifficulty = adjustDifficulty(prev.difficulty, rating)

        if (rating == StudyRating.AGAIN) {
            val lapseStability = max(0.5, stability * 0.35 * exp(-0.1 * (nextDifficulty - 5.0)))
            return ScheduleStep(
                state = SrsState.RELEARNING,
                stability = lapseStability,
                difficulty = nextDifficulty,
                lapses = prev.lapses + 1,
                intervalMs = 10 * MINUTE_MS
            )
        }

        val bonus = when (rating) {
            StudyRating.HARD -> 0.8
            StudyRating.GOOD -> 1.0
            StudyRating.EASY -> 1.35
            StudyRating.AGAIN -> 0.35
        }
        val difficultyFactor = (11.0 - nextDifficulty) * 0.14
        val recallBoost = 1.0 + exp(0.4) * difficultyFactor *
            stability.pow(-0.15) *
            (exp((1.0 - retrievability) * 1.5) - 1.0 + 0.45) * bonus

        val nextStability = min(3650.0, max(stability + 0.5, stability * recallBoost))
        val rawDays = nextStability * ((REQUEST_RETENTION.pow(1.0 / DECAY) - 1.0) / FACTOR)
        val clampedDays = when (rating) {
            StudyRating.HARD -> max(1L, rawDays.roundToLong())
            StudyRating.GOOD -> max(2L, rawDays.roundToLong())
            StudyRating.EASY -> max(4L, (rawDays * 1.25).roundToLong())
            StudyRating.AGAIN -> 1L
        }.coerceAtMost(365L)

        return ScheduleStep(
            state = SrsState.REVIEW,
            stability = nextStability,
            difficulty = nextDifficulty,
            lapses = prev.lapses,
            intervalMs = clampedDays * DAY_MS
        )
    }

    private fun adjustDifficulty(current: Double, rating: StudyRating): Double {
        val delta = when (rating) {
            StudyRating.AGAIN -> 0.85
            StudyRating.HARD -> 0.35
            StudyRating.GOOD -> -0.10
            StudyRating.EASY -> -0.55
        }
        // Mean-revert slightly toward 5.0 so cards do not lock permanently at extremes
        val reverted = current + 0.08 * (5.0 - current) + delta
        return reverted.coerceIn(1.0, 10.0)
    }

    private fun computeMasteryLevel(
        state: SrsState,
        stability: Double,
        reps: Int
    ): Int = when {
        reps == 0 -> 0
        state == SrsState.LEARNING || state == SrsState.RELEARNING -> 1
        stability < 7.0 -> 2
        stability < 21.0 -> 3
        else -> 4
    }

    fun formatIntervalShort(intervalMs: Long, isUzbek: Boolean = false): String {
        val minutes = (intervalMs / MINUTE_MS).coerceAtLeast(1)
        return when {
            minutes < 60 -> if (isUzbek) "${minutes}d" else "${minutes}m"
            intervalMs < DAY_MS -> {
                val hours = (minutes / 60).coerceAtLeast(1)
                if (isUzbek) "${hours}s" else "${hours}h"
            }
            intervalMs < 30 * DAY_MS -> {
                val days = (intervalMs / DAY_MS).coerceAtLeast(1)
                if (isUzbek) "${days}k" else "${days}d"
            }
            else -> {
                val months = (intervalMs / (30 * DAY_MS)).coerceAtLeast(1)
                if (isUzbek) "${months}o" else "${months}mo"
            }
        }
    }
}
