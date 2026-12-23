package uz.sozlab.vocab.core.ui.components

import uz.sozlab.vocab.core.domain.model.AppLanguage

data class UiStrings(
    val isUzbek: Boolean
) {
    val navSearch: String get() = if (isUzbek) "Qidiruv" else "Search"
    val navPractice: String get() = if (isUzbek) "Mashq" else "Practice"
    val navDecks: String get() = if (isUzbek) "To'plamlar" else "Decks"
    val navProgress: String get() = if (isUzbek) "Natija" else "Progress"

    val todayGoal: String get() = if (isUzbek) "Bugungi maqsad" else "Today's Goal"
    val dayStreak: String get() = if (isUzbek) "kunlik seriya" else "day streak"
    val reviewDueCards: String get() = if (isUzbek) "Takrorlashni boshlash" else "Review Due Cards"
    val learnNewWords: String get() = if (isUzbek) "Kartochkalar (FSRS)" else "Flashcards (FSRS)"
    val quickQuiz: String get() = if (isUzbek) "Testlar" else "Quizzes"
    val dueNow: String get() = if (isUzbek) "takrorlash kutilmoqda" else "due for review"
    val allCaughtUp: String get() = if (isUzbek) "Hammasi bajarildi! Yangi so'zlar o'rganing" else "All caught up! Learn new words"
    val recommendedDecks: String get() = if (isUzbek) "Tavsiya etilgan to'plamlar" else "Recommended Decks"

    val searchPlaceholder: String get() = if (isUzbek) "Inglizcha yoki o'zbekcha qidiring..." else "Search English or Uzbek..."
    val allFilter: String get() = if (isUzbek) "Barchasi" else "All"
    val bookmarkedFilter: String get() = if (isUzbek) "Saqlanganlar" else "Bookmarked"
    val definitionLabel: String get() = if (isUzbek) "Ta'rif" else "Definition"
    val exampleLabel: String get() = if (isUzbek) "Misol" else "Example"
    val addToList: String get() = if (isUzbek) "Ro'yxatga qo'shish" else "Add to List"
    val slowAudio: String get() = if (isUzbek) "Sekin (0.75x)" else "Slow (0.75x)"
    val listenNormal: String get() = if (isUzbek) "Tinglash" else "Listen"

    val curatedDecksTab: String get() = if (isUzbek) "Asosiy to'plamlar" else "Curated Decks"
    val myListsTab: String get() = if (isUzbek) "Mening ro'yxatlarim" else "My Lists"
    val newList: String get() = if (isUzbek) "Yangi ro'yxat" else "New List"
    val addCustomWord: String get() = if (isUzbek) "So'z qo'shish" else "Add Word"
    val wordsCount: String get() = if (isUzbek) "so'z" else "words"
    val masteredLabel: String get() = if (isUzbek) "o'zlashtirildi" else "mastered"

    val flipHint: String get() = if (isUzbek) "Tarjimani ko'rish uchun bosing" else "Tap card to reveal translation"
    val again: String get() = if (isUzbek) "Qayta" else "Again"
    val hard: String get() = if (isUzbek) "Qiyin" else "Hard"
    val good: String get() = if (isUzbek) "Yaxshi" else "Good"
    val easy: String get() = if (isUzbek) "Oson" else "Easy"
    val sessionComplete: String get() = if (isUzbek) "Mashg'ulot yakunlandi!" else "Session Complete!"

    val settingsTitle: String get() = if (isUzbek) "Sozlamalar" else "Settings"
    val interfaceLanguage: String get() = if (isUzbek) "Ilova tili" else "App Language"
    val targetCefrLevel: String get() = if (isUzbek) "Maqsad daraja" else "Target Level"
    val dailyGoalLabel: String get() = if (isUzbek) "Kunlik XP maqsadi" else "Daily XP Goal"
    val ttsAccentLabel: String get() = if (isUzbek) "Talaffuz aksenti" else "Pronunciation Accent"
    val reminderLabel: String get() = if (isUzbek) "Kunlik eslatma" else "Daily Reminder"
    val themeLabel: String get() = if (isUzbek) "Mavzu" else "Theme"
    val backupRestoreLabel: String get() = if (isUzbek) "Zaxira nusxa (JSON)" else "Backup & Restore (JSON)"
    val exportBackup: String get() = if (isUzbek) "Eksport qilish" else "Export Backup"
    val importBackup: String get() = if (isUzbek) "Tiklash (Import)" else "Restore Backup"
    val serverSyncLabel: String get() = if (isUzbek) "PostgreSQL lug'at sinxronizatsiyasi" else "Vocabulary Server Sync (PostgreSQL)"
    val syncNow: String get() = if (isUzbek) "Serverdan yuklash" else "Sync Now"
    val syncingNow: String get() = if (isUzbek) "Yuklanmoqda..." else "Syncing..."
}

fun AppLanguage.toUiStrings(): UiStrings = UiStrings(isUzbek = this == AppLanguage.UZBEK)
