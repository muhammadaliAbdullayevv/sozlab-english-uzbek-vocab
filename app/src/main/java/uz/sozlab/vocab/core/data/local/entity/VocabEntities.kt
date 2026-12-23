package uz.sozlab.vocab.core.data.local.entity

import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "words",
    indices = [
        Index(value = ["english"]),
        Index(value = ["uzbekLatin"]),
        Index(value = ["cefrLevel"]),
        Index(value = ["partOfSpeech"])
    ]
)
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val english: String,
    val uzbekLatin: String,
    val uzbekCyrillic: String = "",
    val ipaUs: String = "",
    val ipaUk: String = "",
    val partOfSpeech: String,
    val cefrLevel: String,
    val frequencyRank: Int = 9999,
    val definitionEn: String = "",
    val definitionUz: String = "",
    val exampleEn: String = "",
    val exampleUz: String = "",
    val isUserCreated: Boolean = false
)

@Fts4(contentEntity = WordEntity::class)
@Entity(tableName = "words_fts")
data class WordFtsEntity(
    val english: String,
    val uzbekLatin: String,
    val definitionEn: String,
    val definitionUz: String
)

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val titleEn: String,
    val titleUz: String,
    val descriptionEn: String = "",
    val descriptionUz: String = "",
    val category: String = "GENERAL",
    val cefrLevel: String? = null,
    val iconKey: String = "book",
    val isCustom: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(
    tableName = "deck_word_cross_ref",
    primaryKeys = ["deckId", "wordId"],
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["deckId"]),
        Index(value = ["wordId"])
    ]
)
data class DeckWordCrossRef(
    val deckId: Long,
    val wordId: Long
)

@Entity(
    tableName = "user_word_progress",
    foreignKeys = [
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class UserWordProgressEntity(
    @PrimaryKey
    val wordId: Long,
    val srsState: Int = 0,
    val stability: Double = 0.0,
    val difficulty: Double = 5.0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val dueAtEpochMs: Long = 0L,
    val lastReviewedAtEpochMs: Long = 0L,
    val isBookmarked: Boolean = false,
    val masteryLevel: Int = 0
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey
    val epochDay: Long,
    val wordsReviewed: Int = 0,
    val newWordsLearned: Int = 0,
    val xpEarned: Int = 0,
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0
)
