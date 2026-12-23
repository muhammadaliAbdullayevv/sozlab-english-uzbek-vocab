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
import uz.sozlab.vocab.core.domain.model.WordListEntry
import javax.inject.Inject

@Immutable
data class DictionaryUiState(
    val query: String = "",
    val selectedCefr: CefrLevel? = null,
    val selectedPos: PartOfSpeech? = null,
    val bookmarkedOnly: Boolean = false,
    val words: List<WordListEntry> = emptyList(),
    val didYouMean: List<WordListEntry> = emptyList(),
    val currentLimit: Int = INITIAL_PAGE_LIMIT,
    val totalWordCount: Int = 0,
    val syncStatus: SyncStatus = SyncStatus(),
    val selectedWord: Word? = null,
    val customDecks: List<Deck> = emptyList(),
    val selectedWordDeckIds: Set<Long> = emptySet(),
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val ttsAccent: TtsAccent = TtsAccent.US
) {
    companion object {
        const val INITIAL_PAGE_LIMIT = 400
    }
}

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
    private val limitFlow = MutableStateFlow(DictionaryUiState.INITIAL_PAGE_LIMIT)
    private val selectedWordIdFlow = MutableStateFlow<Long?>(null)

    private val wordsFlow = combine(
        queryFlow.debounce { if (it.isBlank()) 0L else 120L },
        cefrFlow,
        posFlow,
        bookmarkedFlow,
        limitFlow
    ) { q, c, p, b, limit ->
        QueryWithLimit(q, c, p, b, limit)
    }.distinctUntilChanged()
        .flatMapLatest { params ->
            vocabRepository.observeDictionarySummaries(
                query = params.query,
                cefrLevel = params.cefr,
                partOfSpeech = params.pos,
                bookmarkedOnly = params.bookmarkedOnly,
                limit = params.limit
            )
        }.distinctUntilChanged()

    private val selectedWordFlow = selectedWordIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(null) else vocabRepository.observeWord(id)
    }

    private val selectedWordDeckIdsFlow = selectedWordIdFlow.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else vocabRepository.observeDeckIdsForWord(id)
    }

    private val filterStateFlow = combine(queryFlow, cefrFlow, posFlow, bookmarkedFlow, limitFlow) { q, c, p, b, l ->
        QueryWithLimit(q, c, p, b, l)
    }

    private val didYouMeanFlow = combine(
        wordsFlow,
        queryFlow.debounce { if (it.isBlank()) 0L else 140L },
        cefrFlow,
        bookmarkedFlow
    ) { words, q, cefr, bookmarked ->
        if (words.isEmpty() && !bookmarked && q.trim().length >= 3) {
            vocabRepository.findFuzzySuggestions(q, cefr)
        } else {
            emptyList()
        }
    }.distinctUntilChanged()

    val uiState: StateFlow<DictionaryUiState> = combine(
        filterStateFlow,
        wordsFlow,
        didYouMeanFlow,
        selectedWordFlow,
        vocabRepository.observeDecks(),
        selectedWordDeckIdsFlow,
        preferencesDataStore.preferences,
        vocabRepository.observeTotalWordCount(),
        vocabRepository.syncStatus
    ) { values ->
        val filters = values[0] as QueryWithLimit
        @Suppress("UNCHECKED_CAST")
        val words = values[1] as List<WordListEntry>
        @Suppress("UNCHECKED_CAST")
        val didYouMean = values[2] as List<WordListEntry>
        val selectedWord = values[3] as Word?
        @Suppress("UNCHECKED_CAST")
        val decks = values[4] as List<Deck>
        @Suppress("UNCHECKED_CAST")
        val wordDeckIds = values[5] as List<Long>
        val prefs = values[6] as UserPreferences
        val totalWordCount = values[7] as Int
        val syncStatus = values[8] as SyncStatus

        DictionaryUiState(
            query = filters.query,
            selectedCefr = filters.cefr,
            selectedPos = filters.pos,
            bookmarkedOnly = filters.bookmarkedOnly,
            words = words,
            didYouMean = didYouMean,
            currentLimit = filters.limit,
            totalWordCount = totalWordCount,
            syncStatus = syncStatus,
            selectedWord = selectedWord,
            customDecks = decks.filter { it.isCustom },
            selectedWordDeckIds = wordDeckIds.toSet(),
            uiLanguage = prefs.uiLanguage,
            ttsAccent = prefs.ttsAccent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DictionaryUiState())

    fun loadMoreIfNeeded() {
        val currentWordsCount = uiState.value.words.size
        val limit = limitFlow.value
        if (currentWordsCount >= limit && limit < 20_000) {
            limitFlow.value = (limit + 800).coerceAtMost(20_000)
        }
    }

    fun retrySync() {
        viewModelScope.launch {
            vocabRepository.syncFromServer()
        }
    }

    fun onQueryChange(newQuery: String) {
        if (queryFlow.value != newQuery) {
            limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
            queryFlow.value = newQuery
        }
    }

    fun toggleCefrFilter(level: CefrLevel?) {
        limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
        cefrFlow.value = if (cefrFlow.value == level) null else level
    }

    fun togglePosFilter(pos: PartOfSpeech?) {
        limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
        posFlow.value = if (posFlow.value == pos) null else pos
    }

    fun toggleBookmarkedOnly() {
        limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
        bookmarkedFlow.value = !bookmarkedFlow.value
    }

    fun setBookmarkedOnly(enabled: Boolean) {
        limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
        bookmarkedFlow.value = enabled
    }

    fun clearAllFilters() {
        limitFlow.value = DictionaryUiState.INITIAL_PAGE_LIMIT
        queryFlow.value = ""
        cefrFlow.value = null
        posFlow.value = null
        bookmarkedFlow.value = false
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

    private data class QueryWithLimit(
        val query: String,
        val cefr: CefrLevel?,
        val pos: PartOfSpeech?,
        val bookmarkedOnly: Boolean,
        val limit: Int
    )
}
