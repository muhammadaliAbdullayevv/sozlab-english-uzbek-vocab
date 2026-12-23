package uz.sozlab.vocab.core.data.local

import uz.sozlab.vocab.core.data.local.dao.CefrStatProjection
import uz.sozlab.vocab.core.data.local.dao.DeckWithStats
import uz.sozlab.vocab.core.data.local.dao.WordWithProgress
import uz.sozlab.vocab.core.data.local.entity.DailyActivityEntity
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity
import uz.sozlab.vocab.core.data.local.entity.WordEntity
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.CefrMasteryStat
import uz.sozlab.vocab.core.domain.model.DailyActivity
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.domain.model.SrsState
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.domain.model.WordProgress

fun WordEntity.toDomain(progress: UserWordProgressEntity? = null): Word = Word(
    id = id,
    english = english,
    uzbekLatin = uzbekLatin,
    uzbekCyrillic = uzbekCyrillic,
    ipaUs = ipaUs,
    ipaUk = ipaUk,
    partOfSpeech = PartOfSpeech.fromString(partOfSpeech),
    cefrLevel = CefrLevel.fromString(cefrLevel),
    frequencyRank = frequencyRank,
    definitionEn = definitionEn,
    definitionUz = definitionUz,
    exampleEn = exampleEn,
    exampleUz = exampleUz,
    isUserCreated = isUserCreated,
    progress = progress?.toDomain()
)

fun WordWithProgress.toDomain(): Word = word.toDomain(progress)

fun UserWordProgressEntity.toDomain(): WordProgress = WordProgress(
    wordId = wordId,
    srsState = SrsState.fromCode(srsState),
    stability = stability,
    difficulty = difficulty,
    reps = reps,
    lapses = lapses,
    dueAtEpochMs = dueAtEpochMs,
    lastReviewedAtEpochMs = lastReviewedAtEpochMs,
    isBookmarked = isBookmarked,
    masteryLevel = masteryLevel
)

fun WordProgress.toEntity(): UserWordProgressEntity = UserWordProgressEntity(
    wordId = wordId,
    srsState = srsState.code,
    stability = stability,
    difficulty = difficulty,
    reps = reps,
    lapses = lapses,
    dueAtEpochMs = dueAtEpochMs,
    lastReviewedAtEpochMs = lastReviewedAtEpochMs,
    isBookmarked = isBookmarked,
    masteryLevel = masteryLevel
)

fun DeckEntity.toDomain(
    wordCount: Int = 0,
    masteredCount: Int = 0,
    dueCount: Int = 0
): Deck = Deck(
    id = id,
    titleEn = titleEn,
    titleUz = titleUz,
    descriptionEn = descriptionEn,
    descriptionUz = descriptionUz,
    category = category,
    cefrLevel = cefrLevel?.let { CefrLevel.fromString(it) },
    iconKey = iconKey,
    isCustom = isCustom,
    sortOrder = sortOrder,
    wordCount = wordCount,
    masteredCount = masteredCount,
    dueCount = dueCount
)

fun DeckWithStats.toDomain(): Deck = deck.toDomain(
    wordCount = wordCount,
    masteredCount = masteredCount,
    dueCount = dueCount
)

fun DailyActivityEntity.toDomain(): DailyActivity = DailyActivity(
    epochDay = epochDay,
    wordsReviewed = wordsReviewed,
    newWordsLearned = newWordsLearned,
    xpEarned = xpEarned,
    quizCorrect = quizCorrect,
    quizTotal = quizTotal
)

fun CefrStatProjection.toDomain(): CefrMasteryStat = CefrMasteryStat(
    level = CefrLevel.fromString(cefrLevel),
    totalWords = totalWords,
    startedWords = startedWords,
    masteredWords = masteredWords
)
