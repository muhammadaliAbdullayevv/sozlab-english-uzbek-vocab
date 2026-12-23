package uz.sozlab.vocab.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import uz.sozlab.vocab.core.data.local.entity.WordEntity

data class WordSummaryRow(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val isBookmarked: Boolean
)

@Dao
interface WordDao {

    @Query(
        """
        SELECT w.id, w.english, w.uzbekLatin, COALESCE(p.isBookmarked, 0) AS isBookmarked
        FROM words w
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        WHERE (:cefrLevel IS NULL OR w.cefrLevel = :cefrLevel)
          AND (:partOfSpeech IS NULL OR w.partOfSpeech = :partOfSpeech)
          AND (:bookmarkedOnly = 0 OR p.isBookmarked = 1)
          AND (
            :query = '' OR
            w.english LIKE '%' || :query || '%' OR
            w.uzbekLatin LIKE '%' || :query || '%'
          )
        ORDER BY
          CASE WHEN :query != '' AND LOWER(w.english) = LOWER(:query) THEN 0
               WHEN :query != '' AND LOWER(w.uzbekLatin) = LOWER(:query) THEN 1
               WHEN :query != '' AND LOWER(w.english) LIKE LOWER(:query) || '%' THEN 2
               WHEN :query != '' AND LOWER(w.uzbekLatin) LIKE LOWER(:query) || '%' THEN 3
               ELSE 4 END,
          CASE WHEN :query = '' AND w.frequencyRank <= 3000 THEN 0 ELSE 1 END,
          LOWER(w.english) ASC,
          w.id ASC
        LIMIT :limit
        """
    )
    fun observeDictionarySummaries(
        query: String,
        cefrLevel: String?,
        partOfSpeech: String?,
        bookmarkedOnly: Boolean,
        limit: Int
    ): Flow<List<WordSummaryRow>>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        WHERE (:cefrLevel IS NULL OR w.cefrLevel = :cefrLevel)
          AND (:partOfSpeech IS NULL OR w.partOfSpeech = :partOfSpeech)
          AND (:bookmarkedOnly = 0 OR p.isBookmarked = 1)
          AND (
            :query = '' OR
            w.english LIKE '%' || :query || '%' OR
            w.uzbekLatin LIKE '%' || :query || '%' OR
            w.definitionEn LIKE '%' || :query || '%' OR
            w.definitionUz LIKE '%' || :query || '%'
          )
        ORDER BY
          CASE WHEN :query != '' AND LOWER(w.english) = LOWER(:query) THEN 0
               WHEN :query != '' AND LOWER(w.uzbekLatin) = LOWER(:query) THEN 1
               WHEN :query != '' AND LOWER(w.english) LIKE LOWER(:query) || '%' THEN 2
               WHEN :query != '' AND LOWER(w.uzbekLatin) LIKE LOWER(:query) || '%' THEN 3
               ELSE 4 END,
          CASE WHEN :query = '' AND w.frequencyRank <= 3000 THEN 0 ELSE 1 END,
          CASE WHEN :query = '' THEN LOWER(w.english) ELSE '' END ASC,
          w.frequencyRank ASC,
          w.id ASC
        LIMIT :limit
        """
    )
    fun observeDictionaryWords(
        query: String,
        cefrLevel: String?,
        partOfSpeech: String?,
        bookmarkedOnly: Boolean,
        limit: Int = 300
    ): Flow<List<WordWithProgress>>

    @Transaction
    @Query(
        """
        SELECT words.* FROM words
        JOIN words_fts ON words.id = words_fts.rowid
        WHERE words_fts MATCH :ftsQuery
        ORDER BY words.frequencyRank ASC
        LIMIT :limit
        """
    )
    suspend fun searchFts(ftsQuery: String, limit: Int = 100): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words WHERE id = :wordId")
    fun observeWordById(wordId: Long): Flow<WordWithProgress?>

    @Transaction
    @Query("SELECT * FROM words WHERE id = :wordId")
    suspend fun getWordById(wordId: Long): WordWithProgress?

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN deck_word_cross_ref ref ON w.id = ref.wordId
        WHERE ref.deckId = :deckId
        ORDER BY w.frequencyRank ASC, w.id ASC
        """
    )
    fun observeWordsInDeck(deckId: Long): Flow<List<WordWithProgress>>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN deck_word_cross_ref ref ON w.id = ref.wordId
        WHERE ref.deckId = :deckId
        ORDER BY w.frequencyRank ASC, w.id ASC
        """
    )
    suspend fun getWordsInDeck(deckId: Long): List<WordWithProgress>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN user_word_progress p ON w.id = p.wordId
        WHERE p.srsState > 0 AND p.dueAtEpochMs <= :nowEpochMs
        ORDER BY p.dueAtEpochMs ASC
        LIMIT :limit
        """
    )
    suspend fun getDueWords(nowEpochMs: Long, limit: Int = 50): List<WordWithProgress>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN deck_word_cross_ref ref ON w.id = ref.wordId
        INNER JOIN user_word_progress p ON w.id = p.wordId
        WHERE ref.deckId = :deckId AND p.srsState > 0 AND p.dueAtEpochMs <= :nowEpochMs
        ORDER BY p.dueAtEpochMs ASC
        LIMIT :limit
        """
    )
    suspend fun getDueWordsInDeck(deckId: Long, nowEpochMs: Long, limit: Int = 50): List<WordWithProgress>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        WHERE p.wordId IS NULL OR p.srsState = 0
        ORDER BY w.frequencyRank ASC, w.id ASC
        LIMIT :limit
        """
    )
    suspend fun getNewWords(limit: Int = 20): List<WordWithProgress>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN deck_word_cross_ref ref ON w.id = ref.wordId
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        WHERE ref.deckId = :deckId AND (p.wordId IS NULL OR p.srsState = 0)
        ORDER BY w.frequencyRank ASC, w.id ASC
        LIMIT :limit
        """
    )
    suspend fun getNewWordsInDeck(deckId: Long, limit: Int = 20): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words ORDER BY frequencyRank ASC LIMIT :limit")
    suspend fun getTopFrequencyWords(limit: Int = 100): List<WordWithProgress>

    @Query(
        """
        SELECT w.id, w.english, w.uzbekLatin, COALESCE(p.isBookmarked, 0) AS isBookmarked
        FROM words w
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        WHERE (:cefrLevel IS NULL OR w.cefrLevel = :cefrLevel)
          AND (
            LOWER(SUBSTR(w.english, 1, 1)) = :firstEn
            OR LOWER(SUBSTR(w.uzbekLatin, 1, 1)) = :firstUz
            OR LENGTH(w.english) BETWEEN :minLen AND :maxLen
          )
        ORDER BY w.frequencyRank ASC, w.id ASC
        LIMIT :limit
        """
    )
    suspend fun getFuzzyCandidates(
        firstEn: String,
        firstUz: String,
        minLen: Int,
        maxLen: Int,
        cefrLevel: String?,
        limit: Int = 280
    ): List<WordSummaryRow>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN user_word_progress p ON w.id = p.wordId
        WHERE p.lapses > 0 OR (p.reps > 0 AND p.masteryLevel <= 1)
        ORDER BY p.lapses DESC, p.lastReviewedAtEpochMs DESC
        """
    )
    fun observeWeakWords(): Flow<List<WordWithProgress>>

    @Transaction
    @Query(
        """
        SELECT w.* FROM words w
        INNER JOIN user_word_progress p ON w.id = p.wordId
        WHERE p.lapses > 0 OR (p.reps > 0 AND p.masteryLevel <= 1)
        ORDER BY p.lapses DESC, p.lastReviewedAtEpochMs DESC
        LIMIT :limit
        """
    )
    suspend fun getWeakWords(limit: Int = 30): List<WordWithProgress>

    @Transaction
    @Query("SELECT * FROM words WHERE TRIM(exampleEn) != '' ORDER BY frequencyRank ASC LIMIT :limit")
    suspend fun getWordsWithExamples(limit: Int = 180): List<WordWithProgress>

    @Query("SELECT * FROM words WHERE isUserCreated = 1 ORDER BY id ASC")
    suspend fun getUserCreatedWords(): List<WordEntity>

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query("SELECT COUNT(*) FROM words")
    fun observeTotalWordCount(): Flow<Int>

    @Query("SELECT MAX(id) FROM words WHERE isUserCreated = 1")
    suspend fun getMaxUserWordId(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<WordEntity>): List<Long>

    @Upsert
    suspend fun upsertWords(words: List<WordEntity>)
}
