package uz.sozlab.vocab.core.data.repository

import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uz.sozlab.vocab.core.common.IoDispatcher
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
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
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.ThemeMode
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.UserPreferences
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupPayload(
    val formatVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val progress: List<BackupWordProgress>,
    val dailyActivity: List<BackupDailyActivity>,
    val customWords: List<BackupCustomWord>,
    val customDecks: List<BackupCustomDeck>,
    val customDeckRefs: List<BackupDeckRef>,
    val preferences: BackupPreferences
)

@Serializable
data class BackupWordProgress(
    val wordId: Long,
    val srsState: Int,
    val stability: Double,
    val difficulty: Double,
    val reps: Int,
    val lapses: Int,
    val dueAtEpochMs: Long,
    val lastReviewedAtEpochMs: Long,
    val isBookmarked: Boolean,
    val masteryLevel: Int
)

@Serializable
data class BackupDailyActivity(
    val epochDay: Long,
    val wordsReviewed: Int,
    val newWordsLearned: Int,
    val xpEarned: Int,
    val quizCorrect: Int,
    val quizTotal: Int
)

@Serializable
data class BackupCustomWord(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val partOfSpeech: String,
    val cefrLevel: String,
    val definitionEn: String,
    val exampleEn: String,
    val exampleUz: String
)

@Serializable
data class BackupCustomDeck(
    val id: Long,
    val titleEn: String,
    val descriptionEn: String
)

@Serializable
data class BackupDeckRef(
    val deckId: Long,
    val wordId: Long
)

@Serializable
data class BackupPreferences(
    val uiLanguage: String,
    val targetLevel: String,
    val dailyGoalXp: Int,
    val dailyNewWordsLimit: Int,
    val ttsAccent: String,
    val ttsSpeed: Float,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val themeMode: String
)

/**
 * Boundary for future cloud sync (e.g., Supabase / Firebase).
 */
interface SyncRepository {
    suspend fun syncIfConnected(): Result<Unit>
}

@Singleton
class NoOpSyncRepository @Inject constructor() : SyncRepository {
    override suspend fun syncIfConnected(): Result<Unit> = Result.success(Unit)
}

