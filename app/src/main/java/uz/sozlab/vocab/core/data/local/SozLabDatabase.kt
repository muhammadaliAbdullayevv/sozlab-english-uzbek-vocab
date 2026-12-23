package uz.sozlab.vocab.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import uz.sozlab.vocab.core.data.local.dao.ActivityDao
import uz.sozlab.vocab.core.data.local.dao.DeckDao
import uz.sozlab.vocab.core.data.local.dao.ProgressDao
import uz.sozlab.vocab.core.data.local.dao.WordDao
import uz.sozlab.vocab.core.data.local.entity.DailyActivityEntity
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.DeckWordCrossRef
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity
import uz.sozlab.vocab.core.data.local.entity.WordEntity
import uz.sozlab.vocab.core.data.local.entity.WordFtsEntity

@Database(
    entities = [
        WordEntity::class,
        WordFtsEntity::class,
        DeckEntity::class,
        DeckWordCrossRef::class,
        UserWordProgressEntity::class,
        DailyActivityEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SozLabDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun deckDao(): DeckDao
    abstract fun progressDao(): ProgressDao
    abstract fun activityDao(): ActivityDao
}
