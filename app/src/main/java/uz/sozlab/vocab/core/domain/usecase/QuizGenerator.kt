package uz.sozlab.vocab.core.domain.usecase

import uz.sozlab.vocab.core.domain.model.Word
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlin.random.Random

enum class QuizMode {
    MULTIPLE_CHOICE,
    TYPING,
    MATCHING,
    LISTENING,
    CONTEXT_CLOZE
}

enum class QuizDirection {
    EN_TO_UZ,
    UZ_TO_EN
}

sealed interface QuizQuestion {
    val targetWord: Word

    data class MultipleChoice(
        override val targetWord: Word,
        val direction: QuizDirection,
        val prompt: String,
        val subtitle: String,
        val options: List<String>,
        val correctIndex: Int
    ) : QuizQuestion

    data class Typing(
        override val targetWord: Word,
        val direction: QuizDirection,
        val prompt: String,
        val subtitle: String,
        val expectedAnswer: String
    ) : QuizQuestion

    data class Listening(
        override val targetWord: Word,
        val options: List<String>,
        val correctIndex: Int
    ) : QuizQuestion

    data class MatchingRound(
        override val targetWord: Word,
        val pairs: List<Word>
    ) : QuizQuestion

    data class ContextCloze(
        override val targetWord: Word,
        val blankedSentence: String,
        val sentenceUz: String,
        val options: List<String>,
        val correctIndex: Int
    ) : QuizQuestion
}

@Singleton
class QuizGenerator @Inject constructor() {

    fun generateQuestions(
        mode: QuizMode,
        targetWords: List<Word>,
        distractorPool: List<Word>,
        count: Int = 8,
        random: Random = Random.Default
    ): List<QuizQuestion> {
        if (targetWords.isEmpty()) return emptyList()
        val combinedPool = (targetWords + distractorPool).distinctBy { it.id }

        if (mode == QuizMode.MATCHING) {
            val shuffled = targetWords.shuffled(random)
            val chunks = shuffled.chunked(5).filter { it.size >= 3 }.take(3)
            if (chunks.isEmpty() && combinedPool.size >= 3) {
                val singleGroup = (shuffled + combinedPool.filterNot { w -> shuffled.any { it.id == w.id } })
                    .take(5)
                return listOf(QuizQuestion.MatchingRound(singleGroup.first(), singleGroup))
            }
            return chunks.map { group ->
                QuizQuestion.MatchingRound(targetWord = group.first(), pairs = group)
            }
        }

        if (mode == QuizMode.CONTEXT_CLOZE) {
            val clozeCandidates = combinedPool
                .filter { it.exampleEn.isNotBlank() && it.english.length >= 3 && !it.english.contains(' ') }
            val orderedTargets = (targetWords.filter { it.exampleEn.isNotBlank() && !it.english.contains(' ') } + clozeCandidates)
                .distinctBy { it.id }
            return orderedTargets
                .mapNotNull { buildContextCloze(it, combinedPool, random) }
                .take(count)
        }

        val selected = targetWords.shuffled(random).take(count)
        return selected.mapIndexed { index, word ->
            val direction = if (index % 2 == 0) QuizDirection.EN_TO_UZ else QuizDirection.UZ_TO_EN
            when (mode) {
                QuizMode.MULTIPLE_CHOICE -> buildMultipleChoice(word, direction, combinedPool, random)
                QuizMode.TYPING -> buildTyping(word, direction)
                QuizMode.LISTENING -> buildListening(word, combinedPool, random)
                QuizMode.MATCHING, QuizMode.CONTEXT_CLOZE -> error("Handled above")
            }
        }
    }

    private fun buildMultipleChoice(
        word: Word,
        direction: QuizDirection,
        pool: List<Word>,
        random: Random
    ): QuizQuestion.MultipleChoice {
        val correctText = if (direction == QuizDirection.EN_TO_UZ) word.uzbekLatin else word.english
        val distractors = pickDistractors(word, pool, 3, random).map {
            if (direction == QuizDirection.EN_TO_UZ) it.uzbekLatin else it.english
        }
        val allOptions = (distractors + correctText).distinct().shuffled(random)
        val correctIndex = allOptions.indexOf(correctText)
        return QuizQuestion.MultipleChoice(
            targetWord = word,
            direction = direction,
            prompt = if (direction == QuizDirection.EN_TO_UZ) word.english else word.uzbekLatin,
            subtitle = if (direction == QuizDirection.EN_TO_UZ) word.ipaUs else word.partOfSpeech.labelUz,
            options = allOptions,
            correctIndex = correctIndex
        )
    }

