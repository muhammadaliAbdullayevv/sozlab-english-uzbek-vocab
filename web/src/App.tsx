import React, { useState } from 'react';
import {
  BarChart2,
  Bookmark,
  BookOpen,
  Flame,
  Globe,
  Moon,
  Search,
  Settings,
  Star,
  Sun,
} from 'lucide-react';
import { getUiStrings } from './i18n/strings';
import { DeckDetailScreen } from './screens/DeckDetailScreen';
import { DecksScreen } from './screens/DecksScreen';
import { DictionaryScreen } from './screens/DictionaryScreen';
import { FlashcardScreen } from './screens/FlashcardScreen';
import { OnboardingScreen } from './screens/OnboardingScreen';
import { PracticeScreen } from './screens/PracticeScreen';
import { QuizSessionScreen, QuizSetupScreen } from './screens/QuizScreens';
import { SettingsScreen } from './screens/SettingsScreen';
import { StatsScreen } from './screens/StatsScreen';
import { SozLabProvider, useSozLab } from './store/SozLabContext';
import { AppLanguage, QuizMode, ThemeMode } from './types/vocab';

type Route =
  | { name: 'home'; bookmarkedOnly?: boolean }
  | { name: 'favorites' }
  | { name: 'progress' }
  | { name: 'practice' }
  | { name: 'deckDetail'; deckId: number }
  | { name: 'flashcards'; deckId?: number | null }
  | { name: 'quizSetup'; deckId?: number | null }
  | { name: 'quizSession'; mode: QuizMode; deckId?: number | null }
  | { name: 'settings' };

