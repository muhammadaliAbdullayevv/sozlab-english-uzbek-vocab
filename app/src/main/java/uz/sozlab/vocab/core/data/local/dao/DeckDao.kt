package uz.sozlab.vocab.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.DeckWordCrossRef

@Dao
interface DeckDao {

    @Query(
        """
        SELECT d.*,
            COUNT(ref.wordId) AS wordCount,
            COUNT(CASE WHEN p.masteryLevel >= 3 THEN 1 END) AS masteredCount,
            COUNT(CASE WHEN p.srsState > 0 AND p.dueAtEpochMs <= :nowEpochMs THEN 1 END) AS dueCount
        FROM decks d
        LEFT JOIN deck_word_cross_ref ref ON d.id = ref.deckId
        LEFT JOIN user_word_progress p ON ref.wordId = p.wordId
        GROUP BY d.id
        ORDER BY d.isCustom ASC, d.sortOrder ASC, d.id ASC
        """
    )
    fun observeDecksWithStats(nowEpochMs: Long): Flow<List<DeckWithStats>>

    @Query("SELECT * FROM decks WHERE id = :deckId")
    suspend fun getDeckById(deckId: Long): DeckEntity?

    @Query("SELECT deckId FROM deck_word_cross_ref WHERE wordId = :wordId")
    fun observeDeckIdsForWord(wordId: Long): Flow<List<Long>>

    @Query("SELECT * FROM decks WHERE isCustom = 1 ORDER BY id ASC")
    suspend fun getCustomDecks(): List<DeckEntity>

    @Query("SELECT * FROM deck_word_cross_ref WHERE deckId IN (SELECT id FROM decks WHERE isCustom = 1)")
    suspend fun getCustomDeckCrossRefs(): List<DeckWordCrossRef>

    @Query("SELECT COUNT(*) FROM decks WHERE isCustom = 0")
    suspend fun countSeededDecks(): Int

    @Query("SELECT MAX(id) FROM decks WHERE isCustom = 1")
    suspend fun getMaxCustomDeckId(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecks(decks: List<DeckEntity>): List<Long>

    @Upsert
    suspend fun upsertDecks(decks: List<DeckEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDeckWordCrossRef(crossRef: DeckWordCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDeckWordCrossRefs(crossRefs: List<DeckWordCrossRef>)

    @Query("DELETE FROM deck_word_cross_ref WHERE deckId = :deckId AND wordId = :wordId")
    suspend fun removeWordFromDeck(deckId: Long, wordId: Long)

    @Query("DELETE FROM decks WHERE id = :deckId AND isCustom = 1")
    suspend fun deleteCustomDeck(deckId: Long)
}
