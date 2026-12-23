package uz.sozlab.vocab.core.data.remote

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import uz.sozlab.vocab.core.common.IoDispatcher
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class RemoteHealthDto(
    val status: String,
    val database: String = "postgresql",
    val datasetVersion: Int = 1,
    val wordsCount: Int = 0,
    val decksCount: Int = 0
)

@Serializable
data class RemoteDeckDto(
    val id: Long,
    val titleEn: String,
    val titleUz: String,
    val descriptionEn: String = "",
    val descriptionUz: String = "",
    val category: String = "GENERAL",
    val cefrLevel: String? = null,
    val iconKey: String = "book",
    val sortOrder: Int = 0,
    val wordCount: Int = 0
)

@Serializable
data class RemoteWordDto(
    val id: Long,
    val english: String,
    val uzbekLatin: String,
    val uzbekCyrillic: String = "",
    val ipaUs: String = "",
    val ipaUk: String = "",
    val partOfSpeech: String,
    val cefrLevel: String,
    val frequencyRank: Int = 99999,
    val definitionEn: String = "",
    val definitionUz: String = "",
    val exampleEn: String = "",
    val exampleUz: String = "",
    val deckIds: List<Long> = emptyList()
)

@Serializable
data class RemoteWordsPageDto(
    val datasetVersion: Int = 1,
    val total: Int = 0,
    val offset: Int = 0,
    val limit: Int = 0,
    val items: List<RemoteWordDto> = emptyList()
)

@Serializable
data class RemoteAppVersionDto(
    val latestVersionCode: Int = 1,
    val latestVersionName: String = "1.0.0",
    val minSupportedVersionCode: Int = 1,
    val forceUpdate: Boolean = false,
    val apkUrl: String = "",
    val releaseNotesEn: String = "",
    val releaseNotesUz: String = ""
)

@Singleton
class SozLabApiClient @Inject constructor(
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val json = Json { ignoreUnknownKeys = true }

    companion object {
        const val BASE_URL = "https://sozlab.mabdullayev.dev"
    }

    suspend fun fetchHealth(): Result<RemoteHealthDto> = getJson("$BASE_URL/api/v1/health")

    suspend fun fetchAppVersion(): Result<RemoteAppVersionDto> = getJson("$BASE_URL/api/v1/app/version")

    suspend fun fetchDecks(): Result<List<RemoteDeckDto>> = getJson("$BASE_URL/api/v1/decks")

    suspend fun fetchWordsPage(limit: Int = 2000, offset: Int = 0): Result<RemoteWordsPageDto> =
        getJson("$BASE_URL/api/v1/words/export?limit=$limit&offset=$offset")

    suspend fun searchWords(
        query: String,
        cefr: String? = null,
        pos: String? = null,
        limit: Int = 50
    ): Result<RemoteWordsPageDto> {
        val encodedQ = URLEncoder.encode(query, "UTF-8")
        val params = buildList {
            add("q=$encodedQ")
            if (!cefr.isNullOrBlank()) add("cefr=${URLEncoder.encode(cefr, "UTF-8")}")
            if (!pos.isNullOrBlank()) add("pos=${URLEncoder.encode(pos, "UTF-8")}")
            add("limit=$limit")
        }.joinToString("&")
        return getJson("$BASE_URL/api/v1/words/search?$params")
    }

    private suspend inline fun <reified T> getJson(urlString: String): Result<T> =
        withContext(ioDispatcher) {
            runCatching {
                val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 20_000
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        val err = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                        error("HTTP $code: $err")
                    }
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    json.decodeFromString<T>(body)
                } finally {
                    connection.disconnect()
                }
            }
        }
}
