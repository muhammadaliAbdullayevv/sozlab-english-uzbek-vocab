package uz.sozlab.vocab.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.ThemeMode
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.UserPreferences
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sozlab_prefs")

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
        val TARGET_LEVEL = stringPreferencesKey("target_level")
        val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
        val DAILY_NEW_LIMIT = intPreferencesKey("daily_new_limit")
        val TTS_ACCENT = stringPreferencesKey("tts_accent")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val STREAK_FREEZE_COUNT = intPreferencesKey("streak_freeze_count")
        val LAST_FREEZE_DAY = longPreferencesKey("last_freeze_day")
        val SYNCED_DATASET_VERSION = intPreferencesKey("synced_dataset_version")
        val LAST_SYNC_EPOCH_MS = longPreferencesKey("last_sync_epoch_ms")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            uiLanguage = AppLanguage.fromCode(prefs[Keys.UI_LANGUAGE] ?: AppLanguage.ENGLISH.code),
            targetLevel = CefrLevel.fromString(prefs[Keys.TARGET_LEVEL] ?: CefrLevel.B1.name),
            dailyGoalXp = prefs[Keys.DAILY_GOAL_XP] ?: 50,
            dailyNewWordsLimit = prefs[Keys.DAILY_NEW_LIMIT] ?: 15,
            ttsAccent = TtsAccent.fromTag(prefs[Keys.TTS_ACCENT] ?: TtsAccent.US.localeTag),
            ttsSpeed = prefs[Keys.TTS_SPEED] ?: 1.0f,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            themeMode = ThemeMode.fromCode(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.code),
            streakFreezeCount = prefs[Keys.STREAK_FREEZE_COUNT] ?: 1,
            lastStreakFreezeEpochDay = prefs[Keys.LAST_FREEZE_DAY] ?: 0L,
            syncedDatasetVersion = prefs[Keys.SYNCED_DATASET_VERSION] ?: 1,
            lastSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH_MS] ?: 0L
        )
    }

    suspend fun completeOnboarding(
        uiLanguage: AppLanguage,
        targetLevel: CefrLevel,
        dailyGoalXp: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = true
            prefs[Keys.UI_LANGUAGE] = uiLanguage.code
            prefs[Keys.TARGET_LEVEL] = targetLevel.name
            prefs[Keys.DAILY_GOAL_XP] = dailyGoalXp
            prefs[Keys.REMINDER_ENABLED] = reminderEnabled
            prefs[Keys.REMINDER_HOUR] = reminderHour
            prefs[Keys.REMINDER_MINUTE] = reminderMinute
        }
    }

    suspend fun setUiLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.UI_LANGUAGE] = language.code }
    }

    suspend fun setTargetLevel(level: CefrLevel) {
        context.dataStore.edit { it[Keys.TARGET_LEVEL] = level.name }
    }

    suspend fun setDailyGoalXp(xp: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_XP] = xp }
    }

    suspend fun setDailyNewWordsLimit(limit: Int) {
        context.dataStore.edit { it[Keys.DAILY_NEW_LIMIT] = limit }
    }

    suspend fun setTtsAccent(accent: TtsAccent) {
        context.dataStore.edit { it[Keys.TTS_ACCENT] = accent.localeTag }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.TTS_SPEED] = speed }
    }

    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.code }
    }

    suspend fun setSyncMetadata(version: Int, epochMs: Long) {
        context.dataStore.edit {
            it[Keys.SYNCED_DATASET_VERSION] = version
            it[Keys.LAST_SYNC_EPOCH_MS] = epochMs
        }
    }

    suspend fun restorePreferences(prefsModel: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = prefsModel.onboardingCompleted
            prefs[Keys.UI_LANGUAGE] = prefsModel.uiLanguage.code
            prefs[Keys.TARGET_LEVEL] = prefsModel.targetLevel.name
            prefs[Keys.DAILY_GOAL_XP] = prefsModel.dailyGoalXp
            prefs[Keys.DAILY_NEW_LIMIT] = prefsModel.dailyNewWordsLimit
            prefs[Keys.TTS_ACCENT] = prefsModel.ttsAccent.localeTag
            prefs[Keys.TTS_SPEED] = prefsModel.ttsSpeed
            prefs[Keys.REMINDER_ENABLED] = prefsModel.reminderEnabled
            prefs[Keys.REMINDER_HOUR] = prefsModel.reminderHour
            prefs[Keys.REMINDER_MINUTE] = prefsModel.reminderMinute
            prefs[Keys.THEME_MODE] = prefsModel.themeMode.code
        }
    }
}
