package uz.sozlab.vocab.feature.quiz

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
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.usecase.QuizGenerator
import uz.sozlab.vocab.core.domain.usecase.QuizMode
import uz.sozlab.vocab.core.domain.usecase.QuizQuestion
import javax.inject.Inject

data class MatchingState(
    val leftWords: List<Word> = emptyList(),
    val rightWords: List<Word> = emptyList(),
    val selectedLeftId: Long? = null,
    val selectedRightId: Long? = null,
    val matchedIds: Set<Long> = emptySet(),
    val errorPair: Pair<Long, Long>? = null
)

data class QuizUiState(
    val isLoading: Boolean = true,
    val mode: QuizMode = QuizMode.MULTIPLE_CHOICE,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val typingInput: String = "",
    val revealedHintLength: Int = 0,
    val answerSubmitted: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
    val matchingState: MatchingState = MatchingState(),
    val results: List<Pair<Word, Boolean>> = emptyList(),
    val xpEarned: Int = 0,
    val isFinished: Boolean = false,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val ttsAccent: TtsAccent = TtsAccent.US
) {
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)
}

@HiltViewModel
class QuizViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val vocabRepository: VocabRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val quizGenerator: QuizGenerator,
    private val pronunciationPlayer: PronunciationPlayer
) : ViewModel() {

    private val modeName: String = savedStateHandle.get<String>("modeName") ?: QuizMode.MULTIPLE_CHOICE.name
    private val deckIdArg: Long = savedStateHandle.get<Long>("deckId") ?: -1L
    private val targetDeckId: Long? = deckIdArg.takeIf { it > 0L || it == VocabRepository.WEAK_WORDS_DECK_ID }

    private val quizMode: QuizMode = QuizMode.entries.firstOrNull { it.name == modeName } ?: QuizMode.MULTIPLE_CHOICE

    private val _uiState = MutableStateFlow(QuizUiState(mode = quizMode))
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    init {
        startQuiz()
    }

    fun startQuiz() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    typingInput = "",
                    revealedHintLength = 0,
                    answerSubmitted = false,
                    lastAnswerCorrect = null,
                    results = emptyList(),
                    xpEarned = 0,
                    isFinished = false
                )
            }
            val prefs = preferencesDataStore.preferences.first()
            val (targets, pool) = vocabRepository.getQuizWordsAndPool(
                deckId = targetDeckId,
                count = if (quizMode == QuizMode.CONTEXT_CLOZE) 40 else 10,
                requireExamples = quizMode == QuizMode.CONTEXT_CLOZE
            )
            val generated = quizGenerator.generateQuestions(
                mode = quizMode,
                targetWords = targets,
                distractorPool = pool,
                count = 8
            )
            val initialMatching = setupMatchingIfNeeded(generated.firstOrNull())
            _uiState.update {
                it.copy(
                    isLoading = false,
                    questions = generated,
                    matchingState = initialMatching,
                    isFinished = generated.isEmpty(),
                    uiLanguage = prefs.uiLanguage,
                    ttsAccent = prefs.ttsAccent
                )
            }
            if (generated.firstOrNull() is QuizQuestion.Listening) {
                playCurrentListeningWord()
            }
        }
    }

    fun playCurrentListeningWord(slow: Boolean = false) {
        val word = _uiState.value.currentQuestion?.targetWord ?: return
        pronunciationPlayer.speak(
            text = word.english,
            accent = _uiState.value.ttsAccent,
            speed = if (slow) 0.72f else 1.0f
        )
    }

    fun selectOption(optionIndex: Int) {
        val state = _uiState.value
        if (state.answerSubmitted) return
        val question = state.currentQuestion ?: return
        val isCorrect = when (question) {
            is QuizQuestion.MultipleChoice -> optionIndex == question.correctIndex
            is QuizQuestion.Listening -> optionIndex == question.correctIndex
            is QuizQuestion.ContextCloze -> optionIndex == question.correctIndex
            else -> false
        }
        val gain = if (isCorrect) 8 else 2
        _uiState.update {
            it.copy(
                selectedOptionIndex = optionIndex,
                answerSubmitted = true,
                lastAnswerCorrect = isCorrect,
                results = it.results + (question.targetWord to isCorrect),
                xpEarned = it.xpEarned + gain
            )
        }
    }

    fun updateTypingInput(value: String) {
        if (_uiState.value.answerSubmitted) return
        _uiState.update { it.copy(typingInput = value) }
    }

    fun revealHint() {
        val question = _uiState.value.currentQuestion as? QuizQuestion.Typing ?: return
        val nextLen = (_uiState.value.revealedHintLength + 1).coerceAtMost(question.expectedAnswer.length)
        _uiState.update {
            it.copy(
                revealedHintLength = nextLen,
                typingInput = question.expectedAnswer.take(nextLen)
            )
        }
    }

    fun submitTypingAnswer() {
        val state = _uiState.value
        if (state.answerSubmitted) return
        val question = state.currentQuestion as? QuizQuestion.Typing ?: return
        val correct = quizGenerator.isTypingAnswerCorrect(state.typingInput, question.expectedAnswer)
        val gain = if (correct) 10 else 2
        _uiState.update {
            it.copy(
                answerSubmitted = true,
                lastAnswerCorrect = correct,
                results = it.results + (question.targetWord to correct),
                xpEarned = it.xpEarned + gain
            )
        }
    }

    fun selectMatchingLeft(wordId: Long) {
        val m = _uiState.value.matchingState
        if (m.matchedIds.contains(wordId)) return
        val updated = m.copy(selectedLeftId = wordId, errorPair = null)
        _uiState.update { it.copy(matchingState = updated) }
        tryResolveMatching(updated)
    }

    fun selectMatchingRight(wordId: Long) {
        val m = _uiState.value.matchingState
        if (m.matchedIds.contains(wordId)) return
        val updated = m.copy(selectedRightId = wordId, errorPair = null)
        _uiState.update { it.copy(matchingState = updated) }
        tryResolveMatching(updated)
    }

    private fun tryResolveMatching(m: MatchingState) {
        val left = m.selectedLeftId ?: return
        val right = m.selectedRightId ?: return
        val round = _uiState.value.currentQuestion as? QuizQuestion.MatchingRound ?: return

        if (left == right) {
            val newMatched = m.matchedIds + left
            val allMatched = newMatched.size >= round.pairs.size
            val matchedWord = round.pairs.first { it.id == left }
            _uiState.update { state ->
                state.copy(
                    matchingState = m.copy(
                        selectedLeftId = null,
                        selectedRightId = null,
                        matchedIds = newMatched,
                        errorPair = null
                    ),
                    answerSubmitted = allMatched,
                    lastAnswerCorrect = if (allMatched) true else state.lastAnswerCorrect,
                    results = state.results + (matchedWord to true),
                    xpEarned = state.xpEarned + 5
                )
            }
        } else {
            _uiState.update { state ->
                state.copy(
                    matchingState = m.copy(
                        selectedLeftId = null,
                        selectedRightId = null,
                        errorPair = left to right
                    )
                )
            }
        }
    }

    fun nextQuestion() {
        val state = _uiState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            finishQuiz()
        } else {
            val nextQ = state.questions[nextIdx]
            _uiState.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    typingInput = "",
                    revealedHintLength = 0,
                    answerSubmitted = false,
                    lastAnswerCorrect = null,
                    matchingState = setupMatchingIfNeeded(nextQ)
                )
            }
            if (nextQ is QuizQuestion.Listening) {
                playCurrentListeningWord()
            }
        }
    }

    private fun finishQuiz() {
        val state = _uiState.value
        viewModelScope.launch {
            val mapped = state.results.map { it.first.id to it.second }
            vocabRepository.recordQuizSession(mapped, state.xpEarned)
            _uiState.update { it.copy(isFinished = true) }
        }
    }

    private fun setupMatchingIfNeeded(question: QuizQuestion?): MatchingState {
        if (question !is QuizQuestion.MatchingRound) return MatchingState()
        return MatchingState(
            leftWords = question.pairs.shuffled(),
            rightWords = question.pairs.shuffled()
        )
    }
}
