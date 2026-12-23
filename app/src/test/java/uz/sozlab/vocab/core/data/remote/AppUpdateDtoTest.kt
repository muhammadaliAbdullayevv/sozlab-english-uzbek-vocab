package uz.sozlab.vocab.core.data.remote

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun appVersionDto_decodesAndDetectsNewerVersion() {
        val raw = """
            {
              "latestVersionCode": 2,
              "latestVersionName": "1.1.0",
              "minSupportedVersionCode": 1,
              "forceUpdate": false,
              "apkUrl": "https://sozlab.mabdullayev.dev/api/v1/app/download",
              "releaseNotesEn": "New UI and voice search",
              "releaseNotesUz": "Yangi dizayn va ovozli qidiruv"
            }
        """.trimIndent()

        val dto = json.decodeFromString<RemoteAppVersionDto>(raw)
        assertEquals(2, dto.latestVersionCode)
        assertEquals("1.1.0", dto.latestVersionName)
        assertTrue(dto.latestVersionCode > 1)
        assertFalse(dto.forceUpdate)
    }
}
