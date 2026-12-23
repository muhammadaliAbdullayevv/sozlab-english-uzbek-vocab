import React from 'react';
import {
  ChevronRight,
  Grid2x2,
  Headphones,
  HelpCircle,
  Keyboard,
  Play,
} from 'lucide-react';
import { CefrBadge } from '../components/CommonComponents';
import { TopBar } from '../components/TopBar';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { QuizMode } from '../types/vocab';

export const PracticeScreen: React.FC<{
  onStartFlashcards: () => void;
  onStartQuizMode: (mode: QuizMode) => void;
  onOpenDeck: (deckId: number) => void;
  onOpenStats: () => void;
  onOpenSettings: () => void;
}> = ({
  onStartFlashcards,
  onStartQuizMode,
  onOpenDeck,
  onOpenStats,
  onOpenSettings,
}) => {
  const { preferences, streak, dueCount, curatedDecks } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const goalProgress = Math.min(
    100,
    Math.round((streak.todayXp / Math.max(1, preferences.dailyGoalXp)) * 100)
  );
  const recommendedDecks = curatedDecks.slice(0, 6);

  return (
    <div className="flex flex-col h-full overflow-hidden">
      <TopBar
        title={strings.navPractice}
        onOpenStats={onOpenStats}
        onOpenSettings={onOpenSettings}
      />

      {/* Scrollable Body */}
      <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain">
        <div className="max-w-5xl mx-auto px-4 lg:px-6 py-5 flex flex-col gap-6 pb-8 animate-fade-in">
          {/* Focal Anchor: Daily Study Goal & FSRS Session Card */}
          <section className="rounded-[24px] bg-hero-gradient border border-white/15 shadow-card p-5 sm:p-6 text-white relative overflow-hidden">
            <div className="relative z-10 flex flex-col lg:flex-row lg:items-center lg:justify-between gap-5">
              <div className="flex-1 flex flex-col gap-3 max-w-xl">
                <div className="flex items-center justify-between gap-3">
                  <span className="font-display text-base sm:text-lg font-bold tracking-tight">
                    {strings.todayGoal}
                  </span>
                  <span className="font-mono tabular-nums text-sm font-bold text-amber-200">
                    {streak.todayXp} / {preferences.dailyGoalXp} XP
                  </span>
                </div>

                <div className="w-full h-2.5 rounded-full bg-white/15 overflow-hidden">
                  <div
                    className="h-full bg-amber-300 rounded-full transition-all duration-300"
                    style={{ width: `${goalProgress}%` }}
                  />
                </div>

                <p className="text-sm text-teal-50/90">
                  {dueCount > 0 ? `${dueCount} ${strings.dueNow}` : strings.allCaughtUp}
                </p>
              </div>

              <button
                type="button"
                onClick={onStartFlashcards}
                className="h-12 px-6 rounded-full bg-tertiary-container dark:bg-accent text-[#05382B] dark:text-on-accent font-display font-bold text-sm sm:text-base inline-flex items-center justify-center gap-2 hover:brightness-105 active:scale-[0.98] transition-all duration-150 shrink-0 whitespace-nowrap shadow-md"
              >
                <Play className="w-4 h-4" fill="currentColor" />
                {dueCount > 0
                  ? `${strings.reviewDueCards} (${dueCount})`
                  : strings.learnNewWords}
              </button>
            </div>
          </section>

          {/* Interactive Quiz Modes */}
          <section className="flex flex-col gap-3">
            <h2 className="font-display text-lg font-bold text-on-surface">
              {strings.quickQuiz}
            </h2>
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
              <QuizShortcutCard
                title={strings.isUzbek ? "Ko'p tanlov" : 'Multiple Choice'}
                subtitle="EN ↔ UZ"
                icon={<HelpCircle className="w-5 h-5" />}
                onClick={() => onStartQuizMode(QuizMode.MULTIPLE_CHOICE)}
              />
              <QuizShortcutCard
                title={strings.isUzbek ? 'Yozma mashq' : 'Typing'}
                subtitle={strings.isUzbek ? 'Imlo testi' : 'Spelling'}
                icon={<Keyboard className="w-5 h-5" />}
                onClick={() => onStartQuizMode(QuizMode.TYPING)}
              />
              <QuizShortcutCard
                title={strings.isUzbek ? 'Juftlash' : 'Matching'}
                subtitle={strings.isUzbek ? "So'zlarni ulang" : 'Pair words'}
                icon={<Grid2x2 className="w-5 h-5" />}
                onClick={() => onStartQuizMode(QuizMode.MATCHING)}
              />
              <QuizShortcutCard
                title={strings.isUzbek ? 'Tinglash' : 'Listening'}
                subtitle={strings.isUzbek ? 'Talaffuz testi' : 'Audio quiz'}
                icon={<Headphones className="w-5 h-5" />}
                onClick={() => onStartQuizMode(QuizMode.LISTENING)}
              />
            </div>
          </section>

          {/* Recommended Decks Grid */}
          <section className="flex flex-col gap-3">
            <h2 className="font-display text-lg font-bold text-on-surface">
              {strings.recommendedDecks}
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3.5">
              {recommendedDecks.map((deck) => {
                const progress =
                  deck.wordCount > 0
                    ? Math.round((deck.masteredCount / deck.wordCount) * 100)
                    : 0;
                return (
                  <button
                    key={deck.id}
                    type="button"
                    onClick={() => onOpenDeck(deck.id)}
                    className="group rounded-[20px] bg-surface border border-outline shadow-card p-4 text-left flex flex-col gap-2.5 hover:border-primary/50 hover:shadow-card-hover hover:-translate-y-0.5 active:scale-[0.99] transition-all duration-150"
                  >
                    <div className="flex items-center justify-between gap-2">
                      <div className="flex items-center gap-2 min-w-0">
                        {deck.cefrLevel && <CefrBadge level={deck.cefrLevel} />}
                        <span className="font-display font-bold text-[15px] text-on-surface truncate">
                          {strings.isUzbek ? deck.titleUz : deck.titleEn}
                        </span>
                      </div>
                      <ChevronRight className="w-4 h-4 text-on-surface-variant group-hover:text-primary group-hover:translate-x-0.5 transition-all shrink-0" />
                    </div>
                    <div className="flex items-center justify-between text-xs text-on-surface-variant font-mono tabular-nums">
                      <span>
                        {deck.wordCount} {strings.wordsCount}
                      </span>
                      <span className="text-primary font-bold">
                        {deck.masteredCount}/{deck.wordCount}
                      </span>
                    </div>
                    <div className="w-full h-1.5 rounded-full bg-surface-variant overflow-hidden">
                      <div
                        className="h-full bg-accent rounded-full transition-all duration-300"
                        style={{ width: `${progress}%` }}
                      />
                    </div>
                  </button>
                );
              })}
            </div>
          </section>
        </div>
      </div>
    </div>
  );
};

const QuizShortcutCard: React.FC<{
  title: string;
  subtitle: string;
  icon: React.ReactNode;
  onClick: () => void;
}> = ({ title, subtitle, icon, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className="group rounded-[20px] bg-surface border border-outline shadow-card p-4 text-left flex flex-col gap-3 hover:border-primary/55 hover:shadow-card-hover hover:-translate-y-0.5 active:scale-[0.99] transition-all duration-150"
  >
    <div className="w-11 h-11 rounded-[14px] bg-primary-container border border-primary/15 text-on-primary-container flex items-center justify-center group-hover:bg-accent group-hover:text-on-accent group-hover:border-transparent transition-all duration-150">
      {icon}
    </div>
    <div>
      <div className="font-display font-bold text-[15px] text-on-surface truncate">
        {title}
      </div>
      <div className="text-xs text-on-surface-variant mt-0.5">{subtitle}</div>
    </div>
  </button>
);
