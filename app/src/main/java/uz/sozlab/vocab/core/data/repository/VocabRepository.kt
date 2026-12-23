package uz.sozlab.vocab.core.data.repository

import android.util.Log
import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import uz.sozlab.vocab.core.common.IoDispatcher
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.local.SeedDataLoader
import uz.sozlab.vocab.core.data.local.SozLabDatabase
import uz.sozlab.vocab.core.data.local.dao.ActivityDao
import uz.sozlab.vocab.core.data.local.dao.DeckDao
import uz.sozlab.vocab.core.data.local.dao.ProgressDao
import uz.sozlab.vocab.core.data.local.dao.WordDao
import uz.sozlab.vocab.core.data.local.entity.DailyActivityEntity
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.DeckWordCrossRef
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity
import uz.sozlab.vocab.core.data.local.entity.WordEntity
import uz.sozlab.vocab.core.data.local.toDomain
import uz.sozlab.vocab.core.data.local.toEntity
import uz.sozlab.vocab.core.data.remote.SozLabApiClient
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.CefrMasteryStat
import uz.sozlab.vocab.core.domain.model.DailyActivity
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.SrsState
import uz.sozlab.vocab.core.domain.model.StudyRating
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.srs.FsrsScheduler
import uz.sozlab.vocab.core.domain.usecase.StreakCalculator
import uz.sozlab.vocab.core.domain.usecase.StreakSummary
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class SyncStatus(
    val isSyncing: Boolean = false,
    val syncedSoFar: Int = 0,
    val totalTarget: Int = 0,
    val lastError: String? = null
)

