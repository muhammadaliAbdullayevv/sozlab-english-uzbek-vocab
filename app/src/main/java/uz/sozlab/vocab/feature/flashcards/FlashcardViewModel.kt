package uz.sozlab.vocab.feature.flashcards

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.sozlab.vocab.core.data.audio.PronunciationPlayer
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.StudyRating
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.srs.FsrsScheduler
import javax.inject.Inject

data class FlashcardUiState(
    val isLoading: Boolean = true,
    val queue: List<Word> = emptyList(),
    val currentIndex: Int = 0,
    val isFlipped: Boolean = false,
    val intervalLabels: Map<StudyRating, String> = emptyMap(),
    val completedCount: Int = 0,
    val easyOrGoodCount: Int = 0,
    val xpEarned: Int = 0,
    val isFinished: Boolean = false,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val ttsAccent: TtsAccent = TtsAccent.US
) {
    val currentWord: Word? get() = queue.getOrNull(currentIndex)
}

@HiltViewModel
class FlashcardViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val vocabRepository: VocabRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val fsrsScheduler: FsrsScheduler,
    private val pronunciationPlayer: PronunciationPlayer
) : ViewModel() {

    private val deckIdArg: Long = savedStateHandle.get<Long>("deckId") ?: -1L
    private val targetDeckId: Long? = deckIdArg.takeIf { it > 0L || it == VocabRepository.WEAK_WORDS_DECK_ID }

    private val _uiState = MutableStateFlow(FlashcardUiState())
    val uiState: StateFlow<FlashcardUiState> = _uiState.asStateFlow()

    init {
        loadSession()
    }

    fun loadSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isFinished = false, currentIndex = 0, completedCount = 0, easyOrGoodCount = 0, xpEarned = 0, isFlipped = false) }
            val prefs = preferencesDataStore.preferences.first()
            val words = vocabRepository.getStudyQueue(deckId = targetDeckId, maxSessionSize = 15)
            val firstWord = words.firstOrNull()
            val labels = firstWord?.let { buildIntervalLabels(it, prefs.uiLanguage == AppLanguage.UZBEK) } ?: emptyMap()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    queue = words,
                    intervalLabels = labels,
                    isFinished = words.isEmpty(),
                    uiLanguage = prefs.uiLanguage,
                    ttsAccent = prefs.ttsAccent
                )
            }
        }
    }

    fun flipCard() {
        _uiState.update { it.copy(isFlipped = !it.isFlipped) }
    }

    fun speakCurrent(slow: Boolean = false) {
        val word = _uiState.value.currentWord ?: return
        pronunciationPlayer.speak(
            text = word.english,
            accent = _uiState.value.ttsAccent,
            speed = if (slow) 0.72f else 1.0f
        )
    }

    fun toggleBookmarkCurrent() {
        val word = _uiState.value.currentWord ?: return
        viewModelScope.launch {
            vocabRepository.toggleBookmark(word.id)
            _uiState.update { state ->
                val updatedQueue = state.queue.map { item ->
                    if (item.id == word.id) {
                        val currentProgress = item.progress ?: uz.sozlab.vocab.core.domain.model.WordProgress(wordId = item.id)
                        item.copy(progress = currentProgress.copy(isBookmarked = !currentProgress.isBookmarked))
                    } else item
                }
                state.copy(queue = updatedQueue)
            }
        }
    }

    fun submitRating(rating: StudyRating) {
        val state = _uiState.value
        val word = state.currentWord ?: return

        viewModelScope.launch {
            vocabRepository.recordFlashcardReview(word.id, rating)
            val xpGain = when (rating) {
                StudyRating.AGAIN -> 2
                StudyRating.HARD -> 4
                StudyRating.GOOD -> 6
                StudyRating.EASY -> 8
            }
            val nextIdx = state.currentIndex + 1
            val finished = nextIdx >= state.queue.size
            val nextWord = state.queue.getOrNull(nextIdx)
            val isUz = state.uiLanguage == AppLanguage.UZBEK
            val nextLabels = nextWord?.let { buildIntervalLabels(it, isUz) } ?: emptyMap()

            _uiState.update {
                it.copy(
                    currentIndex = nextIdx,
                    isFlipped = false,
                    intervalLabels = nextLabels,
                    completedCount = it.completedCount + 1,
                    easyOrGoodCount = it.easyOrGoodCount + if (rating == StudyRating.GOOD || rating == StudyRating.EASY) 1 else 0,
                    xpEarned = it.xpEarned + xpGain,
                    isFinished = finished
                )
            }
        }
    }

    private fun buildIntervalLabels(word: Word, isUzbek: Boolean): Map<StudyRating, String> {
        val previews = fsrsScheduler.previewIntervals(word.progress, word.id, System.currentTimeMillis())
        return previews.mapValues { (_, ms) -> fsrsScheduler.formatIntervalShort(ms, isUzbek) }
    }
}
