package uz.sozlab.vocab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.sozlab.vocab.core.data.audio.PronunciationPlayer
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.data.update.AppUpdateManager
import uz.sozlab.vocab.core.data.update.AppUpdateState
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.UserPreferences
import uz.sozlab.vocab.core.notifications.ReminderScheduler
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    private val vocabRepository: VocabRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val pronunciationPlayer: PronunciationPlayer,
    private val reminderScheduler: ReminderScheduler,
    private val appUpdateManager: AppUpdateManager
) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = preferencesDataStore.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val updateState: StateFlow<AppUpdateState> = appUpdateManager.state

    init {
        viewModelScope.launch {
            vocabRepository.ensureInitialized()
            pronunciationPlayer.warmUp()
            val prefs = preferencesDataStore.preferences.first()
            val oneDayMs = 86_400_000L
            if (prefs.lastSyncEpochMs == 0L || System.currentTimeMillis() - prefs.lastSyncEpochMs > oneDayMs) {
                vocabRepository.syncFromServer()
            }
            appUpdateManager.checkForUpdate(manualCheck = false)
        }
    }

    fun dismissUpdate() {
        appUpdateManager.dismissUpdate()
    }

    fun installUpdate() {
        viewModelScope.launch {
            appUpdateManager.downloadAndInstallUpdate()
        }
    }

    fun completeOnboarding(
        uiLanguage: AppLanguage,
        targetLevel: CefrLevel,
        dailyGoalXp: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        viewModelScope.launch {
            preferencesDataStore.completeOnboarding(
                uiLanguage = uiLanguage,
                targetLevel = targetLevel,
                dailyGoalXp = dailyGoalXp,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute
            )
            reminderScheduler.updateSchedule(reminderEnabled, reminderHour, reminderMinute)
        }
    }
}
