package uz.sozlab.vocab.core.domain.srs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.sozlab.vocab.core.domain.model.SrsState
import uz.sozlab.vocab.core.domain.model.StudyRating

class FsrsSchedulerTest {

    private val scheduler = FsrsScheduler()
    private val baseTime = 1_700_000_000_000L

    @Test
    fun newCard_goodTransitionsToReviewWithOneDayInterval() {
        val result = scheduler.schedule(current = null, wordId = 1L, rating = StudyRating.GOOD, nowEpochMs = baseTime)
        assertEquals(SrsState.REVIEW, result.updatedProgress.srsState)
        assertEquals(FsrsScheduler.DAY_MS, result.intervalMs)
        assertEquals(1, result.updatedProgress.reps)
    }

    @Test
    fun newCard_againStaysInLearningWithShortInterval() {
        val result = scheduler.schedule(current = null, wordId = 1L, rating = StudyRating.AGAIN, nowEpochMs = baseTime)
        assertEquals(SrsState.LEARNING, result.updatedProgress.srsState)
        assertEquals(FsrsScheduler.MINUTE_MS, result.intervalMs)
    }

    @Test
    fun reviewCard_repeatedGoodIncreasesIntervalAndMastery() {
        val first = scheduler.schedule(null, 1L, StudyRating.GOOD, baseTime)
        val t2 = baseTime + first.intervalMs
        val second = scheduler.schedule(first.updatedProgress, 1L, StudyRating.GOOD, t2)
        val t3 = t2 + second.intervalMs
        val third = scheduler.schedule(second.updatedProgress, 1L, StudyRating.GOOD, t3)

        assertTrue(second.intervalMs > first.intervalMs)
        assertTrue(third.intervalMs > second.intervalMs)
        assertTrue(third.updatedProgress.masteryLevel >= 2)
    }

    @Test
    fun reviewCard_againCausesLapseAndRelearning() {
        val first = scheduler.schedule(null, 1L, StudyRating.EASY, baseTime)
        val lapsed = scheduler.schedule(first.updatedProgress, 1L, StudyRating.AGAIN, baseTime + first.intervalMs)

        assertEquals(SrsState.RELEARNING, lapsed.updatedProgress.srsState)
        assertEquals(1, lapsed.updatedProgress.lapses)
        assertEquals(10 * FsrsScheduler.MINUTE_MS, lapsed.intervalMs)
    }

    @Test
    fun previewIntervals_ordersAgainShortestAndEasyLongest() {
        val previews = scheduler.previewIntervals(null, 1L, baseTime)
        assertTrue(previews[StudyRating.AGAIN]!! < previews[StudyRating.HARD]!!)
        assertTrue(previews[StudyRating.HARD]!! < previews[StudyRating.GOOD]!!)
        assertTrue(previews[StudyRating.GOOD]!! < previews[StudyRating.EASY]!!)
    }

    @Test
    fun formatIntervalShort_supportsEnglishAndUzbek() {
        assertEquals("10m", scheduler.formatIntervalShort(10 * FsrsScheduler.MINUTE_MS, isUzbek = false))
        assertEquals("10d", scheduler.formatIntervalShort(10 * FsrsScheduler.MINUTE_MS, isUzbek = true))
        assertEquals("4d", scheduler.formatIntervalShort(4 * FsrsScheduler.DAY_MS, isUzbek = false))
        assertEquals("4k", scheduler.formatIntervalShort(4 * FsrsScheduler.DAY_MS, isUzbek = true))
    }
}