@Singleton
class VocabRepository @Inject constructor(
    private val database: SozLabDatabase,
    private val wordDao: WordDao,
    private val deckDao: DeckDao,
    private val progressDao: ProgressDao,
    private val activityDao: ActivityDao,
    private val seedDataLoader: SeedDataLoader,
    private val apiClient: SozLabApiClient,
    private val preferencesDataStore: PreferencesDataStore,
    private val fsrsScheduler: FsrsScheduler,
    private val streakCalculator: StreakCalculator,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    companion object {
        const val WEAK_WORDS_DECK_ID = -2L
        const val BUNDLED_DATASET_VERSION = 2
    }

    private val syncMutex = Mutex()
    private val _syncStatus = MutableStateFlow(SyncStatus())
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    suspend fun ensureInitialized() {
        seedDataLoader.ensureSeeded()
    }

    fun observeTotalWordCount(): Flow<Int> = wordDao.observeTotalWordCount()

    suspend fun syncFromServer(force: Boolean = false): Result<Int> = withContext(ioDispatcher) {
        syncMutex.withLock {
            _syncStatus.value = SyncStatus(isSyncing = true)
            runCatching {
                ensureInitialized()
                Log.i("SozLabSync", "Checking server dataset version...")
                val health = apiClient.fetchHealth().getOrThrow()
                val localCount = wordDao.countWords()
                val prefs = preferencesDataStore.preferences.first()
                Log.i(
                    "SozLabSync",
                    "Health ok: serverWords=${health.wordsCount}, serverVer=${health.datasetVersion}, localWords=$localCount, localVer=${prefs.syncedDatasetVersion}"
                )
                val effectiveVersion = if (localCount >= 12_600) {
                    maxOf(prefs.syncedDatasetVersion, BUNDLED_DATASET_VERSION)
                } else {
                    prefs.syncedDatasetVersion
                }
                if (!force && localCount >= health.wordsCount && health.datasetVersion <= effectiveVersion) {
                    preferencesDataStore.setSyncMetadata(
                        version = health.datasetVersion,
                        epochMs = System.currentTimeMillis()
                    )
                    _syncStatus.value = SyncStatus(
                        isSyncing = false,
                        syncedSoFar = localCount,
                        totalTarget = localCount,
                        lastError = null
                    )
                    return@runCatching localCount
                }

                _syncStatus.value = SyncStatus(isSyncing = true, syncedSoFar = 0, totalTarget = health.wordsCount)

                val remoteDecks = apiClient.fetchDecks().getOrThrow()
                val deckEntities = remoteDecks.map {
                    DeckEntity(
                        id = it.id,
                        titleEn = it.titleEn,
                        titleUz = it.titleUz,
                        descriptionEn = it.descriptionEn,
                        descriptionUz = it.descriptionUz,
                        category = it.category,
                        cefrLevel = it.cefrLevel,
                        iconKey = it.iconKey,
                        isCustom = false,
                        sortOrder = it.sortOrder
                    )
                }

                database.withTransaction {
                    if (deckEntities.isNotEmpty()) {
                        deckDao.upsertDecks(deckEntities)
                    }
                }

                var offset = 0
                val pageSize = 2000
                var totalSynced = 0
                while (true) {
                    val page = apiClient.fetchWordsPage(limit = pageSize, offset = offset).getOrThrow()
                    if (page.items.isEmpty()) break

                    val wordEntities = page.items.map {
                        WordEntity(
                            id = it.id,
                            english = it.english,
                            uzbekLatin = it.uzbekLatin,
                            uzbekCyrillic = it.uzbekCyrillic,
                            ipaUs = it.ipaUs,
                            ipaUk = it.ipaUk,
                            partOfSpeech = it.partOfSpeech,
                            cefrLevel = it.cefrLevel,
                            frequencyRank = it.frequencyRank,
                            definitionEn = it.definitionEn,
                            definitionUz = it.definitionUz,
                            exampleEn = it.exampleEn,
                            exampleUz = it.exampleUz,
                            isUserCreated = false
                        )
                    }
                    val crossRefs = page.items.flatMap { w ->
                        w.deckIds.map { deckId -> DeckWordCrossRef(deckId = deckId, wordId = w.id) }
                    }

                    database.withTransaction {
                        wordDao.upsertWords(wordEntities)
                        if (crossRefs.isNotEmpty()) {
                            deckDao.insertDeckWordCrossRefs(crossRefs)
                        }
                    }

                    totalSynced += page.items.size
                    offset += page.items.size
                    _syncStatus.value = SyncStatus(
                        isSyncing = true,
                        syncedSoFar = totalSynced,
                        totalTarget = page.total.coerceAtLeast(health.wordsCount)
                    )
                    Log.i("SozLabSync", "Synced page: $totalSynced / ${page.total}")
                    if (offset >= page.total || page.items.size < pageSize) break
                }

                preferencesDataStore.setSyncMetadata(
                    version = health.datasetVersion,
                    epochMs = System.currentTimeMillis()
                )
                _syncStatus.value = SyncStatus(
                    isSyncing = false,
                    syncedSoFar = totalSynced,
                    totalTarget = totalSynced,
                    lastError = null
                )
                totalSynced
            }.onFailure { err ->
                Log.e("SozLabSync", "Sync failed: ${err.message}", err)
                _syncStatus.value = SyncStatus(
                    isSyncing = false,
                    lastError = err.message ?: "Sync failed"
                )
            }
        }
    }

    fun observeDictionarySummaries(
        query: String,
        cefrLevel: CefrLevel?,
        partOfSpeech: PartOfSpeech?,
        bookmarkedOnly: Boolean,
        limit: Int
    ): Flow<List<uz.sozlab.vocab.core.domain.model.WordListEntry>> {
        val trimmed = query.trim()
        return wordDao.observeDictionarySummaries(
            query = trimmed,
            cefrLevel = cefrLevel?.name,
            partOfSpeech = partOfSpeech?.name,
            bookmarkedOnly = bookmarkedOnly,
            limit = limit
        ).map { rows ->
            rows.map { row ->
                uz.sozlab.vocab.core.domain.model.WordListEntry(
                    id = row.id,
                    english = row.english,
                    uzbekLatin = row.uzbekLatin,
                    isBookmarked = row.isBookmarked
                )
            }
        }
    }

    fun observeDictionary(
        query: String,
        cefrLevel: CefrLevel?,
        partOfSpeech: PartOfSpeech?,
        bookmarkedOnly: Boolean
    ): Flow<List<Word>> {
        val trimmed = query.trim()
        return wordDao.observeDictionaryWords(
            query = trimmed,
            cefrLevel = cefrLevel?.name,
            partOfSpeech = partOfSpeech?.name,
            bookmarkedOnly = bookmarkedOnly,
            limit = if (trimmed.isEmpty()) 120 else 200
        ).map { list -> list.map { it.toDomain() } }
    }

    fun observeWord(wordId: Long): Flow<Word?> =
        wordDao.observeWordById(wordId).map { it?.toDomain() }

    fun observeDeckIdsForWord(wordId: Long): Flow<List<Long>> =
        deckDao.observeDeckIdsForWord(wordId)

    fun observeDecks(): Flow<List<Deck>> =
        deckDao.observeDecksWithStats(System.currentTimeMillis())
            .map { list -> list.map { it.toDomain() } }

    fun observeWordsInDeck(deckId: Long): Flow<List<Word>> =
        wordDao.observeWordsInDeck(deckId).map { list -> list.map { it.toDomain() } }

    suspend fun getDeck(deckId: Long): Deck? = withContext(ioDispatcher) {
        ensureInitialized()
        deckDao.getDeckById(deckId)?.toDomain()
    }

    fun observeDueCount(): Flow<Int> =
        progressDao.observeDueCount(System.currentTimeMillis())

    fun observeMasteredCount(): Flow<Int> =
        progressDao.observeMasteredCount()

    fun observeStartedCount(): Flow<Int> =
        progressDao.observeStartedCount()

    fun observeBookmarkedCount(): Flow<Int> =
        progressDao.observeBookmarkedCount()

    fun observeWeakWordsCount(): Flow<Int> =
        progressDao.observeWeakWordsCount()

    fun observeWeakWords(): Flow<List<Word>> =
        wordDao.observeWeakWords().map { list -> list.map { it.toDomain() } }

    suspend fun findFuzzySuggestions(
        query: String,
        cefrLevel: CefrLevel?
    ): List<uz.sozlab.vocab.core.domain.model.WordListEntry> = withContext(ioDispatcher) {
        val clean = query.trim().lowercase()
        if (clean.length < 3) return@withContext emptyList()
        val firstChar = clean.take(1)
        val minLen = (clean.length - 2).coerceAtLeast(1)
        val maxLen = clean.length + 2
        val candidates = wordDao.getFuzzyCandidates(
            firstEn = firstChar,
            firstUz = firstChar,
            minLen = minLen,
            maxLen = maxLen,
            cefrLevel = cefrLevel?.name,
            limit = 300
        ).map { row ->
            uz.sozlab.vocab.core.domain.model.WordListEntry(
                id = row.id,
                english = row.english,
                uzbekLatin = row.uzbekLatin,
                isBookmarked = row.isBookmarked
            )
        }
        uz.sozlab.vocab.core.domain.usecase.FuzzySearchMatcher.findBestMatches(clean, candidates, maxResults = 6)
    }

    fun observeCefrStats(): Flow<List<CefrMasteryStat>> =
        progressDao.observeCefrMasteryStats().map { list ->
            list.map { it.toDomain() }.sortedBy { it.level.sortOrder }
        }

    fun observeRecentActivity(days: Int = 35): Flow<List<DailyActivity>> =
        activityDao.observeRecentActivity(days).map { list -> list.map { it.toDomain() } }

    fun observeStreakSummary(): Flow<StreakSummary> = combine(
        observeRecentActivity(60),
        preferencesDataStore.preferences
    ) { activities, prefs ->
        val todayEpochDay = LocalDate.now().toEpochDay()
        streakCalculator.calculate(activities, todayEpochDay, prefs.dailyGoalXp)
    }

    suspend fun getStudyQueue(
        deckId: Long? = null,
        maxSessionSize: Int = 20
    ): List<Word> = withContext(ioDispatcher) {
        ensureInitialized()
        if (deckId == WEAK_WORDS_DECK_ID) {
            return@withContext wordDao.getWeakWords(maxSessionSize).map { it.toDomain() }
        }
        val now = System.currentTimeMillis()
        val prefs = preferencesDataStore.preferences.first()
        val todayActivity = activityDao.getActivityForDay(LocalDate.now().toEpochDay())
        val learnedToday = todayActivity?.newWordsLearned ?: 0
        val remainingNewAllowance = (prefs.dailyNewWordsLimit - learnedToday).coerceAtLeast(3)

        val dueWords = if (deckId != null) {
            wordDao.getDueWordsInDeck(deckId, now, maxSessionSize)
        } else {
            wordDao.getDueWords(now, maxSessionSize)
        }

        val slotsLeft = (maxSessionSize - dueWords.size).coerceAtLeast(0)
        val newLimit = minOf(slotsLeft, remainingNewAllowance)
        val newWords = if (newLimit > 0) {
            if (deckId != null) {
                wordDao.getNewWordsInDeck(deckId, newLimit)
            } else {
                wordDao.getNewWords(newLimit)
            }
        } else {
            emptyList()
        }

        val combined = (dueWords + newWords).distinctBy { it.word.id }.map { it.toDomain() }
        if (combined.isNotEmpty()) return@withContext combined

        // Fallback: if user wants extra practice in a deck with nothing due, return words in deck
        if (deckId != null) {
            wordDao.getWordsInDeck(deckId).take(maxSessionSize).map { it.toDomain() }
        } else {
            wordDao.getTopFrequencyWords(maxSessionSize).map { it.toDomain() }
        }
    }

    suspend fun getQuizWordsAndPool(
        deckId: Long? = null,
        count: Int = 10,
        requireExamples: Boolean = false
    ): Pair<List<Word>, List<Word>> = withContext(ioDispatcher) {
        ensureInitialized()
        val pool = wordDao.getTopFrequencyWords(220).map { it.toDomain() }
        val targets = when {
            deckId == WEAK_WORDS_DECK_ID -> {
                val weak = wordDao.getWeakWords(count.coerceAtLeast(15)).map { it.toDomain() }
                if (requireExamples) weak.filter { it.exampleEn.isNotBlank() }.ifEmpty { weak } else weak
            }
            deckId != null -> wordDao.getWordsInDeck(deckId).map { it.toDomain() }
            requireExamples -> wordDao.getWordsWithExamples(80).map { it.toDomain() }.shuffled().take(count.coerceAtLeast(24))
            else -> {
                val now = System.currentTimeMillis()
                val due = wordDao.getDueWords(now, count).map { it.toDomain() }
                if (due.size >= 4) due else pool.shuffled().take(count)
            }
        }
        targets to pool
    }

    suspend fun recordFlashcardReview(
        wordId: Long,
        rating: StudyRating,
        nowEpochMs: Long = System.currentTimeMillis()
    ) = withContext(ioDispatcher) {
        database.withTransaction {
            val existing = progressDao.getProgress(wordId)?.toDomain()
            val isNewWord = existing == null || existing.srsState == SrsState.NEW
            val scheduled = fsrsScheduler.schedule(existing, wordId, rating, nowEpochMs)
            progressDao.upsertProgress(scheduled.updatedProgress.toEntity())

            val today = LocalDate.now().toEpochDay()
            val currentActivity = activityDao.getActivityForDay(today) ?: DailyActivityEntity(epochDay = today)
            val xpGain = when (rating) {
                StudyRating.AGAIN -> 2
                StudyRating.HARD -> 4
                StudyRating.GOOD -> 6
                StudyRating.EASY -> 8
            }
            activityDao.upsertActivity(
                currentActivity.copy(
                    wordsReviewed = currentActivity.wordsReviewed + 1,
                    newWordsLearned = currentActivity.newWordsLearned + if (isNewWord) 1 else 0,
                    xpEarned = currentActivity.xpEarned + xpGain
                )
            )
        }
    }

    suspend fun recordQuizSession(
        results: List<Pair<Long, Boolean>>,
        xpEarned: Int
    ) = withContext(ioDispatcher) {
        if (results.isEmpty()) return@withContext
        val now = System.currentTimeMillis()
        database.withTransaction {
            val correctCount = results.count { it.second }
            val today = LocalDate.now().toEpochDay()
            val currentActivity = activityDao.getActivityForDay(today) ?: DailyActivityEntity(epochDay = today)
            activityDao.upsertActivity(
                currentActivity.copy(
                    wordsReviewed = currentActivity.wordsReviewed + results.size,
                    xpEarned = currentActivity.xpEarned + xpEarned,
                    quizCorrect = currentActivity.quizCorrect + correctCount,
                    quizTotal = currentActivity.quizTotal + results.size
                )
            )

            // Gently nudge progress for quizzed words
            for ((wordId, correct) in results) {
                val existing = progressDao.getProgress(wordId)?.toDomain()
                val rating = if (correct) StudyRating.GOOD else StudyRating.AGAIN
                if (existing == null) {
                    val scheduled = fsrsScheduler.schedule(null, wordId, rating, now)
                    progressDao.upsertProgress(scheduled.updatedProgress.toEntity())
                } else if (!correct && existing.srsState == SrsState.REVIEW) {
                    val scheduled = fsrsScheduler.schedule(existing, wordId, StudyRating.AGAIN, now)
                    progressDao.upsertProgress(scheduled.updatedProgress.toEntity())
                }
            }
        }
    }

    suspend fun toggleBookmark(wordId: Long) = withContext(ioDispatcher) {
        database.withTransaction {
            val existing = progressDao.getProgress(wordId)
            if (existing == null) {
                progressDao.upsertProgress(
                    UserWordProgressEntity(
                        wordId = wordId,
                        isBookmarked = true
                    )
                )
            } else {
                progressDao.upsertProgress(existing.copy(isBookmarked = !existing.isBookmarked))
            }
        }
    }

    suspend fun createCustomDeck(title: String, description: String): Long = withContext(ioDispatcher) {
        val nextId = ((deckDao.getMaxCustomDeckId() ?: 99_999L) + 1L).coerceAtLeast(100_000L)
        deckDao.insertDeck(
            DeckEntity(
                id = nextId,
                titleEn = title.trim(),
                titleUz = title.trim(),
                descriptionEn = description.trim(),
                descriptionUz = description.trim(),
                category = "CUSTOM",
                cefrLevel = null,
                iconKey = "folder",
                isCustom = true,
                sortOrder = 999
            )
        )
        nextId
    }

    suspend fun deleteCustomDeck(deckId: Long) = withContext(ioDispatcher) {
        deckDao.deleteCustomDeck(deckId)
    }

    suspend fun toggleWordInDeck(deckId: Long, wordId: Long, currentlyInDeck: Boolean) =
        withContext(ioDispatcher) {
            if (currentlyInDeck) {
                deckDao.removeWordFromDeck(deckId, wordId)
            } else {
                deckDao.insertDeckWordCrossRef(DeckWordCrossRef(deckId = deckId, wordId = wordId))
            }
        }

    suspend fun createCustomWord(
        english: String,
        uzbekLatin: String,
        partOfSpeech: PartOfSpeech,
        cefrLevel: CefrLevel,
        definitionEn: String,
        exampleEn: String,
        exampleUz: String,
        targetDeckId: Long? = null
    ): Long = withContext(ioDispatcher) {
        database.withTransaction {
            val nextId = ((wordDao.getMaxUserWordId() ?: 999_999L) + 1L).coerceAtLeast(1_000_000L)
            wordDao.insertWord(
                WordEntity(
                    id = nextId,
                    english = english.trim(),
                    uzbekLatin = uzbekLatin.trim(),
                    partOfSpeech = partOfSpeech.name,
                    cefrLevel = cefrLevel.name,
                    frequencyRank = 50000,
                    definitionEn = definitionEn.trim(),
                    definitionUz = uzbekLatin.trim(),
                    exampleEn = exampleEn.trim(),
                    exampleUz = exampleUz.trim(),
                    isUserCreated = true
                )
            )
            if (targetDeckId != null) {
                deckDao.insertDeckWordCrossRef(DeckWordCrossRef(deckId = targetDeckId, wordId = nextId))
            }
            nextId
        }
    }
}
