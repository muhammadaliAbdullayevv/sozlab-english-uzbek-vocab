import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  Bookmark,
  CheckCircle2,
  Gauge,
  RefreshCw,
  RotateCw,
  Volume2,
} from 'lucide-react';
import { CefrBadge } from '../components/CommonComponents';
import { formatIntervalShort, previewIntervals } from '../domain/fsrs';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { POS_LABELS, StudyRating, Word } from '../types/vocab';
import { speakEnglish } from '../utils/pronunciation';

export const FlashcardScreen: React.FC<{
  deckId?: number | null;
  onBack: () => void;
}> = ({ deckId = null, onBack }) => {
  const {
    preferences,
    getStudyQueue,
    getWordById,
    recordFlashcardReview,
    toggleBookmark,
  } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const [queue, setQueue] = useState<Word[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [isFlipped, setIsFlipped] = useState(false);
  const [completedCount, setCompletedCount] = useState(0);
  const [easyOrGoodCount, setEasyOrGoodCount] = useState(0);
  const [xpEarned, setXpEarned] = useState(0);
  const [isFinished, setIsFinished] = useState(false);

  const loadSession = useCallback(() => {
    const words = getStudyQueue(deckId, 15);
    setQueue(words);
    setCurrentIndex(0);
    setIsFlipped(false);
    setCompletedCount(0);
    setEasyOrGoodCount(0);
    setXpEarned(0);
    setIsFinished(words.length === 0);
  }, [deckId, getStudyQueue]);

  useEffect(() => {
    loadSession();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [deckId]);

  const currentQueued = queue[currentIndex];
  const currentWord = currentQueued
    ? (getWordById(currentQueued.id) ?? currentQueued)
    : undefined;

  const intervalLabels = useMemo(() => {
    if (!currentWord) return {} as Record<StudyRating, string>;
    const previews = previewIntervals(currentWord.progress, currentWord.id, Date.now());
    return {
      [StudyRating.AGAIN]: formatIntervalShort(previews[StudyRating.AGAIN], strings.isUzbek),
      [StudyRating.HARD]: formatIntervalShort(previews[StudyRating.HARD], strings.isUzbek),
      [StudyRating.GOOD]: formatIntervalShort(previews[StudyRating.GOOD], strings.isUzbek),
      [StudyRating.EASY]: formatIntervalShort(previews[StudyRating.EASY], strings.isUzbek),
    };
  }, [currentWord, strings.isUzbek]);

  const handleRating = useCallback(
    (rating: StudyRating) => {
      if (!currentWord) return;
      recordFlashcardReview(currentWord.id, rating);
      const gain =
        rating === StudyRating.AGAIN
          ? 2
          : rating === StudyRating.HARD
            ? 4
            : rating === StudyRating.GOOD
              ? 6
              : 8;

      const nextIdx = currentIndex + 1;
      setCompletedCount((c) => c + 1);
      if (rating === StudyRating.GOOD || rating === StudyRating.EASY) {
        setEasyOrGoodCount((c) => c + 1);
      }
      setXpEarned((x) => x + gain);
      setIsFlipped(false);
      if (nextIdx >= queue.length) {
        setIsFinished(true);
      } else {
        setCurrentIndex(nextIdx);
      }
    },
    [currentWord, currentIndex, queue.length, recordFlashcardReview]
  );

  // Keyboard ergonomics for desktop learners
  useEffect(() => {
    if (isFinished || !currentWord) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) {
        return;
      }
      if (e.code === 'Space') {
        e.preventDefault();
        setIsFlipped((f) => !f);
      } else if (e.key.toLowerCase() === 'a') {
        speakEnglish(currentWord.english, preferences.ttsAccent, false);
      } else if (isFlipped) {
        if (e.key === '1') handleRating(StudyRating.AGAIN);
        else if (e.key === '2') handleRating(StudyRating.HARD);
        else if (e.key === '3') handleRating(StudyRating.GOOD);
        else if (e.key === '4') handleRating(StudyRating.EASY);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [isFinished, currentWord, isFlipped, handleRating, preferences.ttsAccent]);

  const isBookmarked = currentWord?.progress?.isBookmarked === true;
  const progressPct =
    queue.length > 0 ? Math.round((currentIndex / queue.length) * 100) : 0;

  return (
    <div className="flex flex-col h-full bg-bg overflow-hidden">
      {/* Non-scrolling Top Header */}
      <header className="shrink-0 bg-surface border-b border-outline z-10">
        <div className="max-w-2xl mx-auto px-3 sm:px-4 h-14 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back"
            className="min-w-[40px] min-h-[40px] rounded-xl flex items-center justify-center text-on-surface hover:bg-surface-variant transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>

          {/* Centered Progress Bar + Counter */}
          {!isFinished && queue.length > 0 ? (
            <div className="flex-1 flex items-center gap-3 max-w-sm">
              <div className="flex-1 h-2 rounded-full bg-surface-variant overflow-hidden">
                <div
                  className="h-full bg-primary rounded-full transition-all duration-300"
                  style={{ width: `${progressPct}%` }}
                />
              </div>
              <span className="font-mono tabular-nums text-xs font-semibold text-on-surface-variant whitespace-nowrap">
                {currentIndex + 1} / {queue.length}
              </span>
            </div>
          ) : (
            <h1 className="font-display text-base font-bold text-on-surface">
              {strings.learnNewWords}
            </h1>
          )}

          {!isFinished && currentWord ? (
            <button
              type="button"
              onClick={() => toggleBookmark(currentWord.id)}
              aria-label="Bookmark"
              className={`min-w-[40px] min-h-[40px] rounded-xl flex items-center justify-center transition-colors ${
                isBookmarked
                  ? 'text-tertiary bg-tertiary-container/40'
                  : 'text-on-surface-variant hover:bg-surface-variant'
              }`}
            >
              <Bookmark className="w-5 h-5" fill={isBookmarked ? 'currentColor' : 'none'} />
            </button>
          ) : (
            <div className="w-10" />
          )}
        </div>
      </header>

      {/* Main Study Stage */}
      {isFinished ? (
        <div className="flex-1 min-h-0 overflow-y-auto px-4 py-8">
          <div className="max-w-md mx-auto flex flex-col items-center text-center gap-5 animate-fade-in">
            <div className="w-16 h-16 rounded-2xl bg-success/12 text-success flex items-center justify-center">
              <CheckCircle2 className="w-9 h-9" />
            </div>
            <div className="flex flex-col gap-1">
              <h2 className="font-display text-2xl font-bold text-on-surface">
                {strings.sessionComplete}
              </h2>
              <p className="text-sm text-on-surface-variant">
                {strings.isUzbek
                  ? "Ajoyib natija! So'zlar FSRS jadvaliga saqlandi."
                  : 'Great work! Your reviews are scheduled with FSRS.'}
              </p>
            </div>

            <div className="w-full rounded-2xl bg-surface border border-outline p-5 grid grid-cols-3 gap-2">
              <div>
                <div className="font-mono tabular-nums text-2xl font-bold text-on-surface">
                  {completedCount}
                </div>
                <div className="text-xs text-on-surface-variant mt-0.5">
                  {strings.isUzbek ? 'Kartochka' : 'Reviewed'}
                </div>
              </div>
              <div className="border-x border-outline">
                <div className="font-mono tabular-nums text-2xl font-bold text-primary">
                  {easyOrGoodCount}
                </div>
                <div className="text-xs text-on-surface-variant mt-0.5">
                  {strings.isUzbek ? 'Esda qoldi' : 'Recalled'}
                </div>
              </div>
              <div>
                <div className="font-mono tabular-nums text-2xl font-bold text-success">
                  +{xpEarned}
                </div>
                <div className="text-xs text-on-surface-variant mt-0.5">XP</div>
              </div>
            </div>

            <div className="w-full flex flex-col gap-2.5 pt-2">
              <button
                type="button"
                onClick={onBack}
                className="w-full h-12 rounded-xl bg-primary text-on-primary font-semibold text-sm hover:bg-primary-hover active:scale-[0.98] transition-all duration-150"
              >
                {strings.isUzbek ? 'Bosh sahifaga' : 'Done'}
              </button>
              <button
                type="button"
                onClick={loadSession}
                className="w-full h-12 rounded-xl border border-outline bg-surface text-on-surface font-semibold text-sm inline-flex items-center justify-center gap-2 hover:bg-surface-variant active:scale-[0.98] transition-all duration-150"
              >
                <RefreshCw className="w-4 h-4" />
                {strings.isUzbek ? 'Yana mashq qilish' : 'Practice More'}
              </button>
            </div>
          </div>
        </div>
      ) : currentWord ? (
        <>
          {/* Center Card Container — cleanly isolated from footer dock */}
          <div className="flex-1 min-h-0 overflow-y-auto px-4 py-5 flex items-center justify-center">
            <div
              key={currentWord.id}
              className="w-full max-w-xl perspective-1200 animate-fade-in"
            >
              <div
                role="button"
                tabIndex={0}
                onClick={() => setIsFlipped((f) => !f)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    setIsFlipped((f) => !f);
                  }
                }}
                className={`relative w-full h-[380px] sm:h-[430px] transition-transform duration-400 ease-[cubic-bezier(0.22,1,0.36,1)] transform-style-3d cursor-pointer select-none ${
                  isFlipped ? 'rotate-y-180' : ''
                }`}
              >
                {/* FRONT FACE */}
                <div
                  className={`absolute inset-0 backface-hidden rounded-3xl bg-surface border border-outline shadow-sm p-6 sm:p-8 flex flex-col items-center justify-between text-center overflow-hidden ${
                    isFlipped ? 'pointer-events-none' : ''
                  }`}
                >
                  <div className="flex items-center gap-2 text-xs text-on-surface-variant">
                    <CefrBadge level={currentWord.cefrLevel} />
                    <span aria-hidden="true">·</span>
                    <span>
                      {strings.isUzbek
                        ? POS_LABELS[currentWord.partOfSpeech].uz
                        : POS_LABELS[currentWord.partOfSpeech].en}
                    </span>
                  </div>

                  <div className="flex flex-col items-center gap-3 my-auto">
                    <div className="font-display text-3xl sm:text-5xl font-bold text-on-surface tracking-tight">
                      {currentWord.english}
                    </div>
                    {currentWord.ipaUs && (
                      <div className="font-mono text-sm sm:text-base text-on-surface-variant">
                        {currentWord.ipaUs}
                      </div>
                    )}
                    <div className="flex items-center gap-2 mt-3">
                      <button
                        type="button"
                        onClick={(e) => {
                          e.stopPropagation();
                          speakEnglish(currentWord.english, preferences.ttsAccent, false);
                        }}
                        className="h-10 px-4 rounded-xl bg-primary-container text-on-primary-container font-semibold text-sm inline-flex items-center gap-2 hover:opacity-90 active:scale-95 transition-all"
                      >
                        <Volume2 className="w-4 h-4" />
                        {strings.listenNormal}
                      </button>
                      <button
                        type="button"
                        aria-label={strings.slowAudio}
                        onClick={(e) => {
                          e.stopPropagation();
                          speakEnglish(currentWord.english, preferences.ttsAccent, true);
                        }}
                        className="h-10 px-3 rounded-xl bg-surface-subtle border border-outline text-on-surface-variant hover:text-on-surface hover:bg-surface-variant inline-flex items-center gap-1.5 text-xs font-mono font-medium active:scale-95 transition-all"
                      >
                        <Gauge className="w-3.5 h-3.5" />
                        0.75x
                      </button>
                    </div>
                  </div>

                  <div className="inline-flex items-center gap-1.5 text-xs text-on-surface-variant">
                    <RotateCw className="w-3.5 h-3.5" />
                    <span>{strings.flipHint}</span>
                  </div>
                </div>

                {/* BACK FACE */}
                <div
                  className={`absolute inset-0 backface-hidden rotate-y-180 rounded-3xl bg-surface border border-primary/35 shadow-sm p-6 sm:p-8 flex flex-col justify-center items-center text-center overflow-y-auto thin-scrollbar ${
                    !isFlipped ? 'pointer-events-none' : ''
                  }`}
                >
                  <div className="text-base font-medium text-on-surface-variant">
                    {currentWord.english}
                  </div>
                  <div className="font-display text-3xl sm:text-4xl font-bold text-primary mt-1.5 tracking-tight">
                    {currentWord.uzbekLatin}
                  </div>

                  {(currentWord.definitionEn || currentWord.definitionUz) && (
                    <div className="mt-4 max-w-md flex flex-col gap-1">
                      {currentWord.definitionEn && (
                        <p className="text-[15px] leading-relaxed text-on-surface">
                          {currentWord.definitionEn}
                        </p>
                      )}
                      {currentWord.definitionUz && (
                        <p className="text-sm text-on-surface-variant">
                          {currentWord.definitionUz}
                        </p>
                      )}
                    </div>
                  )}

                  {currentWord.exampleEn && (
                    <div className="w-full max-w-md mt-5 rounded-2xl bg-surface-subtle border border-outline p-3.5 text-left flex flex-col gap-1">
                      <p className="text-sm italic text-on-surface leading-relaxed">
                        “{currentWord.exampleEn}”
                      </p>
                      {currentWord.exampleUz && (
                        <p className="text-xs text-on-surface-variant leading-relaxed">
                          {currentWord.exampleUz}
                        </p>
                      )}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>

          {/* Dedicated Bottom Action Dock — NEVER overlaps the card */}
          <footer className="shrink-0 bg-surface border-t border-outline px-4 py-3.5 z-10">
            <div className="max-w-xl mx-auto">
              {!isFlipped ? (
                <button
                  type="button"
                  onClick={() => setIsFlipped(true)}
                  className="w-full h-12 rounded-xl bg-primary text-on-primary font-semibold text-base hover:bg-primary-hover active:scale-[0.99] transition-all duration-150"
                >
                  {strings.isUzbek ? "Javobni ko'rish" : 'Show Answer'}
                </button>
              ) : (
                <div className="grid grid-cols-4 gap-2">
                  <RatingButton
                    label={strings.again}
                    interval={intervalLabels[StudyRating.AGAIN] ?? ''}
                    hotkey="1"
                    colorClass="bg-red-50 text-red-700 border-red-200/80 hover:bg-red-100 dark:bg-red-950/50 dark:text-red-300 dark:border-red-900/60 dark:hover:bg-red-950/80"
                    onClick={() => handleRating(StudyRating.AGAIN)}
                  />
                  <RatingButton
                    label={strings.hard}
                    interval={intervalLabels[StudyRating.HARD] ?? ''}
                    hotkey="2"
                    colorClass="bg-amber-50 text-amber-800 border-amber-200/80 hover:bg-amber-100 dark:bg-amber-950/50 dark:text-amber-300 dark:border-amber-900/60 dark:hover:bg-amber-950/80"
                    onClick={() => handleRating(StudyRating.HARD)}
                  />
                  <RatingButton
                    label={strings.good}
                    interval={intervalLabels[StudyRating.GOOD] ?? ''}
                    hotkey="3"
                    colorClass="bg-teal-50 text-teal-800 border-teal-200/80 hover:bg-teal-100 dark:bg-teal-950/50 dark:text-teal-300 dark:border-teal-900/60 dark:hover:bg-teal-950/80"
                    onClick={() => handleRating(StudyRating.GOOD)}
                  />
                  <RatingButton
                    label={strings.easy}
                    interval={intervalLabels[StudyRating.EASY] ?? ''}
                    hotkey="4"
                    colorClass="bg-emerald-50 text-emerald-800 border-emerald-200/80 hover:bg-emerald-100 dark:bg-emerald-950/50 dark:text-emerald-300 dark:border-emerald-900/60 dark:hover:bg-emerald-950/80"
                    onClick={() => handleRating(StudyRating.EASY)}
                  />
                </div>
              )}
            </div>
          </footer>
        </>
      ) : null}
    </div>
  );
};

const RatingButton: React.FC<{
  label: string;
  interval: string;
  hotkey: string;
  colorClass: string;
  onClick: () => void;
}> = ({ label, interval, hotkey, colorClass, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className={`relative h-14 rounded-xl border flex flex-col items-center justify-center px-1 active:scale-[0.97] transition-all duration-150 ${colorClass}`}
  >
    <span className="hidden sm:block absolute top-1 right-1.5 font-mono text-[10px] opacity-55">
      {hotkey}
    </span>
    <span className="text-sm font-bold leading-tight">{label}</span>
    {interval && (
      <span className="font-mono text-[11px] opacity-85 mt-0.5 leading-none">
        {interval}
      </span>
    )}
  </button>
);