@Singleton
class BackupRepository @Inject constructor(
    private val database: SozLabDatabase,
    private val wordDao: WordDao,
    private val deckDao: DeckDao,
    private val progressDao: ProgressDao,
    private val activityDao: ActivityDao,
    private val preferencesDataStore: PreferencesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToJson(): String = withContext(ioDispatcher) {
        val prefs = preferencesDataStore.preferences.first()
        val payload = BackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            progress = progressDao.getAllProgress().map {
                BackupWordProgress(
                    wordId = it.wordId,
                    srsState = it.srsState,
                    stability = it.stability,
                    difficulty = it.difficulty,
                    reps = it.reps,
                    lapses = it.lapses,
                    dueAtEpochMs = it.dueAtEpochMs,
                    lastReviewedAtEpochMs = it.lastReviewedAtEpochMs,
                    isBookmarked = it.isBookmarked,
                    masteryLevel = it.masteryLevel
                )
            },
            dailyActivity = activityDao.getAllActivity().map {
                BackupDailyActivity(
                    epochDay = it.epochDay,
                    wordsReviewed = it.wordsReviewed,
                    newWordsLearned = it.newWordsLearned,
                    xpEarned = it.xpEarned,
                    quizCorrect = it.quizCorrect,
                    quizTotal = it.quizTotal
                )
            },
            customWords = wordDao.getUserCreatedWords().map {
                BackupCustomWord(
                    id = it.id,
                    english = it.english,
                    uzbekLatin = it.uzbekLatin,
                    partOfSpeech = it.partOfSpeech,
                    cefrLevel = it.cefrLevel,
                    definitionEn = it.definitionEn,
                    exampleEn = it.exampleEn,
                    exampleUz = it.exampleUz
                )
            },
            customDecks = deckDao.getCustomDecks().map {
                BackupCustomDeck(
                    id = it.id,
                    titleEn = it.titleEn,
                    descriptionEn = it.descriptionEn
                )
            },
            customDeckRefs = deckDao.getCustomDeckCrossRefs().map {
                BackupDeckRef(deckId = it.deckId, wordId = it.wordId)
            },
            preferences = BackupPreferences(
                uiLanguage = prefs.uiLanguage.code,
                targetLevel = prefs.targetLevel.name,
                dailyGoalXp = prefs.dailyGoalXp,
                dailyNewWordsLimit = prefs.dailyNewWordsLimit,
                ttsAccent = prefs.ttsAccent.localeTag,
                ttsSpeed = prefs.ttsSpeed,
                reminderEnabled = prefs.reminderEnabled,
                reminderHour = prefs.reminderHour,
                reminderMinute = prefs.reminderMinute,
                themeMode = prefs.themeMode.code
            )
        )
        json.encodeToString(payload)
    }

    suspend fun exportToStream(outputStream: OutputStream) = withContext(ioDispatcher) {
        val serialized = exportToJson()
        outputStream.bufferedWriter().use { it.write(serialized) }
    }

    suspend fun importFromStream(inputStream: InputStream): Result<Int> = withContext(ioDispatcher) {
        runCatching {
            val raw = inputStream.bufferedReader().use { it.readText() }
            importFromJson(raw)
        }
    }

    suspend fun importFromJson(rawJson: String): Int = withContext(ioDispatcher) {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        database.withTransaction {
            val customWordEntities = payload.customWords.map {
                WordEntity(
                    id = it.id,
                    english = it.english,
                    uzbekLatin = it.uzbekLatin,
                    partOfSpeech = it.partOfSpeech,
                    cefrLevel = it.cefrLevel,
                    frequencyRank = 5000,
                    definitionEn = it.definitionEn,
                    definitionUz = it.uzbekLatin,
                    exampleEn = it.exampleEn,
                    exampleUz = it.exampleUz,
                    isUserCreated = true
                )
            }
            if (customWordEntities.isNotEmpty()) {
                wordDao.insertWords(customWordEntities)
            }

            val customDeckEntities = payload.customDecks.map {
                DeckEntity(
                    id = it.id,
                    titleEn = it.titleEn,
                    titleUz = it.titleEn,
                    descriptionEn = it.descriptionEn,
                    descriptionUz = it.descriptionEn,
                    category = "CUSTOM",
                    iconKey = "folder",
                    isCustom = true,
                    sortOrder = 999
                )
            }
            if (customDeckEntities.isNotEmpty()) {
                deckDao.insertDecks(customDeckEntities)
            }

            if (payload.customDeckRefs.isNotEmpty()) {
                deckDao.insertDeckWordCrossRefs(
                    payload.customDeckRefs.map { DeckWordCrossRef(it.deckId, it.wordId) }
                )
            }

            progressDao.upsertAllProgress(
                payload.progress.map {
                    UserWordProgressEntity(
                        wordId = it.wordId,
                        srsState = it.srsState,
                        stability = it.stability,
                        difficulty = it.difficulty,
                        reps = it.reps,
                        lapses = it.lapses,
                        dueAtEpochMs = it.dueAtEpochMs,
                        lastReviewedAtEpochMs = it.lastReviewedAtEpochMs,
                        isBookmarked = it.isBookmarked,
                        masteryLevel = it.masteryLevel
                    )
                }
            )

            activityDao.upsertAllActivity(
                payload.dailyActivity.map {
                    DailyActivityEntity(
                        epochDay = it.epochDay,
                        wordsReviewed = it.wordsReviewed,
                        newWordsLearned = it.newWordsLearned,
                        xpEarned = it.xpEarned,
                        quizCorrect = it.quizCorrect,
                        quizTotal = it.quizTotal
                    )
                }
            )
        }

        preferencesDataStore.restorePreferences(
            UserPreferences(
                onboardingCompleted = true,
                uiLanguage = AppLanguage.fromCode(payload.preferences.uiLanguage),
                targetLevel = CefrLevel.fromString(payload.preferences.targetLevel),
                dailyGoalXp = payload.preferences.dailyGoalXp,
                dailyNewWordsLimit = payload.preferences.dailyNewWordsLimit,
                ttsAccent = TtsAccent.fromTag(payload.preferences.ttsAccent),
                ttsSpeed = payload.preferences.ttsSpeed,
                reminderEnabled = payload.preferences.reminderEnabled,
                reminderHour = payload.preferences.reminderHour,
                reminderMinute = payload.preferences.reminderMinute,
                themeMode = ThemeMode.fromCode(payload.preferences.themeMode)
            )
        )
        payload.progress.size
    }
}