const SozLabShell: React.FC = () => {
  const {
    preferences,
    streak,
    dueCount,
    bookmarkedCount,
    completeOnboarding,
    updatePreferences,
  } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const [history, setHistory] = useState<Route[]>([{ name: 'home' }]);
  const current = history[history.length - 1];

  if (!preferences.onboardingCompleted) {
    return (
      <OnboardingScreen
        onFinish={(params) => {
          completeOnboarding(params);
          setHistory([{ name: 'home' }]);
        }}
      />
    );
  }

  const pushRoute = (route: Route) => {
    setHistory((prev) => [...prev, route]);
  };

  const goBack = () => {
    setHistory((prev) => (prev.length > 1 ? prev.slice(0, -1) : [{ name: 'home' }]));
  };

  const switchTab = (
    tab: 'home' | 'favorites' | 'progress' | 'practice',
    bookmarkedOnly = false
  ) => {
    if (tab === 'home') {
      setHistory([{ name: 'home', bookmarkedOnly }]);
    } else {
      setHistory([{ name: tab }]);
    }
  };

  const isTopLevel =
    current.name === 'home' ||
    current.name === 'favorites' ||
    current.name === 'progress' ||
    current.name === 'practice';

  const isFocusSession =
    current.name === 'flashcards' ||
    current.name === 'quizSession' ||
    current.name === 'quizSetup';

  const isCurrentlyDark =
    preferences.themeMode === ThemeMode.DARK ||
    (preferences.themeMode === ThemeMode.SYSTEM &&
      typeof window !== 'undefined' &&
      window.matchMedia('(prefers-color-scheme: dark)').matches);

  // Exact 4-tab order, labels, and icons matching the reference photo:
  // Search | Favorites | Progress | Practice
  const tabs: Array<{
    key: 'home' | 'favorites' | 'progress' | 'practice';
    label: string;
    Icon: React.FC<{ className?: string }>;
    badge?: number;
  }> = [
    {
      key: 'home',
      label: strings.isUzbek ? 'Qidiruv' : 'Search',
      Icon: Search,
    },
    {
      key: 'favorites',
      label: strings.isUzbek ? 'Saqlangan' : 'Favorites',
      Icon: Star,
      badge: bookmarkedCount > 0 ? bookmarkedCount : undefined,
    },
    {
      key: 'progress',
      label: strings.isUzbek ? 'Natija' : 'Progress',
      Icon: BarChart2,
    },
    {
      key: 'practice',
      label: strings.isUzbek ? 'Mashq' : 'Practice',
      Icon: Bookmark,
      badge: dueCount > 0 ? dueCount : undefined,
    },
  ];

  const xpPct = Math.min(
    100,
    Math.round((streak.todayXp / Math.max(1, preferences.dailyGoalXp)) * 100)
  );

  return (
    <div className="h-screen w-full flex flex-col md:flex-row bg-bg text-on-surface overflow-hidden">
      {/* Desktop Left Navigation Rail — Warm Ivory matching the photo's calm palette */}
      {!isFocusSession && (
        <aside className="hidden md:flex md:flex-col w-60 lg:w-64 shrink-0 bg-surface border-r border-outline select-none z-20">
          {/* Brand Wordmark */}
          <div className="h-16 px-5 flex items-center justify-between gap-2 border-b border-outline shrink-0">
            <div className="flex items-center gap-2.5">
              <div className="w-9 h-9 rounded-full bg-primary text-on-primary flex items-center justify-center shrink-0 shadow-xs">
                <BookOpen className="w-4.5 h-4.5" />
              </div>
              <span className="font-display text-lg font-bold tracking-tight text-on-surface whitespace-nowrap">
                So&apos;zLab
              </span>
            </div>

            <div className="flex items-center gap-1">
              <button
                type="button"
                onClick={() =>
                  updatePreferences({
                    uiLanguage:
                      preferences.uiLanguage === AppLanguage.UZBEK
                        ? AppLanguage.ENGLISH
                        : AppLanguage.UZBEK,
                  })
                }
                aria-label={strings.interfaceLanguage}
                className="h-7 px-2 rounded-full bg-surface-subtle border border-outline text-[11px] font-bold text-on-surface hover:bg-primary-container transition-colors inline-flex items-center gap-1"
              >
                <Globe className="w-3 h-3 text-primary" />
                {strings.isUzbek ? "O'Z" : 'EN'}
              </button>
              <button
                type="button"
                onClick={() =>
                  updatePreferences({
                    themeMode: isCurrentlyDark ? ThemeMode.LIGHT : ThemeMode.DARK,
                  })
                }
                aria-label={strings.themeLabel}
                className="w-7 h-7 rounded-full bg-surface-subtle border border-outline text-on-surface hover:bg-tertiary-container transition-colors flex items-center justify-center"
              >
                {isCurrentlyDark ? (
                  <Moon className="w-3.5 h-3.5 text-gold" />
                ) : (
                  <Sun className="w-3.5 h-3.5 text-gold" />
                )}
              </button>
            </div>
          </div>

          {/* Primary Nav Links */}
          <nav className="flex-1 px-3 py-4 flex flex-col gap-1.5 overflow-y-auto">
            {tabs.map(({ key, label, Icon, badge }) => {
              const active =
                current.name === key ||
                (key === 'favorites' && current.name === 'deckDetail');
              return (
                <button
                  key={key}
                  type="button"
                  onClick={() => switchTab(key)}
                  className={`w-full h-11 px-4 rounded-full flex items-center justify-between gap-3 text-sm font-semibold transition-all duration-150 ${
                    active
                      ? 'bg-accent text-on-accent shadow-active'
                      : 'text-on-surface-variant hover:bg-surface-subtle hover:text-on-surface'
                  }`}
                >
                  <span className="flex items-center gap-3 min-w-0">
                    <Icon className="w-[18px] h-[18px] shrink-0" />
                    <span className="truncate whitespace-nowrap">{label}</span>
                  </span>
                  {badge != null && (
                    <span
                      className={`font-mono tabular-nums text-[11px] font-bold px-2 py-0.5 rounded-full ${
                        active
                          ? 'bg-white/20 text-on-accent'
                          : 'bg-primary-container text-on-primary-container'
                      }`}
                    >
                      {badge}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>

          {/* Bottom Study Status & Settings */}
          <div className="p-3 border-t border-outline flex flex-col gap-2 shrink-0">
            <button
              type="button"
              onClick={() => switchTab('progress')}
              className="w-full text-left rounded-[20px] bg-surface-subtle border border-outline p-3.5 flex flex-col gap-2 hover:border-primary/40 transition-colors"
            >
              <div className="flex items-center justify-between text-xs">
                <span className="font-medium text-on-surface-variant">
                  {strings.todayGoal}
                </span>
                <span className="font-mono tabular-nums font-bold text-on-surface">
                  {streak.todayXp}/{preferences.dailyGoalXp} XP
                </span>
              </div>
              <div className="w-full h-1.5 rounded-full bg-surface-variant overflow-hidden">
                <div
                  className="h-full bg-primary rounded-full transition-all duration-300"
                  style={{ width: `${xpPct}%` }}
                />
              </div>
              <div className="flex items-center justify-between text-xs text-on-surface-variant pt-0.5">
                <span className="inline-flex items-center gap-1 font-semibold text-on-surface">
                  <Flame className="w-3.5 h-3.5 text-streak" fill="currentColor" />
                  <span className="font-mono tabular-nums">{streak.currentStreakDays}</span>
                  <span className="text-on-surface-variant font-normal">
                    {strings.dayStreak}
                  </span>
                </span>
                <span className="font-mono text-[11px] font-bold px-2 py-0.5 rounded-full bg-tertiary-container text-on-tertiary-container">
                  {preferences.targetLevel}
                </span>
              </div>
            </button>

            <button
              type="button"
              onClick={() => pushRoute({ name: 'settings' })}
              className={`w-full h-10 px-4 rounded-full flex items-center gap-3 text-sm font-semibold transition-all duration-150 ${
                current.name === 'settings'
                  ? 'bg-accent text-on-accent shadow-active'
                  : 'text-on-surface-variant hover:bg-surface-subtle hover:text-on-surface'
              }`}
            >
              <Settings className="w-4.5 h-4.5 shrink-0" />
              <span className="whitespace-nowrap">{strings.settingsTitle}</span>
            </button>
          </div>
        </aside>
      )}

      {/* Main Content Stage — independent flex container, zero overlap */}
      <main className="flex-1 min-w-0 min-h-0 flex flex-col overflow-hidden relative">
        {current.name === 'home' && (
          <DictionaryScreen
            key={current.bookmarkedOnly ? 'bookmarks' : 'all'}
            initialBookmarkedOnly={current.bookmarkedOnly}
          />
        )}

        {current.name === 'favorites' && (
          <DecksScreen
            onOpenDeck={(deckId) => pushRoute({ name: 'deckDetail', deckId })}
            onOpenStats={() => switchTab('progress')}
            onOpenSettings={() => pushRoute({ name: 'settings' })}
          />
        )}

        {current.name === 'progress' && (
          <StatsScreen onOpenSettings={() => pushRoute({ name: 'settings' })} />
        )}

        {current.name === 'practice' && (
          <PracticeScreen
            onStartFlashcards={() => pushRoute({ name: 'flashcards', deckId: null })}
            onStartQuizMode={(mode) =>
              pushRoute({ name: 'quizSession', mode, deckId: null })
            }
            onOpenDeck={(deckId) => pushRoute({ name: 'deckDetail', deckId })}
            onOpenStats={() => switchTab('progress')}
            onOpenSettings={() => pushRoute({ name: 'settings' })}
          />
        )}

        {current.name === 'deckDetail' && (
          <DeckDetailScreen
            deckId={current.deckId}
            onBack={goBack}
            onStudyDeck={(deckId) => pushRoute({ name: 'flashcards', deckId })}
            onQuizDeck={(deckId) => pushRoute({ name: 'quizSetup', deckId })}
          />
        )}

        {current.name === 'flashcards' && (
          <FlashcardScreen deckId={current.deckId} onBack={goBack} />
        )}

        {current.name === 'quizSetup' && (
          <QuizSetupScreen
            onBack={goBack}
            onSelectMode={(mode) =>
              pushRoute({ name: 'quizSession', mode, deckId: current.deckId })
            }
          />
        )}

        {current.name === 'quizSession' && (
          <QuizSessionScreen
            mode={current.mode}
            deckId={current.deckId}
            onBack={goBack}
          />
        )}

        {current.name === 'settings' && <SettingsScreen onBack={goBack} />}
      </main>

      {/* Mobile Curved Bottom Navigation — Exact photo layout: Search | Favorites | Progress | Practice */}
      {isTopLevel && (
        <nav className="md:hidden bg-surface border-t border-outline rounded-t-[28px] shadow-bottom-bar shrink-0 z-20 px-3 pt-2 pb-1">
          <div className="grid grid-cols-4 h-[58px]">
            {tabs.map(({ key, label, Icon }) => {
              const selected = current.name === key;
              return (
                <button
                  key={key}
                  type="button"
                  onClick={() => switchTab(key)}
                  className="relative flex flex-col items-center justify-center gap-1 active:scale-95 transition-transform duration-150"
                >
                  <Icon
                    className={`w-[23px] h-[23px] transition-colors duration-150 ${
                      selected
                        ? 'text-primary stroke-[2.3]'
                        : 'text-on-surface-variant stroke-[1.9]'
                    }`}
                  />
                  <span
                    className={`text-[12px] leading-none whitespace-nowrap transition-colors duration-150 ${
                      selected
                        ? 'text-primary font-bold'
                        : 'text-on-surface-variant font-medium'
                    }`}
                  >
                    {label}
                  </span>
                  <span
                    aria-hidden="true"
                    className={`absolute bottom-0 h-[3.5px] rounded-full transition-all duration-200 ${
                      selected ? 'w-14 bg-primary' : 'w-0 bg-transparent'
                    }`}
                  />
                </button>
              );
            })}
          </div>
        </nav>
      )}
    </div>
  );
};

export function App() {
  return (
    <SozLabProvider>
      <SozLabShell />
    </SozLabProvider>
  );
}

export default App;
