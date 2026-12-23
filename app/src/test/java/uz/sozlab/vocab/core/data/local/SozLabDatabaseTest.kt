package uz.sozlab.vocab.core.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.DeckWordCrossRef
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity
import uz.sozlab.vocab.core.data.local.entity.WordEntity

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SozLabDatabaseTest {

    private lateinit var database: SozLabDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, SozLabDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun dictionarySearch_findsBothEnglishAndUzbekWords() = runTest {
        val deckDao = database.deckDao()
        val wordDao = database.wordDao()
        val progressDao = database.progressDao()

        deckDao.insertDeck(DeckEntity(id = 1, titleEn = "A1", titleUz = "A1"))
        wordDao.insertWords(
            listOf(
                WordEntity(
                    id = 1,
                    english = "book",
                    uzbekLatin = "kitob",
                    partOfSpeech = "NOUN",
                    cefrLevel = "A1",
                    frequencyRank = 1
                ),
                WordEntity(
                    id = 2,
                    english = "learn",
                    uzbekLatin = "o'rganmoq",
                    partOfSpeech = "VERB",
                    cefrLevel = "A1",
                    frequencyRank = 2
                )
            )
        )
        deckDao.insertDeckWordCrossRef(DeckWordCrossRef(1, 1))
        deckDao.insertDeckWordCrossRef(DeckWordCrossRef(1, 2))
        progressDao.upsertProgress(UserWordProgressEntity(wordId = 1, isBookmarked = true, masteryLevel = 3))

        val enResults = wordDao.observeDictionaryWords("book", null, null, false).first()
        assertEquals(1, enResults.size)
        assertEquals("kitob", enResults.first().word.uzbekLatin)

        val uzResults = wordDao.observeDictionaryWords("o'rgan", null, null, false).first()
        assertEquals(1, uzResults.size)
        assertEquals("learn", uzResults.first().word.english)

        val bookmarked = wordDao.observeDictionaryWords("", null, null, bookmarkedOnly = true).first()
        assertEquals(1, bookmarked.size)
        assertEquals("book", bookmarked.first().word.english)

        val ftsResults = wordDao.searchFts("book*")
        assertTrue(ftsResults.any { it.word.id == 1L })

        val decks = deckDao.observeDecksWithStats(System.currentTimeMillis()).first()
        assertEquals(1, decks.size)
        assertEquals(2, decks.first().wordCount)
        assertEquals(1, decks.first().masteredCount)

        // Upserting synced words from server must preserve user_word_progress
        wordDao.upsertWords(
            listOf(
                WordEntity(
                    id = 1,
                    english = "book",
                    uzbekLatin = "kitob, asar",
                    partOfSpeech = "NOUN",
                    cefrLevel = "A1",
                    frequencyRank = 1
                )
            )
        )
        val afterUpsert = wordDao.getWordById(1)!!
        assertEquals("kitob, asar", afterUpsert.word.uzbekLatin)
        assertEquals(true, afterUpsert.progress?.isBookmarked)
        assertEquals(3, afterUpsert.progress?.masteryLevel)
    }

    @Test
    fun prepackagedDatabase_loadsCleanlyWithAll12kWords() = runTest {
        val candidates = listOf(
            File("src/main/assets/database/sozlab_prepackaged.db"),
            File("app/src/main/assets/database/sozlab_prepackaged.db")
        )
        val assetDb = candidates.firstOrNull { it.exists() }
        assertTrue("Prepackaged DB asset missing", assetDb != null)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val verifyName = "prepackaged_verify_${System.nanoTime()}.db"
        val prepackagedDb = Room.databaseBuilder(
            context,
            SozLabDatabase::class.java,
            verifyName
        )
            .createFromFile(assetDb!!)
            .allowMainThreadQueries()
            .build()

        try {
            val wordCount = prepackagedDb.wordDao().countWords()
            val deckCount = prepackagedDb.deckDao().countSeededDecks()
            val firstPage = prepackagedDb.wordDao().observeDictionarySummaries(
                query = "",
                cefrLevel = null,
                partOfSpeech = null,
                bookmarkedOnly = false,
                limit = 400
            ).first()
            val ftsHits = prepackagedDb.wordDao().searchFts("ability*", 10)

            assertTrue("Expected >= 12000 words, got $wordCount", wordCount >= 12_000)
            assertTrue("Expected >= 9 decks, got $deckCount", deckCount >= 9)
            assertEquals(400, firstPage.size)
            assertTrue("Expected FTS match for ability*", ftsHits.isNotEmpty())
        } finally {
            prepackagedDb.close()
            context.deleteDatabase(verifyName)
        }
    }
}
