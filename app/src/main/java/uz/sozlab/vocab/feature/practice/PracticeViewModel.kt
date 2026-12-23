package uz.sozlab.vocab.feature.practice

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
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.UserPreferences
import uz.sozlab.vocab.core.domain.usecase.StreakSummary
import javax.inject.Inject

data class PracticeUiState(
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val streak: StreakSummary = StreakSummary(0, 0, 0, 0, 0, false),
    val dailyGoalXp: Int = 50,
    val dueCount: Int = 0,
    val weakWordsCount: Int = 0,
    val masteredCount: Int = 0,
    val recommendedDecks: List<Deck> = emptyList()
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    vocabRepository: VocabRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<PracticeUiState> = combine(
        preferencesDataStore.preferences,
        vocabRepository.observeStreakSummary(),
        vocabRepository.observeDueCount(),
        vocabRepository.observeWeakWordsCount(),
        vocabRepository.observeDecks()
    ) { prefs: UserPreferences,
        streak: StreakSummary,
        due: Int,
        weakCount: Int,
        decks: List<Deck> ->
        val sortedDecks = decks
            .filter { !it.isCustom }
            .sortedByDescending { it.cefrLevel == prefs.targetLevel }
            .take(4)

        PracticeUiState(
            uiLanguage = prefs.uiLanguage,
            streak = streak,
            dailyGoalXp = prefs.dailyGoalXp,
            dueCount = due,
            weakWordsCount = weakCount,
            masteredCount = 0,
            recommendedDecks = sortedDecks
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PracticeUiState())
}
