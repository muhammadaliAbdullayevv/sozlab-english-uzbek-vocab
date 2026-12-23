import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import seedJson from '../data/vocab_seed_v1.json';
import { scheduleReview } from '../domain/fsrs';
import { calculateStreak, StreakSummary } from '../domain/streakCalculator';
import { shuffleArray } from '../domain/quizGenerator';
import {
  AppLanguage,
  BackupPayload,
  CEFR_ORDER,
  CefrLevel,
  CefrMasteryStat,
  DailyActivity,
  Deck,
  getTodayEpochDay,
  parseCefrLevel,
  parsePartOfSpeech,
  parseSrsState,
  PartOfSpeech,
  SeedPayload,
  SrsState,
  StudyRating,
  ThemeMode,
  TtsAccent,
  UserPreferences,
  Word,
  WordProgress,
} from '../types/vocab';

const STORAGE_KEY = 'sozlab_vocab_state_v1';

interface StoredDeck {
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
}

interface StoredWord {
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
}

interface PersistedState {
  progressByWordId: Record<number, WordProgress>;
  activityByDay: Record<number, DailyActivity>;
  customWords: StoredWord[];
  customDecks: StoredDeck[];
  customDeckRefs: Array<{ deckId: number; wordId: number }>;
  preferences: UserPreferences;
}

const DEFAULT_PREFERENCES: UserPreferences = {
  onboardingCompleted: false,
  uiLanguage: AppLanguage.ENGLISH,
  targetLevel: CefrLevel.B1,
  dailyGoalXp: 50,
  dailyNewWordsLimit: 15,
  ttsAccent: TtsAccent.US,
  ttsSpeed: 1.0,
  reminderEnabled: false,
  reminderHour: 20,
  reminderMinute: 0,
  themeMode: ThemeMode.SYSTEM,
  streakFreezeCount: 1,
  lastStreakFreezeEpochDay: 0,
};

const SEED = seedJson as unknown as SeedPayload;

const SEED_DECKS: StoredDeck[] = SEED.decks.map((d) => ({
  id: d.id,
  titleEn: d.titleEn,
  titleUz: d.titleUz,
  descriptionEn: d.descriptionEn,
  descriptionUz: d.descriptionUz,
  category: d.category,
  cefrLevel: d.cefrLevel ? parseCefrLevel(d.cefrLevel) : null,
  iconKey: d.iconKey,
  isCustom: false,
  sortOrder: d.sortOrder,
}));

const SEED_WORDS: StoredWord[] = SEED.words.map((w) => ({
  id: w.id,
  english: w.english,
  uzbekLatin: w.uzbekLatin,
  uzbekCyrillic: w.uzbekCyrillic ?? '',
  ipaUs: w.ipaUs,
  ipaUk: w.ipaUk,
  partOfSpeech: parsePartOfSpeech(w.partOfSpeech),
  cefrLevel: parseCefrLevel(w.cefrLevel),
  frequencyRank: w.frequencyRank,
  definitionEn: w.definitionEn,
  definitionUz: w.definitionUz,
  exampleEn: w.exampleEn,
  exampleUz: w.exampleUz,
  isUserCreated: false,
}));

const SEED_REFS: Array<{ deckId: number; wordId: number }> = SEED.words.flatMap((w) =>
  w.deckIds.map((deckId) => ({ deckId, wordId: w.id }))
);

function loadPersistedState(): PersistedState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return {
        progressByWordId: {},
        activityByDay: {},
        customWords: [],
        customDecks: [],
        customDeckRefs: [],
        preferences: DEFAULT_PREFERENCES,
      };
    }
    const parsed = JSON.parse(raw) as Partial<PersistedState>;
    return {
      progressByWordId: parsed.progressByWordId ?? {},
      activityByDay: parsed.activityByDay ?? {},
      customWords: parsed.customWords ?? [],
      customDecks: parsed.customDecks ?? [],
      customDeckRefs: parsed.customDeckRefs ?? [],
      preferences: { ...DEFAULT_PREFERENCES, ...(parsed.preferences ?? {}) },
    };
  } catch {
    return {
      progressByWordId: {},
      activityByDay: {},
      customWords: [],
      customDecks: [],
      customDeckRefs: [],
      preferences: DEFAULT_PREFERENCES,
    };
  }
}

export interface DayChartPoint {
  epochDay: number;
  dayLabel: string;
  xp: number;
}

