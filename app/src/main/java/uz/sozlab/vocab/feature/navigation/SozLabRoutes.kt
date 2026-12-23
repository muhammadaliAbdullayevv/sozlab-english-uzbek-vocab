package uz.sozlab.vocab.feature.navigation

import kotlinx.serialization.Serializable
import uz.sozlab.vocab.core.domain.usecase.QuizMode

sealed interface SozLabRoute {
    @Serializable
    data object Onboarding : SozLabRoute

    @Serializable
    data object Home : SozLabRoute

    @Serializable
    data object Practice : SozLabRoute

    @Serializable
    data object Decks : SozLabRoute

    @Serializable
    data class DeckDetail(val deckId: Long) : SozLabRoute

    @Serializable
    data object Progress : SozLabRoute

    @Serializable
    data class Flashcards(val deckId: Long = -1L) : SozLabRoute

    @Serializable
    data class QuizSetup(val deckId: Long = -1L) : SozLabRoute

    @Serializable
    data class QuizSession(val modeName: String = QuizMode.MULTIPLE_CHOICE.name, val deckId: Long = -1L) : SozLabRoute

    @Serializable
    data object Settings : SozLabRoute
}
