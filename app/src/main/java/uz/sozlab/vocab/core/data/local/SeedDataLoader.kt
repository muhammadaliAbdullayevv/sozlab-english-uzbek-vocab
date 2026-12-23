package uz.sozlab.vocab.core.data.local

import android.content.Context
import androidx.room.withTransaction
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uz.sozlab.vocab.core.common.IoDispatcher
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.DeckWordCrossRef
import uz.sozlab.vocab.core.data.local.entity.WordEntity
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class SeedPayload(
    val version: Int = 1,
    val decks: List<SeedDeck>,
    val words: List<SeedWord>
)

@Serializable
data class SeedDeck(
    val id: Long,
    val titleEn: String,
    val titleUz: String,
    val descriptionEn: String,
    val descriptionUz: String,
    val category: String,
    val cefrLevel: String? = null,
    val iconKey: String,
    val sortOrder: Int
)

@Serializable
data class SeedWord(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val uzbekCyrillic: String = "",
    val ipaUs: String,
    val ipaUk: String,
    val partOfSpeech: String,
    val cefrLevel: String,
    val frequencyRank: Int,
    val definitionEn: String,
    val definitionUz: String,
    val exampleEn: String,
    val exampleUz: String,
    val deckIds: List<Long>
)

@Singleton
class SeedDataLoader @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: SozLabDatabase,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            withContext(ioDispatcher) {
                val deckDao = database.deckDao()
                val wordDao = database.wordDao()
                if (deckDao.countSeededDecks() > 0 && wordDao.countWords() > 0) {
                    seeded = true
                    return@withContext
                }

                val rawJson = context.assets.open("vocab_seed_v1.json")
                    .bufferedReader()
                    .use { it.readText() }
                val payload = json.decodeFromString<SeedPayload>(rawJson)

                database.withTransaction {
                    val deckEntities = payload.decks.map {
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
                    val wordEntities = payload.words.map {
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
                    val crossRefs = payload.words.flatMap { word ->
                        word.deckIds.map { deckId ->
                            DeckWordCrossRef(deckId = deckId, wordId = word.id)
                        }
                    }
                    deckDao.insertDecks(deckEntities)
                    wordDao.insertWords(wordEntities)
                    deckDao.insertDeckWordCrossRefs(crossRefs)
                }
                seeded = true
            }
        }
    }
}
