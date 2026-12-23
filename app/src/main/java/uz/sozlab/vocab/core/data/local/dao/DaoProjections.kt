package uz.sozlab.vocab.core.data.local.dao

import androidx.room.Embedded
import androidx.room.Relation
import uz.sozlab.vocab.core.data.local.entity.DeckEntity
import uz.sozlab.vocab.core.data.local.entity.UserWordProgressEntity
import uz.sozlab.vocab.core.data.local.entity.WordEntity

data class WordWithProgress(
    @Embedded val word: WordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "wordId"
    )
    val progress: UserWordProgressEntity?
)

data class DeckWithStats(
    @Embedded val deck: DeckEntity,
    val wordCount: Int,
    val masteredCount: Int,
    val dueCount: Int
)

data class CefrStatProjection(
    val cefrLevel: String,
    val totalWords: Int,
    val startedWords: Int,
    val masteredWords: Int
)
