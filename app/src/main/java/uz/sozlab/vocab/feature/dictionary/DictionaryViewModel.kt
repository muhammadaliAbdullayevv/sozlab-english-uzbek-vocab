package uz.sozlab.vocab.feature.dictionary

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.sozlab.vocab.core.data.audio.PronunciationPlayer
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.SyncStatus
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.UserPreferences
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.usecase.StreakSummary
import java.time.LocalDate
import javax.inject.Inject

@Immutable
data class DictionaryUiState(
    val query: String = "",
    val selectedCefr: CefrLevel? = null,
    val selectedPos: PartOfSpeech? = null,
    val bookmarkedOnly: Boolean = false,
    val words: List<Word> = emptyList(),
    val totalWordCount: Int = 0,
    val syncStatus: SyncStatus = SyncStatus(),
    val wordOfTheDay: Word? = null,
    val selectedWord: Word? = null,
    val customDecks: List<Deck> = emptyList(),
    val selectedWordDeckIds: Set<Long> = emptySet(),
    val currentStreakDays: Int = 0,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val ttsAccent: TtsAccent = TtsAccent.US
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val vocabRepository: VocabRepository,
    preferencesDataStore: PreferencesDataStore,
    private val pronunciationPlayer: PronunciationPlayer
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val cefrFlow = MutableStateFlow<CefrLevel?>(null)
    private val posFlow = MutableStateFlow<PartOfSpeech?>(null)
    private val bookmarkedFlow = MutableStateFlow(false)
    private val selectedWordIdFlow = MutableStateFlow<Long?>(null)

    private val wordsFlow = combine(
        queryFlow.debounce { if (it.isBlank()) 0L else 120L },
        cefrFlow,
        posFlow,
        bookmarkedFlow
    ) { q, c, p, b ->
        FilterParams(q, c, p, b)
    }.distinctUntilChanged()
        .flatMapLatest { params ->
            vocabRepository.observeDictionary(
                query = params.query,
                cefrLevel = params.cefr,
                partOfSpeech = params.pos,
                bookmarkedOnly = params.bookmarkedOnly
            )
        }.distinctUntilChanged()

    private val allWordsForWotdFlow = vocabRepository.observeDictionary("", null, null, false)

    private val selectedWordFlow = selectedWordIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(null) else vocabRepository.observeWord(id)
    }

    private val selectedWordDeckIdsFlow = selectedWordIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else vocabRepository.observeDeckIdsForWord(id)
    }

    private val filterStateFlow = combine(queryFlow, cefrFlow, posFlow, bookmarkedFlow) { q, c, p, b ->
        FilterParams(q, c, p, b)
    }

    val uiState: StateFlow<DictionaryUiState> = combine(
        filterStateFlow,
        wordsFlow,
        allWordsForWotdFlow,
        selectedWordFlow,
        vocabRepository.observeDecks(),
        selectedWordDeckIdsFlow,
        vocabRepository.observeStreakSummary(),
        preferencesDataStore.preferences,
        vocabRepository.observeTotalWordCount(),
        vocabRepository.syncStatus
    ) { values ->
        val filters = values[0] as FilterParams
        @Suppress("UNCHECKED_CAST")
        val words = values[1] as List<Word>
        @Suppress("UNCHECKED_CAST")
        val allWords = values[2] as List<Word>
        val selectedWord = values[3] as Word?
        @Suppress("UNCHECKED_CAST")
        val decks = values[4] as List<Deck>
        @Suppress("UNCHECKED_CAST")
        val wordDeckIds = values[5] as List<Long>
        val streak = values[6] as StreakSummary
        val prefs = values[7] as UserPreferences
        val totalWordCount = values[8] as Int
        val syncStatus = values[9] as SyncStatus

        val wotd = if (allWords.isNotEmpty()) {
            val idx = ((LocalDate.now().toEpochDay() % allWords.size) + allWords.size) % allWords.size
            allWords[idx.toInt()]
        } else null

        DictionaryUiState(
            query = filters.query,
            selectedCefr = filters.cefr,
            selectedPos = filters.pos,
            bookmarkedOnly = filters.bookmarkedOnly,
            words = words,
            totalWordCount = totalWordCount,
            syncStatus = syncStatus,
            wordOfTheDay = wotd,
            selectedWord = selectedWord,
            customDecks = decks.filter { it.isCustom },
            selectedWordDeckIds = wordDeckIds.toSet(),
            currentStreakDays = streak.currentStreakDays,
            uiLanguage = prefs.uiLanguage,
            ttsAccent = prefs.ttsAccent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DictionaryUiState())

    fun retrySync() {
        viewModelScope.launch {
            vocabRepository.syncFromServer()
        }
    }

    fun onQueryChange(newQuery: String) {
        queryFlow.value = newQuery
    }

    fun toggleCefrFilter(level: CefrLevel?) {
        cefrFlow.value = if (cefrFlow.value == level) null else level
    }

    fun togglePosFilter(pos: PartOfSpeech?) {
        posFlow.value = if (posFlow.value == pos) null else pos
    }

    fun toggleBookmarkedOnly() {
        bookmarkedFlow.value = !bookmarkedFlow.value
    }

    fun setBookmarkedOnly(enabled: Boolean) {
        bookmarkedFlow.value = enabled
    }

    fun selectWord(wordId: Long?) {
        selectedWordIdFlow.value = wordId
    }

    fun toggleBookmark(wordId: Long) {
        viewModelScope.launch {
            vocabRepository.toggleBookmark(wordId)
        }
    }

    fun toggleDeckMembership(deckId: Long, wordId: Long, currentlyInDeck: Boolean) {
        viewModelScope.launch {
            vocabRepository.toggleWordInDeck(deckId, wordId, currentlyInDeck)
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        pronunciationPlayer.speak(
            text = text,
            accent = uiState.value.ttsAccent,
            speed = if (slow) 0.72f else 1.0f
        )
    }

    private data class FilterParams(
        val query: String,
        val cefr: CefrLevel?,
        val pos: PartOfSpeech?,
        val bookmarkedOnly: Boolean
    )
}
