package uz.sozlab.vocab.feature.lists

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import uz.sozlab.vocab.core.data.audio.PronunciationPlayer
import uz.sozlab.vocab.core.data.local.PreferencesDataStore
import uz.sozlab.vocab.core.data.repository.VocabRepository
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.domain.model.Word
import javax.inject.Inject

data class DecksUiState(
    val curatedDecks: List<Deck> = emptyList(),
    val customDecks: List<Deck> = emptyList(),
    val bookmarkedCount: Int = 0,
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH
)

@HiltViewModel
class DecksViewModel @Inject constructor(
    private val vocabRepository: VocabRepository,
    preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    val uiState: StateFlow<DecksUiState> = combine(
        vocabRepository.observeDecks(),
        vocabRepository.observeBookmarkedCount(),
        preferencesDataStore.preferences
    ) { decks, bookmarkedCount, prefs ->
        DecksUiState(
            curatedDecks = decks.filter { !it.isCustom },
            customDecks = decks.filter { it.isCustom },
            bookmarkedCount = bookmarkedCount,
            uiLanguage = prefs.uiLanguage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DecksUiState())

    fun createCustomDeck(title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            vocabRepository.createCustomDeck(title, description)
        }
    }

    fun deleteCustomDeck(deckId: Long) {
        viewModelScope.launch {
            vocabRepository.deleteCustomDeck(deckId)
        }
    }

    fun createCustomWord(
        english: String,
        uzbekLatin: String,
        partOfSpeech: PartOfSpeech,
        cefrLevel: CefrLevel,
        definitionEn: String,
        exampleEn: String,
        exampleUz: String,
        targetDeckId: Long?
    ) {
        if (english.isBlank() || uzbekLatin.isBlank()) return
        viewModelScope.launch {
            vocabRepository.createCustomWord(
                english = english,
                uzbekLatin = uzbekLatin,
                partOfSpeech = partOfSpeech,
                cefrLevel = cefrLevel,
                definitionEn = definitionEn,
                exampleEn = exampleEn,
                exampleUz = exampleUz,
                targetDeckId = targetDeckId
            )
        }
    }
}

data class DeckDetailUiState(
    val deck: Deck? = null,
    val words: List<Word> = emptyList(),
    val selectedWord: Word? = null,
    val customDecks: List<Deck> = emptyList(),
    val selectedWordDeckIds: Set<Long> = emptySet(),
    val uiLanguage: AppLanguage = AppLanguage.ENGLISH,
    val ttsAccent: TtsAccent = TtsAccent.US
)

@HiltViewModel
class DeckDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val vocabRepository: VocabRepository,
    preferencesDataStore: PreferencesDataStore,
    private val pronunciationPlayer: PronunciationPlayer
) : ViewModel() {

    val deckId: Long = savedStateHandle.get<Long>("deckId") ?: -1L
    private val selectedWordIdFlow = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<DeckDetailUiState> = combine(
        vocabRepository.observeDecks(),
        vocabRepository.observeWordsInDeck(deckId),
        selectedWordIdFlow,
        preferencesDataStore.preferences
    ) { decks, words, selectedId, prefs ->
        val deck = decks.firstOrNull { it.id == deckId }
        val selectedWord = words.firstOrNull { it.id == selectedId }
        DeckDetailUiState(
            deck = deck,
            words = words,
            selectedWord = selectedWord,
            customDecks = decks.filter { it.isCustom },
            uiLanguage = prefs.uiLanguage,
            ttsAccent = prefs.ttsAccent
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DeckDetailUiState())

    fun selectWord(wordId: Long?) {
        selectedWordIdFlow.value = wordId
    }

    fun toggleBookmark(wordId: Long) {
        viewModelScope.launch { vocabRepository.toggleBookmark(wordId) }
    }

    fun toggleDeckMembership(targetDeckId: Long, wordId: Long, currentlyInDeck: Boolean) {
        viewModelScope.launch { vocabRepository.toggleWordInDeck(targetDeckId, wordId, currentlyInDeck) }
    }

    fun speak(text: String, slow: Boolean = false) {
        pronunciationPlayer.speak(
            text = text,
            accent = uiState.value.ttsAccent,
            speed = if (slow) 0.72f else 1.0f
        )
    }

    fun createWordInThisDeck(
        english: String,
        uzbekLatin: String,
        partOfSpeech: PartOfSpeech,
        cefrLevel: CefrLevel,
        exampleEn: String
    ) {
        if (english.isBlank() || uzbekLatin.isBlank()) return
        viewModelScope.launch {
            vocabRepository.createCustomWord(
                english = english,
                uzbekLatin = uzbekLatin,
                partOfSpeech = partOfSpeech,
                cefrLevel = cefrLevel,
                definitionEn = "",
                exampleEn = exampleEn,
                exampleUz = "",
                targetDeckId = deckId
            )
        }
    }
}
