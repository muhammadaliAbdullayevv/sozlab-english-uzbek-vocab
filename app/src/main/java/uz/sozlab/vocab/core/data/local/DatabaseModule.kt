package uz.sozlab.vocab.core.data.local

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import uz.sozlab.vocab.core.data.local.dao.ActivityDao
import uz.sozlab.vocab.core.data.local.dao.DeckDao
import uz.sozlab.vocab.core.data.local.dao.ProgressDao
import uz.sozlab.vocab.core.data.local.dao.WordDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSozLabDatabase(@ApplicationContext context: Context): SozLabDatabase =
        Room.databaseBuilder(
            context,
            SozLabDatabase::class.java,
            "sozlab_vocab.db"
        )
            .createFromAsset("database/sozlab_prepackaged.db")
            .build()

    @Provides
    fun provideWordDao(database: SozLabDatabase): WordDao = database.wordDao()

    @Provides
    fun provideDeckDao(database: SozLabDatabase): DeckDao = database.deckDao()

    @Provides
    fun provideProgressDao(database: SozLabDatabase): ProgressDao = database.progressDao()

    @Provides
    fun provideActivityDao(database: SozLabDatabase): ActivityDao = database.activityDao()
}