interface SozLabContextValue {
  words: Word[];
  decks: Deck[];
  curatedDecks: Deck[];
  customDecks: Deck[];
  preferences: UserPreferences;
  streak: StreakSummary;
  dueCount: number;
  startedCount: number;
  masteredCount: number;
  bookmarkedCount: number;
  cefrStats: CefrMasteryStat[];
  last7Days: DayChartPoint[];
  wordOfTheDay: Word | null;
  getWordById: (id: number) => Word | undefined;
  getWordsInDeck: (deckId: number) => Word[];
  getDeckIdsForWord: (wordId: number) => Set<number>;
  getStudyQueue: (deckId?: number | null, maxSessionSize?: number) => Word[];
  getQuizWordsAndPool: (deckId?: number | null, count?: number) => { targets: Word[]; pool: Word[] };
  recordFlashcardReview: (wordId: number, rating: StudyRating) => void;
  recordQuizSession: (results: Array<{ wordId: number; correct: boolean }>, xpEarned: number) => void;
  toggleBookmark: (wordId: number) => void;
  toggleWordInDeck: (deckId: number, wordId: number, currentlyInDeck: boolean) => void;
  createCustomDeck: (title: string, description: string, initialWordId?: number) => number;
  deleteCustomDeck: (deckId: number) => void;
  createCustomWord: (params: {
    english: string;
    uzbekLatin: string;
    partOfSpeech: PartOfSpeech;
    cefrLevel: CefrLevel;
    definitionEn: string;
    exampleEn: string;
    exampleUz: string;
    targetDeckId: number | null;
  }) => number;
  updatePreferences: (patch: Partial<UserPreferences>) => void;
  completeOnboarding: (params: {
    uiLanguage: AppLanguage;
    targetLevel: CefrLevel;
    dailyGoalXp: number;
    reminderEnabled: boolean;
    reminderHour: number;
    reminderMinute: number;
  }) => void;
  exportBackupJson: () => string;
  importBackupJson: (rawJson: string) => { restoredCount: number };
}

const SozLabContext = createContext<SozLabContextValue | null>(null);

