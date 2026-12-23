package uz.sozlab.vocab.core.domain.model

enum class CefrLevel(val label: String, val sortOrder: Int) {
    A1("A1", 1),
    A2("A2", 2),
    B1("B1", 3),
    B2("B2", 4),
    C1("C1", 5);

    companion object {
        fun fromString(value: String): CefrLevel =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: A1
    }
}

enum class PartOfSpeech(val labelEn: String, val labelUz: String) {
    NOUN("noun", "ot"),
    VERB("verb", "fe'l"),
    ADJECTIVE("adjective", "sifat"),
    ADVERB("adverb", "ravish"),
    PHRASE("phrase", "ibora"),
    PREPOSITION("preposition", "predlog"),
    CONJUNCTION("conjunction", "bog'lovchi");

    companion object {
        fun fromString(value: String): PartOfSpeech =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NOUN
    }
}

enum class SrsState(val code: Int) {
    NEW(0),
    LEARNING(1),
    REVIEW(2),
    RELEARNING(3);

    companion object {
        fun fromCode(code: Int): SrsState =
            entries.firstOrNull { it.code == code } ?: NEW
    }
}

enum class StudyRating(val value: Int) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4)
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    UZBEK("uz");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class TtsAccent(val localeTag: String, val label: String) {
    US("en-US", "US"),
    UK("en-GB", "UK");

    companion object {
        fun fromTag(tag: String): TtsAccent =
            entries.firstOrNull { it.localeTag == tag } ?: US
    }
}

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromCode(code: String): ThemeMode =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}
