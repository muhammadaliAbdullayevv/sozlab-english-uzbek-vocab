package uz.sozlab.vocab.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.BackupRepository
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.data.update.AppUpdateManager
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.ThemeMode
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.UserPreferences
import uz.sozlab.vocab.core.notifications.ReminderScheduler
import javax.inject.Inject

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val localWordCount: Int = 0,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesDataStore: PreferencesDataStore,
    private val vocabRepository: VocabRepository,
    private val backupRepository: BackupRepository,
    private val reminderScheduler: ReminderScheduler,
    private val appUpdateManager: AppUpdateManager
) : ViewModel() {

    private val isSyncingFlow = MutableStateFlow(false)
    private val statusMessageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesDataStore.preferences,
        vocabRepository.observeTotalWordCount(),
        isSyncingFlow,
        statusMessageFlow
    ) { prefs, wordCount, syncing, msg ->
        SettingsUiState(
            preferences = prefs,
            localWordCount = wordCount,
            isSyncing = syncing,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun checkForAppUpdate() {
        viewModelScope.launch {
            val isUz = uiState.value.preferences.uiLanguage == AppLanguage.UZBEK
            appUpdateManager.checkForUpdate(manualCheck = true)
                .onSuccess { hasNewer ->
                    if (!hasNewer) {
                        statusMessageFlow.value = if (isUz) {
                            "Sizda eng so'nggi versiya o'rnatilgan"
                        } else {
                            "You are using the latest version"
                        }
                    }
                }
                .onFailure { err ->
                    statusMessageFlow.value = if (isUz) {
                        "Yangilanishni tekshirib bo'lmadi: ${err.message}"
                    } else {
                        "Update check failed: ${err.message}"
                    }
                }
        }
    }

    fun syncFromServer() {
        if (isSyncingFlow.value) return
        viewModelScope.launch {
            isSyncingFlow.value = true
            val isUz = uiState.value.preferences.uiLanguage == AppLanguage.UZBEK
            vocabRepository.syncFromServer(force = true)
                .onSuccess { syncedCount ->
                    statusMessageFlow.value = if (isUz) {
                        "Serverdan $syncedCount ta so'z sinxronlandi"
                    } else {
                        "Synced $syncedCount words from PostgreSQL server"
                    }
                }
                .onFailure { err ->
                    statusMessageFlow.value = if (isUz) {
                        "Server bilan bog'lanib bo'lmadi: ${err.message}"
                    } else {
                        "Sync failed: ${err.message}"
                    }
                }
            isSyncingFlow.value = false
        }
    }

    fun setUiLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesDataStore.setUiLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesDataStore.setThemeMode(mode) }
    }

    fun setTargetLevel(level: CefrLevel) {
        viewModelScope.launch { preferencesDataStore.setTargetLevel(level) }
    }

    fun setDailyGoalXp(xp: Int) {
        viewModelScope.launch { preferencesDataStore.setDailyGoalXp(xp) }
    }

    fun setTtsAccent(accent: TtsAccent) {
        viewModelScope.launch { preferencesDataStore.setTtsAccent(accent) }
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesDataStore.setReminder(enabled, hour, minute)
            reminderScheduler.updateSchedule(enabled, hour, minute)
        }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val isUz = uiState.value.preferences.uiLanguage == AppLanguage.UZBEK
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    backupRepository.exportToStream(stream)
                } ?: error("Cannot open destination")
            }.onSuccess {
                statusMessageFlow.value = if (isUz) "Zaxira nusxa saqlandi" else "Backup exported successfully"
            }.onFailure {
                statusMessageFlow.value = if (isUz) "Eksportda xatolik: ${it.message}" else "Export failed: ${it.message}"
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val isUz = uiState.value.preferences.uiLanguage == AppLanguage.UZBEK
            val result = context.contentResolver.openInputStream(uri)?.use { stream ->
                backupRepository.importFromStream(stream)
            } ?: Result.failure(IllegalStateException("Cannot open file"))

            result.onSuccess { count ->
                statusMessageFlow.value = if (isUz) {
                    "Tiklandi ($count ta so'z progressi)"
                } else {
                    "Restored ($count word records)"
                }
            }.onFailure {
                statusMessageFlow.value = if (isUz) "Tiklashda xatolik: ${it.message}" else "Restore failed: ${it.message}"
            }
        }
    }
}