export const SozLabProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [state, setState] = useState<PersistedState>(() => loadPersistedState());

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore storage quota errors
    }
  }, [state]);

  // Apply light/dark theme to <html>
  useEffect(() => {
    const mode = state.preferences.themeMode;
    const apply = (isDark: boolean) => {
      document.documentElement.classList.toggle('dark', isDark);
    };

    if (mode === ThemeMode.DARK) {
      apply(true);
      return;
    }
    if (mode === ThemeMode.LIGHT) {
      apply(false);
      return;
    }
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    apply(mq.matches);
    const handler = (e: MediaQueryListEvent) => apply(e.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, [state.preferences.themeMode]);

  const allRefs = useMemo(
    () => [...SEED_REFS, ...state.customDeckRefs],
    [state.customDeckRefs]
  );

  const words = useMemo<Word[]>(() => {
    const merged = [...SEED_WORDS, ...state.customWords];
    return merged
      .map((w) => ({
        ...w,
        progress: state.progressByWordId[w.id],
      }))
      .sort((a, b) => a.frequencyRank - b.frequencyRank || a.id - b.id);
  }, [state.customWords, state.progressByWordId]);

  const wordMap = useMemo(() => {
    const map = new Map<number, Word>();
    for (const w of words) map.set(w.id, w);
    return map;
  }, [words]);

  const deckWordIdsMap = useMemo(() => {
    const map = new Map<number, Set<number>>();
    for (const ref of allRefs) {
      let set = map.get(ref.deckId);
      if (!set) {
        set = new Set<number>();
        map.set(ref.deckId, set);
      }
      set.add(ref.wordId);
    }
    return map;
  }, [allRefs]);

  const wordDeckIdsMap = useMemo(() => {
    const map = new Map<number, Set<number>>();
    for (const ref of allRefs) {
      let set = map.get(ref.wordId);
      if (!set) {
        set = new Set<number>();
        map.set(ref.wordId, set);
      }
      set.add(ref.deckId);
    }
    return map;
  }, [allRefs]);

  const decks = useMemo<Deck[]>(() => {
    const now = Date.now();
    const combined = [...SEED_DECKS, ...state.customDecks];
    return combined
      .map((d) => {
        const wIds = deckWordIdsMap.get(d.id) ?? new Set<number>();
        let masteredCount = 0;
        let dueCount = 0;
        for (const wid of wIds) {
          const p = state.progressByWordId[wid];
          if (p) {
            if (p.masteryLevel >= 3) masteredCount++;
            if (p.srsState !== SrsState.NEW && p.dueAtEpochMs > 0 && p.dueAtEpochMs <= now) {
              dueCount++;
            }
          }
        }
        return {
          ...d,
          wordCount: wIds.size,
          masteredCount,
          dueCount,
        };
      })
      .sort((a, b) => a.sortOrder - b.sortOrder || a.id - b.id);
  }, [state.customDecks, deckWordIdsMap, state.progressByWordId]);

  const curatedDecks = useMemo(() => decks.filter((d) => !d.isCustom), [decks]);
  const customDecks = useMemo(() => decks.filter((d) => d.isCustom), [decks]);

  const activitiesList = useMemo(
    () => Object.values(state.activityByDay),
    [state.activityByDay]
  );

  const todayEpochDay = getTodayEpochDay();

  const streak = useMemo(
    () => calculateStreak(activitiesList, todayEpochDay, state.preferences.dailyGoalXp),
    [activitiesList, todayEpochDay, state.preferences.dailyGoalXp]
  );

  const { dueCount, startedCount, masteredCount, bookmarkedCount } = useMemo(() => {
    const now = Date.now();
    let due = 0;
    let started = 0;
    let mastered = 0;
    let bookmarked = 0;
    for (const p of Object.values(state.progressByWordId)) {
      if (p.isBookmarked) bookmarked++;
      if (p.reps > 0) started++;
      if (p.masteryLevel >= 3) mastered++;
      if (p.srsState !== SrsState.NEW && p.dueAtEpochMs > 0 && p.dueAtEpochMs <= now) {
        due++;
      }
    }
    return {
      dueCount: due,
      startedCount: started,
      masteredCount: mastered,
      bookmarkedCount: bookmarked,
    };
  }, [state.progressByWordId]);

  const cefrStats = useMemo<CefrMasteryStat[]>(() => {
    const map = new Map<CefrLevel, CefrMasteryStat>();
    for (const lvl of CEFR_ORDER) {
      map.set(lvl, { level: lvl, totalWords: 0, startedWords: 0, masteredWords: 0 });
    }
    for (const w of words) {
      const stat = map.get(w.cefrLevel);
      if (!stat) continue;
      stat.totalWords++;
      if (w.progress && w.progress.reps > 0) stat.startedWords++;
      if (w.progress && w.progress.masteryLevel >= 3) stat.masteredWords++;
    }
    return CEFR_ORDER.map((lvl) => map.get(lvl)!);
  }, [words]);

  const last7Days = useMemo<DayChartPoint[]>(() => {
    const isUz = state.preferences.uiLanguage === AppLanguage.UZBEK;
    const dayNamesEn = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
    const dayNamesUz = ['Yak', 'Du', 'Se', 'Chor', 'Pay', 'Ju', 'Sha'];
    const points: DayChartPoint[] = [];
    for (let offset = 6; offset >= 0; offset--) {
      const epochDay = todayEpochDay - offset;
      const date = new Date(epochDay * 86_400_000);
      const dow = date.getUTCDay();
      const label = isUz ? dayNamesUz[dow] : dayNamesEn[dow];
      points.push({
        epochDay,
        dayLabel: label,
        xp: state.activityByDay[epochDay]?.xpEarned ?? 0,
      });
    }
    return points;
  }, [todayEpochDay, state.activityByDay, state.preferences.uiLanguage]);

  const wordOfTheDay = useMemo<Word | null>(() => {
    if (words.length === 0) return null;
    const idx = ((todayEpochDay % words.length) + words.length) % words.length;
    return words[idx];
  }, [words, todayEpochDay]);

  const getWordById = useCallback((id: number) => wordMap.get(id), [wordMap]);

  const getWordsInDeck = useCallback(
    (deckId: number): Word[] => {
      const ids = deckWordIdsMap.get(deckId);
      if (!ids) return [];
      return words.filter((w) => ids.has(w.id));
    },
    [deckWordIdsMap, words]
  );

  const getDeckIdsForWord = useCallback(
    (wordId: number): Set<number> => wordDeckIdsMap.get(wordId) ?? new Set<number>(),
    [wordDeckIdsMap]
  );

  const getStudyQueue = useCallback(
    (deckId: number | null = null, maxSessionSize = 15): Word[] => {
      const now = Date.now();
      const source = deckId != null ? getWordsInDeck(deckId) : words;
      const todayAct = state.activityByDay[getTodayEpochDay()];
      const learnedToday = todayAct?.newWordsLearned ?? 0;
      const remainingNewAllowance = Math.max(
        3,
        state.preferences.dailyNewWordsLimit - learnedToday
      );

      const dueWords = source
        .filter(
          (w) =>
            w.progress &&
            w.progress.srsState !== SrsState.NEW &&
            w.progress.dueAtEpochMs > 0 &&
            w.progress.dueAtEpochMs <= now
        )
        .sort((a, b) => (a.progress?.dueAtEpochMs ?? 0) - (b.progress?.dueAtEpochMs ?? 0))
        .slice(0, maxSessionSize);

      const slotsLeft = Math.max(0, maxSessionSize - dueWords.length);
      const newLimit = Math.min(slotsLeft, remainingNewAllowance);
      const dueIds = new Set(dueWords.map((w) => w.id));

      const newWords =
        newLimit > 0
          ? source
              .filter(
                (w) =>
                  !dueIds.has(w.id) &&
                  (!w.progress || w.progress.srsState === SrsState.NEW)
              )
              .slice(0, newLimit)
          : [];

      const combined = [...dueWords, ...newWords];
      if (combined.length > 0) return combined;

      return source.slice(0, maxSessionSize);
    },
    [getWordsInDeck, words, state.activityByDay, state.preferences.dailyNewWordsLimit]
  );

  const getQuizWordsAndPool = useCallback(
    (deckId: number | null = null, count = 10) => {
      const pool = words.slice(0, 180);
      if (deckId != null) {
        return { targets: getWordsInDeck(deckId), pool };
      }
      const now = Date.now();
      const due = words
        .filter(
          (w) =>
            w.progress &&
            w.progress.srsState !== SrsState.NEW &&
            w.progress.dueAtEpochMs > 0 &&
            w.progress.dueAtEpochMs <= now
        )
        .slice(0, count);
      const targets = due.length >= 4 ? due : shuffleArray(pool).slice(0, count);
      return { targets, pool };
    },
    [words, getWordsInDeck]
  );

  const recordFlashcardReview = useCallback((wordId: number, rating: StudyRating) => {
    const now = Date.now();
    const today = getTodayEpochDay();
    setState((prev) => {
      const existing = prev.progressByWordId[wordId];
      const isNewWord = !existing || existing.srsState === SrsState.NEW;
      const { updatedProgress } = scheduleReview(existing, wordId, rating, now);

      const xpGain =
        rating === StudyRating.AGAIN
          ? 2
          : rating === StudyRating.HARD
            ? 4
            : rating === StudyRating.GOOD
              ? 6
              : 8;

      const curAct = prev.activityByDay[today] ?? {
        epochDay: today,
        wordsReviewed: 0,
        newWordsLearned: 0,
        xpEarned: 0,
        quizCorrect: 0,
        quizTotal: 0,
      };

      return {
        ...prev,
        progressByWordId: {
          ...prev.progressByWordId,
          [wordId]: updatedProgress,
        },
        activityByDay: {
          ...prev.activityByDay,
          [today]: {
            ...curAct,
            wordsReviewed: curAct.wordsReviewed + 1,
            newWordsLearned: curAct.newWordsLearned + (isNewWord ? 1 : 0),
            xpEarned: curAct.xpEarned + xpGain,
          },
        },
      };
    });
  }, []);

  const recordQuizSession = useCallback(
    (results: Array<{ wordId: number; correct: boolean }>, xpEarned: number) => {
      if (results.length === 0) return;
      const now = Date.now();
      const today = getTodayEpochDay();
      setState((prev) => {
        const correctCount = results.filter((r) => r.correct).length;
        const curAct = prev.activityByDay[today] ?? {
          epochDay: today,
          wordsReviewed: 0,
          newWordsLearned: 0,
          xpEarned: 0,
          quizCorrect: 0,
          quizTotal: 0,
        };

        const nextProgress = { ...prev.progressByWordId };
        for (const { wordId, correct } of results) {
          const existing = nextProgress[wordId];
          const rating = correct ? StudyRating.GOOD : StudyRating.AGAIN;
          if (!existing) {
            nextProgress[wordId] = scheduleReview(undefined, wordId, rating, now).updatedProgress;
          } else if (!correct && existing.srsState === SrsState.REVIEW) {
            nextProgress[wordId] = scheduleReview(
              existing,
              wordId,
              StudyRating.AGAIN,
              now
            ).updatedProgress;
          }
        }

        return {
          ...prev,
          progressByWordId: nextProgress,
          activityByDay: {
            ...prev.activityByDay,
            [today]: {
              ...curAct,
              wordsReviewed: curAct.wordsReviewed + results.length,
              xpEarned: curAct.xpEarned + xpEarned,
              quizCorrect: curAct.quizCorrect + correctCount,
              quizTotal: curAct.quizTotal + results.length,
            },
          },
        };
      });
    },
    []
  );

  const toggleBookmark = useCallback((wordId: number) => {
    setState((prev) => {
      const existing = prev.progressByWordId[wordId];
      const next: WordProgress = existing
        ? { ...existing, isBookmarked: !existing.isBookmarked }
        : {
            wordId,
            srsState: SrsState.NEW,
            stability: 0,
            difficulty: 5.0,
            reps: 0,
            lapses: 0,
            dueAtEpochMs: 0,
            lastReviewedAtEpochMs: 0,
            isBookmarked: true,
            masteryLevel: 0,
          };
      return {
        ...prev,
        progressByWordId: {
          ...prev.progressByWordId,
          [wordId]: next,
        },
      };
    });
  }, []);

  const toggleWordInDeck = useCallback(
    (deckId: number, wordId: number, currentlyInDeck: boolean) => {
      setState((prev) => {
        if (currentlyInDeck) {
          return {
            ...prev,
            customDeckRefs: prev.customDeckRefs.filter(
              (r) => !(r.deckId === deckId && r.wordId === wordId)
            ),
          };
        }
        const exists = prev.customDeckRefs.some(
          (r) => r.deckId === deckId && r.wordId === wordId
        );
        if (exists) return prev;
        return {
          ...prev,
          customDeckRefs: [...prev.customDeckRefs, { deckId, wordId }],
        };
      });
    },
    []
  );

  const createCustomDeck = useCallback(
    (title: string, description: string, initialWordId?: number): number => {
      let createdId = 100_000;
      setState((prev) => {
        const maxId = prev.customDecks.reduce((acc, d) => Math.max(acc, d.id), 99_999);
        createdId = Math.max(100_000, maxId + 1);
        const trimmedTitle = title.trim();
        const trimmedDesc = description.trim();
        const newDeck: StoredDeck = {
          id: createdId,
          titleEn: trimmedTitle,
          titleUz: trimmedTitle,
          descriptionEn: trimmedDesc,
          descriptionUz: trimmedDesc,
          category: 'CUSTOM',
          cefrLevel: null,
          iconKey: 'folder',
          isCustom: true,
          sortOrder: 999,
        };
        const nextRefs =
          initialWordId != null
            ? [...prev.customDeckRefs, { deckId: createdId, wordId: initialWordId }]
            : prev.customDeckRefs;
        return {
          ...prev,
          customDecks: [...prev.customDecks, newDeck],
          customDeckRefs: nextRefs,
        };
      });
      return createdId;
    },
    []
  );

  const deleteCustomDeck = useCallback((deckId: number) => {
    setState((prev) => ({
      ...prev,
      customDecks: prev.customDecks.filter((d) => d.id !== deckId),
      customDeckRefs: prev.customDeckRefs.filter((r) => r.deckId !== deckId),
    }));
  }, []);

  const createCustomWord = useCallback(
    (params: {
      english: string;
      uzbekLatin: string;
      partOfSpeech: PartOfSpeech;
      cefrLevel: CefrLevel;
      definitionEn: string;
      exampleEn: string;
      exampleUz: string;
      targetDeckId: number | null;
    }): number => {
      let createdId = 1_000_000;
      setState((prev) => {
        const maxId = prev.customWords.reduce((acc, w) => Math.max(acc, w.id), 999_999);
        createdId = Math.max(1_000_000, maxId + 1);
        const newWord: StoredWord = {
          id: createdId,
          english: params.english.trim(),
          uzbekLatin: params.uzbekLatin.trim(),
          uzbekCyrillic: '',
          ipaUs: '',
          ipaUk: '',
          partOfSpeech: params.partOfSpeech,
          cefrLevel: params.cefrLevel,
          frequencyRank: 50_000,
          definitionEn: params.definitionEn.trim(),
          definitionUz: params.uzbekLatin.trim(),
          exampleEn: params.exampleEn.trim(),
          exampleUz: params.exampleUz.trim(),
          isUserCreated: true,
        };
        const nextRefs =
          params.targetDeckId != null
            ? [...prev.customDeckRefs, { deckId: params.targetDeckId, wordId: createdId }]
            : prev.customDeckRefs;
        return {
          ...prev,
          customWords: [...prev.customWords, newWord],
          customDeckRefs: nextRefs,
        };
      });
      return createdId;
    },
    []
  );

  const updatePreferences = useCallback((patch: Partial<UserPreferences>) => {
    setState((prev) => ({
      ...prev,
      preferences: { ...prev.preferences, ...patch },
    }));
  }, []);

  const completeOnboarding = useCallback(
    (params: {
      uiLanguage: AppLanguage;
      targetLevel: CefrLevel;
      dailyGoalXp: number;
      reminderEnabled: boolean;
      reminderHour: number;
      reminderMinute: number;
    }) => {
      setState((prev) => ({
        ...prev,
        preferences: {
          ...prev.preferences,
          onboardingCompleted: true,
          uiLanguage: params.uiLanguage,
          targetLevel: params.targetLevel,
          dailyGoalXp: params.dailyGoalXp,
          reminderEnabled: params.reminderEnabled,
          reminderHour: params.reminderHour,
          reminderMinute: params.reminderMinute,
        },
      }));
    },
    []
  );

  const exportBackupJson = useCallback((): string => {
    const prefs = state.preferences;
    const payload: BackupPayload = {
      formatVersion: 1,
      exportedAtEpochMs: Date.now(),
      progress: Object.values(state.progressByWordId).map((p) => ({
        wordId: p.wordId,
        srsState: p.srsState,
        stability: p.stability,
        difficulty: p.difficulty,
        reps: p.reps,
        lapses: p.lapses,
        dueAtEpochMs: p.dueAtEpochMs,
        lastReviewedAtEpochMs: p.lastReviewedAtEpochMs,
        isBookmarked: p.isBookmarked,
        masteryLevel: p.masteryLevel,
      })),
      dailyActivity: Object.values(state.activityByDay),
      customWords: state.customWords.map((w) => ({
        id: w.id,
        english: w.english,
        uzbekLatin: w.uzbekLatin,
        partOfSpeech: w.partOfSpeech,
        cefrLevel: w.cefrLevel,
        definitionEn: w.definitionEn,
        exampleEn: w.exampleEn,
        exampleUz: w.exampleUz,
      })),
      customDecks: state.customDecks.map((d) => ({
        id: d.id,
        titleEn: d.titleEn,
        descriptionEn: d.descriptionEn,
      })),
      customDeckRefs: state.customDeckRefs,
      preferences: {
        uiLanguage: prefs.uiLanguage,
        targetLevel: prefs.targetLevel,
        dailyGoalXp: prefs.dailyGoalXp,
        dailyNewWordsLimit: prefs.dailyNewWordsLimit,
        ttsAccent: prefs.ttsAccent,
        ttsSpeed: prefs.ttsSpeed,
        reminderEnabled: prefs.reminderEnabled,
        reminderHour: prefs.reminderHour,
        reminderMinute: prefs.reminderMinute,
        themeMode: prefs.themeMode,
      },
    };
    return JSON.stringify(payload, null, 2);
  }, [state]);

  const importBackupJson = useCallback((rawJson: string): { restoredCount: number } => {
    const payload = JSON.parse(rawJson) as BackupPayload;
    if (!payload || !Array.isArray(payload.progress)) {
      throw new Error('Invalid backup format');
    }

    setState((prev) => {
      const nextProgress = { ...prev.progressByWordId };
      for (const p of payload.progress) {
        nextProgress[p.wordId] = {
          wordId: p.wordId,
          srsState: parseSrsState(p.srsState),
          stability: p.stability,
          difficulty: p.difficulty,
          reps: p.reps,
          lapses: p.lapses,
          dueAtEpochMs: p.dueAtEpochMs,
          lastReviewedAtEpochMs: p.lastReviewedAtEpochMs,
          isBookmarked: p.isBookmarked,
          masteryLevel: p.masteryLevel,
        };
      }

      const nextActivity = { ...prev.activityByDay };
      for (const a of payload.dailyActivity ?? []) {
        nextActivity[a.epochDay] = a;
      }

      const customWordsMap = new Map(prev.customWords.map((w) => [w.id, w]));
      for (const cw of payload.customWords ?? []) {
        customWordsMap.set(cw.id, {
          id: cw.id,
          english: cw.english,
          uzbekLatin: cw.uzbekLatin,
          uzbekCyrillic: '',
          ipaUs: '',
          ipaUk: '',
          partOfSpeech: parsePartOfSpeech(cw.partOfSpeech),
          cefrLevel: parseCefrLevel(cw.cefrLevel),
          frequencyRank: 5000,
          definitionEn: cw.definitionEn,
          definitionUz: cw.uzbekLatin,
          exampleEn: cw.exampleEn,
          exampleUz: cw.exampleUz,
          isUserCreated: true,
        });
      }

      const customDecksMap = new Map(prev.customDecks.map((d) => [d.id, d]));
      for (const cd of payload.customDecks ?? []) {
        customDecksMap.set(cd.id, {
          id: cd.id,
          titleEn: cd.titleEn,
          titleUz: cd.titleEn,
          descriptionEn: cd.descriptionEn,
          descriptionUz: cd.descriptionEn,
          category: 'CUSTOM',
          cefrLevel: null,
          iconKey: 'folder',
          isCustom: true,
          sortOrder: 999,
        });
      }

      const refKey = (r: { deckId: number; wordId: number }) => `${r.deckId}:${r.wordId}`;
      const refsMap = new Map(prev.customDeckRefs.map((r) => [refKey(r), r]));
      for (const r of payload.customDeckRefs ?? []) {
        refsMap.set(refKey(r), r);
      }

      const bp = payload.preferences;
      const nextPrefs: UserPreferences = bp
        ? {
            ...prev.preferences,
            onboardingCompleted: true,
            uiLanguage: bp.uiLanguage === 'uz' ? AppLanguage.UZBEK : AppLanguage.ENGLISH,
            targetLevel: parseCefrLevel(bp.targetLevel),
            dailyGoalXp: bp.dailyGoalXp ?? prev.preferences.dailyGoalXp,
            dailyNewWordsLimit: bp.dailyNewWordsLimit ?? prev.preferences.dailyNewWordsLimit,
            ttsAccent: bp.ttsAccent === 'en-GB' ? TtsAccent.UK : TtsAccent.US,
            ttsSpeed: bp.ttsSpeed ?? 1.0,
            reminderEnabled: !!bp.reminderEnabled,
            reminderHour: bp.reminderHour ?? 20,
            reminderMinute: bp.reminderMinute ?? 0,
            themeMode:
              bp.themeMode === 'dark'
                ? ThemeMode.DARK
                : bp.themeMode === 'light'
                  ? ThemeMode.LIGHT
                  : ThemeMode.SYSTEM,
          }
        : prev.preferences;

      return {
        progressByWordId: nextProgress,
        activityByDay: nextActivity,
        customWords: Array.from(customWordsMap.values()),
        customDecks: Array.from(customDecksMap.values()),
        customDeckRefs: Array.from(refsMap.values()),
        preferences: nextPrefs,
      };
    });

    return { restoredCount: payload.progress.length };
  }, []);

  const value: SozLabContextValue = {
    words,
    decks,
    curatedDecks,
    customDecks,
    preferences: state.preferences,
    streak,
    dueCount,
    startedCount,
    masteredCount,
    bookmarkedCount,
    cefrStats,
    last7Days,
    wordOfTheDay,
    getWordById,
    getWordsInDeck,
    getDeckIdsForWord,
    getStudyQueue,
    getQuizWordsAndPool,
    recordFlashcardReview,
    recordQuizSession,
    toggleBookmark,
    toggleWordInDeck,
    createCustomDeck,
    deleteCustomDeck,
    createCustomWord,
    updatePreferences,
    completeOnboarding,
    exportBackupJson,
    importBackupJson,
  };

  return <SozLabContext.Provider value={value}>{children}</SozLabContext.Provider>;
};

export function useSozLab(): SozLabContextValue {
  const ctx = useContext(SozLabContext);
  if (!ctx) throw new Error('useSozLab must be used inside SozLabProvider');
  return ctx;
}