    private fun buildTyping(word: Word, direction: QuizDirection): QuizQuestion.Typing {
        return QuizQuestion.Typing(
            targetWord = word,
            direction = direction,
            prompt = if (direction == QuizDirection.EN_TO_UZ) word.english else word.uzbekLatin,
            subtitle = if (direction == QuizDirection.EN_TO_UZ) word.definitionEn else word.definitionUz,
            expectedAnswer = if (direction == QuizDirection.EN_TO_UZ) word.uzbekLatin else word.english
        )
    }

    private fun buildListening(
        word: Word,
        pool: List<Word>,
        random: Random
    ): QuizQuestion.Listening {
        val correctText = "${word.english} — ${word.uzbekLatin}"
        val distractors = pickDistractors(word, pool, 3, random).map {
            "${it.english} — ${it.uzbekLatin}"
        }
        val options = (distractors + correctText).distinct().shuffled(random)
        return QuizQuestion.Listening(
            targetWord = word,
            options = options,
            correctIndex = options.indexOf(correctText)
        )
    }

    private fun buildContextCloze(
        word: Word,
        pool: List<Word>,
        random: Random
    ): QuizQuestion.ContextCloze? {
        val rawSentence = word.exampleEn.trim()
        if (rawSentence.isBlank()) return null
        val pattern = Regex("\\b${Regex.escape(word.english.trim())}[a-z]{0,4}\\b", RegexOption.IGNORE_CASE)
        if (!pattern.containsMatchIn(rawSentence)) return null
        val blanked = pattern.replaceFirst(rawSentence, "_____")
        val correctText = word.english
        val distractors = pickDistractors(word, pool, 3, random).map { it.english }
        val options = (distractors + correctText).distinct().shuffled(random)
        if (options.size < 2) return null
        return QuizQuestion.ContextCloze(
            targetWord = word,
            blankedSentence = blanked,
            sentenceUz = word.exampleUz,
            options = options,
            correctIndex = options.indexOf(correctText)
        )
    }

    private fun pickDistractors(
        target: Word,
        pool: List<Word>,
        count: Int,
        random: Random
    ): List<Word> {
        val candidates = pool.filter {
            it.id != target.id &&
                !it.uzbekLatin.equals(target.uzbekLatin, ignoreCase = true) &&
                !it.english.equals(target.english, ignoreCase = true)
        }
        val samePosAndCefr = candidates.filter {
            it.partOfSpeech == target.partOfSpeech && it.cefrLevel == target.cefrLevel
        }.shuffled(random)
        val samePos = candidates.filter {
            it.partOfSpeech == target.partOfSpeech && it.cefrLevel != target.cefrLevel
        }.shuffled(random)
        val others = candidates.filter {
            it.partOfSpeech != target.partOfSpeech
        }.shuffled(random)

        return (samePosAndCefr + samePos + others).distinctBy { it.id }.take(count)
    }

    fun isTypingAnswerCorrect(input: String, expected: String): Boolean {
        val normInput = normalizeAnswer(input)
        val normExpected = normalizeAnswer(expected)
        if (normInput.isEmpty() || normExpected.isEmpty()) return false
        if (normInput == normExpected) return true
        // Allow at most 1 character typo for longer words (>= 6 chars)
        return normExpected.length >= 6 && levenshtein(normInput, normExpected) <= 1
    }

    fun normalizeAnswer(raw: String): String {
        return raw.trim()
            .lowercase()
            .replace('ʻ', '\'')
            .replace('‘', '\'')
            .replace('’', '\'')
            .replace('`', '\'')
            .replace(Regex("\\s+"), " ")
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return dp[b.length]
    }
}
