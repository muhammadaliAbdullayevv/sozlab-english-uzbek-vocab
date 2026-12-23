package uz.sozlab.vocab.core.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.Word
import kotlin.random.Random

class QuizGeneratorTest {

    private val generator = QuizGenerator()

    private val sampleWords = listOf(
        Word(1, "book", "kitob", "", "/bʊk/", "/bʊk/", PartOfSpeech.NOUN, CefrLevel.A1, 1, "", "", "", ""),
        Word(2, "water", "suv", "", "/ˈwɔːtər/", "/ˈwɔːtə/", PartOfSpeech.NOUN, CefrLevel.A1, 2, "", "", "", ""),
        Word(3, "friend", "do'st", "", "/frend/", "/frend/", PartOfSpeech.NOUN, CefrLevel.A1, 3, "", "", "", ""),
        Word(4, "school", "maktab", "", "/skuːl/", "/skuːl/", PartOfSpeech.NOUN, CefrLevel.A1, 4, "", "", "", ""),
        Word(5, "learn", "o'rganmoq", "", "/lɜːrn/", "/lɜːn/", PartOfSpeech.VERB, CefrLevel.A1, 5, "", "", "", ""),
        Word(6, "speak", "gapirmoq", "", "/spiːk/", "/spiːk/", PartOfSpeech.VERB, CefrLevel.A1, 6, "", "", "", "")
    )

    @Test
    fun multipleChoice_generatesFourUniqueOptionsWithValidCorrectIndex() {
        val questions = generator.generateQuestions(
            mode = QuizMode.MULTIPLE_CHOICE,
            targetWords = sampleWords,
            distractorPool = sampleWords,
            count = 5,
            random = Random(42)
        )
        assertEquals(5, questions.size)
        questions.forEach { q ->
            val mc = q as QuizQuestion.MultipleChoice
            assertEquals(4, mc.options.size)
            assertEquals(4, mc.options.distinct().size)
            assertTrue(mc.correctIndex in 0..3)
        }
    }

    @Test
    fun typingAnswer_normalizesUzbekApostrophesAndMinorTypos() {
        assertTrue(generator.isTypingAnswerCorrect("o‘rganmoq", "o'rganmoq"))
        assertTrue(generator.isTypingAnswerCorrect("  DOʻST ", "do'st"))
        assertTrue(generator.isTypingAnswerCorrect("imkoniyat", "imkoniyat"))
        assertTrue(generator.isTypingAnswerCorrect("imkonyat", "imkoniyat")) // 1 typo on >=6 chars
        assertFalse(generator.isTypingAnswerCorrect("kitab", "suv"))
    }

    @Test
    fun matchingMode_groupsWordsIntoRounds() {
        val questions = generator.generateQuestions(
            mode = QuizMode.MATCHING,
            targetWords = sampleWords,
            distractorPool = sampleWords,
            random = Random(7)
        )
        assertTrue(questions.isNotEmpty())
        val first = questions.first() as QuizQuestion.MatchingRound
        assertTrue(first.pairs.size in 3..5)
    }

    @Test
    fun listeningMode_createsQuestionsWithFourOptions() {
        val questions = generator.generateQuestions(
            mode = QuizMode.LISTENING,
            targetWords = sampleWords,
            distractorPool = sampleWords,
            count = 4,
            random = Random(9)
        )
        assertEquals(4, questions.size)
        questions.forEach { q ->
            val listening = q as QuizQuestion.Listening
            assertEquals(4, listening.options.size)
            assertTrue(listening.correctIndex in 0..3)
        }
    }

    @Test
    fun contextCloze_blanksTargetWordAndCreatesValidOptions() {
        val exampleWords = listOf(
            Word(1, "book", "kitob", "", "/bʊk/", "/bʊk/", PartOfSpeech.NOUN, CefrLevel.A1, 1, "", "", "I bought a new book yesterday.", "Kecha yangi kitob sotib oldim."),
            Word(2, "water", "suv", "", "/ˈwɔːtər/", "/ˈwɔːtə/", PartOfSpeech.NOUN, CefrLevel.A1, 2, "", "", "Drink enough water every day.", "Har kuni yetarli suv iching."),
            Word(3, "friend", "do'st", "", "/frend/", "/frend/", PartOfSpeech.NOUN, CefrLevel.A1, 3, "", "", "My friend lives in Tashkent.", "Do'stim Toshkentda yashaydi."),
            Word(4, "school", "maktab", "", "/skuːl/", "/skuːl/", PartOfSpeech.NOUN, CefrLevel.A1, 4, "", "", "She walks to school each morning.", "U har tong maktabga piyoda boradi.")
        )
        val questions = generator.generateQuestions(
            mode = QuizMode.CONTEXT_CLOZE,
            targetWords = exampleWords,
            distractorPool = exampleWords,
            count = 4,
            random = Random(11)
        )
        assertEquals(4, questions.size)
        questions.forEach { q ->
            val cloze = q as QuizQuestion.ContextCloze
            assertTrue("Expected _____ in ${cloze.blankedSentence}", cloze.blankedSentence.contains("_____"))
            assertEquals(4, cloze.options.size)
            assertEquals(cloze.targetWord.english, cloze.options[cloze.correctIndex])
        }
    }
}
