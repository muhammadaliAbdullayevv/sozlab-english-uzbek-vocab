export enum CefrLevel {
  A1 = 'A1',
  A2 = 'A2',
  B1 = 'B1',
  B2 = 'B2',
  C1 = 'C1',
}

export const CEFR_ORDER: CefrLevel[] = [
  CefrLevel.A1,
  CefrLevel.A2,
  CefrLevel.B1,
  CefrLevel.B2,
  CefrLevel.C1,
];

export enum PartOfSpeech {
  NOUN = 'NOUN',
  VERB = 'VERB',
  ADJECTIVE = 'ADJECTIVE',
  ADVERB = 'ADVERB',
  PHRASE = 'PHRASE',
  PREPOSITION = 'PREPOSITION',
  CONJUNCTION = 'CONJUNCTION',
}

export const POS_LABELS: Record<PartOfSpeech, { en: string; uz: string }> = {
  [PartOfSpeech.NOUN]: { en: 'noun', uz: 'ot' },
  [PartOfSpeech.VERB]: { en: 'verb', uz: "fe'l" },
  [PartOfSpeech.ADJECTIVE]: { en: 'adjective', uz: 'sifat' },
  [PartOfSpeech.ADVERB]: { en: 'adverb', uz: 'ravish' },
  [PartOfSpeech.PHRASE]: { en: 'phrase', uz: 'ibora' },
  [PartOfSpeech.PREPOSITION]: { en: 'preposition', uz: 'predlog' },
  [PartOfSpeech.CONJUNCTION]: { en: 'conjunction', uz: "bog'lovchi" },
};

export enum SrsState {
  NEW = 0,
  LEARNING = 1,
  REVIEW = 2,
  RELEARNING = 3,
}

export enum StudyRating {
  AGAIN = 1,
  HARD = 2,
  GOOD = 3,
  EASY = 4,
}

export enum AppLanguage {
  ENGLISH = 'en',
  UZBEK = 'uz',
}

export enum TtsAccent {
  US = 'en-US',
  UK = 'en-GB',
}

export enum ThemeMode {
  SYSTEM = 'system',
  LIGHT = 'light',
  DARK = 'dark',
}

export enum QuizMode {
  MULTIPLE_CHOICE = 'MULTIPLE_CHOICE',
  TYPING = 'TYPING',
  MATCHING = 'MATCHING',
  LISTENING = 'LISTENING',
}

export enum QuizDirection {
  EN_TO_UZ = 'EN_TO_UZ',
  UZ_TO_EN = 'UZ_TO_EN',
}

export interface WordProgress {
  wordId: number;
  srsState: SrsState;
  stability: number;
  difficulty: number;
  reps: number;
  lapses: number;
  dueAtEpochMs: number;
  lastReviewedAtEpochMs: number;
  isBookmarked: boolean;
  masteryLevel: number;
}

export interface Word {
  id: number;
  english: string;
  uzbekLatin: string;
  uzbekCyrillic: string;
  ipaUs: string;
  ipaUk: string;
  partOfSpeech: PartOfSpeech;
  cefrLevel: CefrLevel;
  frequencyRank: number;
  definitionEn: string;
  definitionUz: string;
  exampleEn: string;
  exampleUz: string;
  isUserCreated: boolean;
  progress?: WordProgress;
}

export interface Deck {
  id: number;
  titleEn: string;
  titleUz: string;
  descriptionEn: string;
  descriptionUz: string;
  category: string;
  cefrLevel: CefrLevel | null;
  iconKey: string;
  isCustom: boolean;
  sortOrder: number;
  wordCount: number;
  masteredCount: number;
  dueCount: number;
}

export interface DailyActivity {
  epochDay: number;
  wordsReviewed: number;
  newWordsLearned: number;
  xpEarned: number;
  quizCorrect: number;
  quizTotal: number;
}

export interface CefrMasteryStat {
  level: CefrLevel;
  totalWords: number;
  startedWords: number;
  masteredWords: number;
}

export interface UserPreferences {
  onboardingCompleted: boolean;
  uiLanguage: AppLanguage;
  targetLevel: CefrLevel;
  dailyGoalXp: number;
  dailyNewWordsLimit: number;
  ttsAccent: TtsAccent;
  ttsSpeed: number;
  reminderEnabled: boolean;
  reminderHour: number;
  reminderMinute: number;
  themeMode: ThemeMode;
  streakFreezeCount: number;
  lastStreakFreezeEpochDay: number;
}

export interface SeedPayload {
  version: number;
  decks: Array<{
    id: number;
    titleEn: string;
    titleUz: string;
    descriptionEn: string;
    descriptionUz: string;
    category: string;
    cefrLevel?: string | null;
    iconKey: string;
    sortOrder: number;
  }>;
  words: Array<{
    id: number;
    english: string;
    uzbekLatin: string;
    uzbekCyrillic?: string;
    ipaUs: string;
    ipaUk: string;
    partOfSpeech: string;
    cefrLevel: string;
    frequencyRank: number;
    definitionEn: string;
    definitionUz: string;
    exampleEn: string;
    exampleUz: string;
    deckIds: number[];
  }>;
}

export interface BackupPayload {
  formatVersion: number;
  exportedAtEpochMs: number;
  progress: Array<{
    wordId: number;
    srsState: number;
    stability: number;
    difficulty: number;
    reps: number;
    lapses: number;
    dueAtEpochMs: number;
    lastReviewedAtEpochMs: number;
    isBookmarked: boolean;
    masteryLevel: number;
  }>;
  dailyActivity: DailyActivity[];
  customWords: Array<{
    id: number;
    english: string;
    uzbekLatin: string;
    partOfSpeech: string;
    cefrLevel: string;
    definitionEn: string;
    exampleEn: string;
    exampleUz: string;
  }>;
  customDecks: Array<{
    id: number;
    titleEn: string;
    descriptionEn: string;
  }>;
  customDeckRefs: Array<{
    deckId: number;
    wordId: number;
  }>;
  preferences: {
    uiLanguage: string;
    targetLevel: string;
    dailyGoalXp: number;
    dailyNewWordsLimit: number;
    ttsAccent: string;
    ttsSpeed: number;
    reminderEnabled: boolean;
    reminderHour: number;
    reminderMinute: number;
    themeMode: string;
  };
}

export function parseCefrLevel(value: string | undefined | null): CefrLevel {
  const upper = (value ?? '').toUpperCase();
  if (Object.values(CefrLevel).includes(upper as CefrLevel)) {
    return upper as CefrLevel;
  }
  return CefrLevel.A1;
}

export function parsePartOfSpeech(value: string | undefined | null): PartOfSpeech {
  const upper = (value ?? '').toUpperCase();
  if (Object.values(PartOfSpeech).includes(upper as PartOfSpeech)) {
    return upper as PartOfSpeech;
  }
  return PartOfSpeech.NOUN;
}

export function parseSrsState(code: number): SrsState {
  if (code >= 0 && code <= 3) return code as SrsState;
  return SrsState.NEW;
}

export function getTodayEpochDay(): number {
  const now = new Date();
  const utc = Date.UTC(now.getFullYear(), now.getMonth(), now.getDate());
  return Math.floor(utc / 86_400_000);
}
