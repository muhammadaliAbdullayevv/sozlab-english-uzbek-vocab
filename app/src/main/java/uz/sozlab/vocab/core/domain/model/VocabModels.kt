package uz.sozlab.vocab.core.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class WordListEntry(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val isBookmarked: Boolean
)

@Immutable
data class Word(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val uzbekCyrillic: String = "",
    val ipaUs: String,
    val ipaUk: String,
    val partOfSpeech: PartOfSpeech,
    val cefrLevel: CefrLevel,
    val frequencyRank: Int,
    val definitionEn: String,
    val definitionUz: String,
    val exampleEn: String,
    val exampleUz: String,
    val isUserCreated: Boolean = false,
    val progress: WordProgress? = null
)

@Immutable
data class WordProgress(
    val wordId: Long,
    val srsState: SrsState = SrsState.NEW,
    val stability: Double = 0.0,
    val difficulty: Double = 5.0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val dueAtEpochMs: Long = 0L,
    val lastReviewedAtEpochMs: Long = 0L,
    val isBookmarked: Boolean = false,
    val masteryLevel: Int = 0
)

@Immutable
data class Deck(
    val id: Long,
    val titleEn: String,
    val titleUz: String,
    val descriptionEn: String,
    val descriptionUz: String,
    val category: String,
    val cefrLevel: CefrLevel?,
    val iconKey: String,
    val isCustom: Boolean,
    val sortOrder: Int,
    val wordCount: Int = 0,
    val masteredCount: Int = 0,
    val dueCount: Int = 0
)

data class DailyActivity(
    val epochDay: Long,
    val wordsReviewed: Int = 0,
    val newWordsLearned: Int = 0,
    val xpEarned: Int = 0,
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0
)

data class CefrMasteryStat(
    val level: CefrLevel,
    val totalWords: Int,
    val startedWords: Int,
    val masteredWords: Int
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val targetLevel: CefrLevel = CefrLevel.B1,
    val dailyGoalXp: Int = 50,
    val dailyNewWordsLimit: Int = 15,
    val ttsAccent: TtsAccent = TtsAccent.US,
    val ttsSpeed: Float = 1.0f,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val streakFreezeCount: Int = 1,
    val lastStreakFreezeEpochDay: Long = 0L,
    val syncedDatasetVersion: Int = 1,
    val lastSyncEpochMs: Long = 0L
)
