package uz.sozlab.vocab.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrMasteryStat
import uz.sozlab.vocab.core.domain.model.DailyActivity
import uz.sozlab.vocab.core.domain.usecase.StreakSummary
import java.time.LocalDate
import javax.inject.Inject

data class DayBarPoint(
    val epochDay: Long,
    val dayLabel: String,
    val xp: Int
)

data class StatsUiState(
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val streak: StreakSummary = StreakSummary(0, 0, 0, 0, 0, false),
    val dailyGoalXp: Int = 50,
    val masteredCount: Int = 0,
    val startedCount: Int = 0,
    val last7Days: List<DayBarPoint> = emptyList(),
    val cefrStats: List<CefrMasteryStat> = emptyList()
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    vocabRepository: VocabRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        preferencesDataStore.preferences,
        vocabRepository.observeStreakSummary(),
        vocabRepository.observeMasteredCount(),
        vocabRepository.observeStartedCount(),
        vocabRepository.observeRecentActivity(7),
        vocabRepository.observeCefrStats()
    ) { values ->
        val prefs = values[0] as uz.sozlab.vocab.core.domain.model.UserPreferences
        val streak = values[1] as StreakSummary
        val mastered = values[2] as Int
        val started = values[3] as Int
        @Suppress("UNCHECKED_CAST")
        val recent = values[4] as List<DailyActivity>
        @Suppress("UNCHECKED_CAST")
        val cefr = values[5] as List<CefrMasteryStat>

        val byDay = recent.associateBy { it.epochDay }
        val today = LocalDate.now()
        val points = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val epochDay = date.toEpochDay()
            DayBarPoint(
                epochDay = epochDay,
                dayLabel = date.dayOfWeek.name.take(2),
                xp = byDay[epochDay]?.xpEarned ?: 0
            )
        }

        StatsUiState(
            uiLanguage = prefs.uiLanguage,
            streak = streak,
            dailyGoalXp = prefs.dailyGoalXp,
            masteredCount = mastered,
            startedCount = started,
            last7Days = points,
            cefrStats = cefr
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}
