package uz.sozlab.vocab.core.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import uz.sozlab.vocab.BuildConfig
import uz.sozlab.vocab.core.common.IoDispatcher
import uz.sozlab.vocab.core.data.remote.RemoteAppVersionDto
import uz.sozlab.vocab.core.data.remote.SozLabApiClient
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

data class AppUpdateState(
    val availableUpdate: RemoteAppVersionDto? = null,
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val errorMessage: String? = null,
    val needsInstallPermission: Boolean = false
)

@Singleton
class AppUpdateManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiClient: SozLabApiClient,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {
    private val _state = MutableStateFlow(AppUpdateState())
    val state: StateFlow<AppUpdateState> = _state.asStateFlow()

    private var dismissedVersionCode: Int = -1

    suspend fun checkForUpdate(manualCheck: Boolean = false): Result<Boolean> {
        _state.update { it.copy(isChecking = true, errorMessage = null) }
        return apiClient.fetchAppVersion().map { remote ->
            val hasNewer = remote.latestVersionCode > BuildConfig.VERSION_CODE
            val forced = remote.forceUpdate || BuildConfig.VERSION_CODE < remote.minSupportedVersionCode
            val shouldShow = hasNewer && (manualCheck || forced || dismissedVersionCode != remote.latestVersionCode)
            _state.update {
                it.copy(
                    isChecking = false,
                    availableUpdate = if (shouldShow) remote.copy(forceUpdate = forced) else null,
                    errorMessage = null
                )
            }
            hasNewer
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isChecking = false,
                    errorMessage = if (manualCheck) (err.message ?: "Update check failed") else null
                )
            }
        }
    }

    fun dismissUpdate() {
        val current = _state.value.availableUpdate ?: return
        if (current.forceUpdate) return
        dismissedVersionCode = current.latestVersionCode
        _state.update { it.copy(availableUpdate = null, errorMessage = null, needsInstallPermission = false) }
    }

    suspend fun downloadAndInstallUpdate() {
        val update = _state.value.availableUpdate ?: return
        if (update.apkUrl.isBlank()) {
            _state.update { it.copy(errorMessage = "Download URL unavailable") }
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            _state.update { it.copy(needsInstallPermission = true) }
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(permIntent)
            return
        }

        _state.update { it.copy(isDownloading = true, downloadProgress = 0f, errorMessage = null, needsInstallPermission = false) }

        val downloadResult = withContext(ioDispatcher) {
            runCatching {
                val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(updatesDir, "sozlab-update.apk")
                val conn = (URL(update.apkUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 15_000
                    readTimeout = 60_000
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) error("HTTP $code")
                    val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: -1L
                    conn.inputStream.use { input ->
                        apkFile.outputStream().use { output ->
                            val buffer = ByteArray(8 * 1024)
                            var downloaded = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (totalBytes > 0) {
                                    _state.update {
                                        it.copy(downloadProgress = (downloaded.toFloat() / totalBytes).coerceIn(0f, 1f))
                                    }
                                }
                            }
                        }
                    }
                    apkFile
                } finally {
                    conn.disconnect()
                }
            }
        }

        downloadResult.onSuccess { apkFile ->
            _state.update { it.copy(isDownloading = false, downloadProgress = 1f) }
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isDownloading = false,
                    errorMessage = err.message ?: "Download failed"
                )
            }
        }
    }
}
