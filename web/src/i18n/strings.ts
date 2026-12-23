import { AppLanguage } from '../types/vocab';

export interface UiStrings {
  isUzbek: boolean;
  navSearch: string;
  navPractice: string;
  navDecks: string;
  navProgress: string;
  todayGoal: string;
  dayStreak: string;
  reviewDueCards: string;
  learnNewWords: string;
  quickQuiz: string;
  dueNow: string;
  allCaughtUp: string;
  recommendedDecks: string;
  searchPlaceholder: string;
  allFilter: string;
  bookmarkedFilter: string;
  definitionLabel: string;
  exampleLabel: string;
  addToList: string;
  slowAudio: string;
  listenNormal: string;
  curatedDecksTab: string;
  myListsTab: string;
  newList: string;
  addCustomWord: string;
  wordsCount: string;
  masteredLabel: string;
  flipHint: string;
  again: string;
  hard: string;
  good: string;
  easy: string;
  sessionComplete: string;
  settingsTitle: string;
  interfaceLanguage: string;
  targetCefrLevel: string;
  dailyGoalLabel: string;
  ttsAccentLabel: string;
  reminderLabel: string;
  themeLabel: string;
  backupRestoreLabel: string;
  exportBackup: string;
  importBackup: string;
  serverSyncLabel: string;
  syncNow: string;
  syncingNow: string;
}

export function getUiStrings(lang: AppLanguage): UiStrings {
  const isUzbek = lang === AppLanguage.UZBEK;
  return {
    isUzbek,
    navSearch: isUzbek ? 'Qidiruv' : 'Search',
    navPractice: isUzbek ? 'Mashq' : 'Practice',
    navDecks: isUzbek ? "To'plamlar" : 'Decks',
    navProgress: isUzbek ? 'Natija' : 'Progress',

    todayGoal: isUzbek ? 'Bugungi maqsad' : "Today's Goal",
    dayStreak: isUzbek ? 'kunlik seriya' : 'day streak',
    reviewDueCards: isUzbek ? 'Takrorlashni boshlash' : 'Review Due Cards',
    learnNewWords: isUzbek ? 'Kartochkalar (FSRS)' : 'Flashcards (FSRS)',
    quickQuiz: isUzbek ? 'Testlar' : 'Quizzes',
    dueNow: isUzbek ? 'takrorlash kutilmoqda' : 'due for review',
    allCaughtUp: isUzbek
      ? "Hammasi bajarildi! Yangi so'zlar o'rganing"
      : 'All caught up! Learn new words',
    recommendedDecks: isUzbek ? "Tavsiya etilgan to'plamlar" : 'Recommended Decks',

    searchPlaceholder: isUzbek
      ? "Inglizcha yoki o'zbekcha qidiring..."
      : 'Search English or Uzbek...',
    allFilter: isUzbek ? 'Barchasi' : 'All',
    bookmarkedFilter: isUzbek ? 'Saqlanganlar' : 'Bookmarked',
    definitionLabel: isUzbek ? "Ta'rif" : 'Definition',
    exampleLabel: isUzbek ? 'Misol' : 'Example',
    addToList: isUzbek ? "Ro'yxatga qo'shish" : 'Add to List',
    slowAudio: isUzbek ? 'Sekin (0.75x)' : 'Slow (0.75x)',
    listenNormal: isUzbek ? 'Tinglash' : 'Listen',

    curatedDecksTab: isUzbek ? "Asosiy to'plamlar" : 'Curated Decks',
    myListsTab: isUzbek ? "Mening ro'yxatlarim" : 'My Lists',
    newList: isUzbek ? "Yangi ro'yxat" : 'New List',
    addCustomWord: isUzbek ? "So'z qo'shish" : 'Add Word',
    wordsCount: isUzbek ? "so'z" : 'words',
    masteredLabel: isUzbek ? "o'zlashtirildi" : 'mastered',

    flipHint: isUzbek
      ? "Tarjimani ko'rish uchun bosing"
      : 'Tap card to reveal translation',
    again: isUzbek ? 'Qayta' : 'Again',
    hard: isUzbek ? 'Qiyin' : 'Hard',
    good: isUzbek ? 'Yaxshi' : 'Good',
    easy: isUzbek ? 'Oson' : 'Easy',
    sessionComplete: isUzbek ? "Mashg'ulot yakunlandi!" : 'Session Complete!',

    settingsTitle: isUzbek ? 'Sozlamalar' : 'Settings',
    interfaceLanguage: isUzbek ? 'Ilova tili' : 'App Language',
    targetCefrLevel: isUzbek ? 'Maqsad daraja' : 'Target Level',
    dailyGoalLabel: isUzbek ? 'Kunlik XP maqsadi' : 'Daily XP Goal',
    ttsAccentLabel: isUzbek ? 'Talaffuz aksenti' : 'Pronunciation Accent',
    reminderLabel: isUzbek ? 'Kunlik eslatma' : 'Daily Reminder',
    themeLabel: isUzbek ? 'Mavzu' : 'Theme',
    backupRestoreLabel: isUzbek ? 'Zaxira nusxa (JSON)' : 'Backup & Restore (JSON)',
    exportBackup: isUzbek ? 'Eksport qilish' : 'Export Backup',
    importBackup: isUzbek ? 'Tiklash (Import)' : 'Restore Backup',
    serverSyncLabel: isUzbek
      ? "PostgreSQL lug'at sinxronizatsiyasi"
      : 'Vocabulary Server Sync (PostgreSQL)',
    syncNow: isUzbek ? 'Serverdan yuklash' : 'Sync Now',
    syncingNow: isUzbek ? 'Yuklanmoqda...' : 'Syncing...',
  };
}
