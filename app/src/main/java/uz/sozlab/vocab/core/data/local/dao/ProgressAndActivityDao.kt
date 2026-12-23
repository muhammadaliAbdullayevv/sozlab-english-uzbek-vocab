package uz.sozlab.vocab.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import uz.sozlab.vocab.core.data.local.entity.DailyActivityEntity
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity

@Dao
interface ProgressDao {

    @Query("SELECT * FROM user_word_progress WHERE wordId = :wordId")
    suspend fun getProgress(wordId: Long): UserWordProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserWordProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllProgress(progressList: List<UserWordProgressEntity>)

    @Query("SELECT COUNT(*) FROM user_word_progress WHERE srsState > 0 AND dueAtEpochMs <= :nowEpochMs")
    fun observeDueCount(nowEpochMs: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_word_progress WHERE masteryLevel >= 3")
    fun observeMasteredCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_word_progress WHERE srsState > 0")
    fun observeStartedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_word_progress WHERE isBookmarked = 1")
    fun observeBookmarkedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_word_progress WHERE lapses > 0 OR (reps > 0 AND masteryLevel <= 1)")
    fun observeWeakWordsCount(): Flow<Int>

    @Query(
        """
        SELECT w.cefrLevel AS cefrLevel,
               COUNT(w.id) AS totalWords,
               COUNT(CASE WHEN p.srsState > 0 THEN 1 END) AS startedWords,
               COUNT(CASE WHEN p.masteryLevel >= 3 THEN 1 END) AS masteredWords
        FROM words w
        LEFT JOIN user_word_progress p ON w.id = p.wordId
        GROUP BY w.cefrLevel
        """
    )
    fun observeCefrMasteryStats(): Flow<List<CefrStatProjection>>

    @Query("SELECT * FROM user_word_progress")
    suspend fun getAllProgress(): List<UserWordProgressEntity>
}

@Dao
interface ActivityDao {

    @Query("SELECT * FROM daily_activity ORDER BY epochDay DESC LIMIT :days")
    fun observeRecentActivity(days: Int = 35): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :epochDay")
    fun observeActivityForDay(epochDay: Long): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity WHERE epochDay = :epochDay")
    suspend fun getActivityForDay(epochDay: Long): DailyActivityEntity?

    @Query("SELECT * FROM daily_activity ORDER BY epochDay ASC")
    suspend fun getAllActivity(): List<DailyActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: DailyActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllActivity(activities: List<DailyActivityEntity>)
}
