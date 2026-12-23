import React, { useCallback, useEffect, useState } from 'react';
import {
  ArrowLeft,
  Check,
  CheckCircle2,
  Gauge,
  Grid2x2,
  Headphones,
  HelpCircle,
  Keyboard,
  RefreshCw,
  Volume2,
  X,
  XCircle,
} from 'lucide-react';
import {
  generateQuizQuestions,
  isTypingAnswerCorrect,
  QuizQuestion,
  shuffleArray,
} from '../domain/quizGenerator';
import { useSozLab } from '../store/SozLabContext';
import { AppLanguage, QuizMode, Word } from '../types/vocab';
import { speakEnglish } from '../utils/pronunciation';

export const QuizSetupScreen: React.FC<{
  onBack: () => void;
  onSelectMode: (mode: QuizMode) => void;
}> = ({ onBack, onSelectMode }) => {
  const { preferences } = useSozLab();
  const isUzbek = preferences.uiLanguage === AppLanguage.UZBEK;

  const modes = [
    {
      mode: QuizMode.MULTIPLE_CHOICE,
      title: isUzbek ? "Ko'p tanlovli test" : 'Multiple Choice',
      subtitle: isUzbek
        ? "EN ↔ UZ to'g'ri tarjimani toping"
        : 'Pick the right EN ↔ UZ translation',
      Icon: HelpCircle,
    },
    {
      mode: QuizMode.TYPING,
      title: isUzbek ? 'Yozma mashq' : 'Typing & Spelling',
      subtitle: isUzbek
        ? 'Tarjimani klaviaturada yozing'
        : 'Type translations with typo tolerance',
      Icon: Keyboard,
    },
    {
      mode: QuizMode.MATCHING,
      title: isUzbek ? 'Juftliklarni moslash' : 'Matching Pairs',
      subtitle: isUzbek
        ? "Inglizcha va o'zbekcha so'zlarni ulang"
        : 'Tap and pair English & Uzbek words',
      Icon: Grid2x2,
    },
    {
      mode: QuizMode.LISTENING,
      title: isUzbek ? 'Eshitib tushunish' : 'Listening Quiz',
      subtitle: isUzbek
        ? "Talaffuzni tinglab ma'nosini toping"
        : 'Hear English audio and select meaning',
      Icon: Headphones,
    },
  ];

  return (
    <div className="flex flex-col h-full bg-bg overflow-hidden">
      <header className="shrink-0 bg-surface border-b border-outline z-10">
        <div className="max-w-2xl mx-auto px-3 sm:px-4 h-14 flex items-center gap-2">
          <button
            type="button"
            onClick={onBack}
            aria-label="Back"
            className="min-w-[40px] min-h-[40px] rounded-xl flex items-center justify-center text-on-surface hover:bg-surface-variant transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <h1 className="font-display text-lg font-bold text-on-surface">
            {isUzbek ? 'Test turini tanlang' : 'Choose Quiz Mode'}
          </h1>
        </div>
      </header>

      <div className="flex-1 min-h-0 overflow-y-auto px-4 py-6">
        <div className="max-w-2xl mx-auto grid grid-cols-1 sm:grid-cols-2 gap-3 animate-fade-in">
          {modes.map(({ mode, title, subtitle, Icon }) => (
            <button
              key={mode}
              type="button"
              onClick={() => onSelectMode(mode)}
              className="rounded-2xl bg-surface border border-outline p-5 flex flex-col gap-3 text-left hover:border-primary/60 hover:-translate-y-0.5 active:scale-[0.99] transition-all duration-150"
            >
              <div className="w-11 h-11 rounded-xl bg-primary-container text-on-primary-container flex items-center justify-center shrink-0">
                <Icon className="w-5 h-5" />
              </div>
              <div>
                <div className="font-display font-bold text-base text-on-surface">
                  {title}
                </div>
                <div className="text-sm text-on-surface-variant mt-0.5 leading-snug">
                  {subtitle}
                </div>
              </div>
            </button>
          ))}
        </div>
      </div>
    </div>
  );
};

interface MatchingState {
  leftWords: Word[];
  rightWords: Word[];
  selectedLeftId: number | null;
  selectedRightId: number | null;
  matchedIds: Set<number>;
  errorPair: [number, number] | null;
}

const EMPTY_MATCHING: MatchingState = {
  leftWords: [],
  rightWords: [],
  selectedLeftId: null,
  selectedRightId: null,
  matchedIds: new Set(),
  errorPair: null,
};

function initMatching(q: QuizQuestion | undefined): MatchingState {
  if (!q || q.type !== 'MATCHING') return EMPTY_MATCHING;
  return {
    leftWords: shuffleArray(q.pairs),
    rightWords: shuffleArray(q.pairs),
    selectedLeftId: null,
    selectedRightId: null,
    matchedIds: new Set(),
    errorPair: null,
  };
}

export const QuizSessionScreen: React.FC<{
  mode: QuizMode;
  deckId?: number | null;
  onBack: () => void;
}> = ({ mode, deckId = null, onBack }) => {
  const { preferences, getQuizWordsAndPool, recordQuizSession } = useSozLab();
  const isUzbek = preferences.uiLanguage === AppLanguage.UZBEK;

  const [questions, setQuestions] = useState<QuizQuestion[]>([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [selectedOptionIndex, setSelectedOptionIndex] = useState<number | null>(null);
  const [typingInput, setTypingInput] = useState('');
  const [revealedHintLength, setRevealedHintLength] = useState(0);
  const [answerSubmitted, setAnswerSubmitted] = useState(false);
  const [lastAnswerCorrect, setLastAnswerCorrect] = useState<boolean | null>(null);
  const [matchingState, setMatchingState] = useState<MatchingState>(EMPTY_MATCHING);
  const [results, setResults] = useState<Array<{ word: Word; correct: boolean }>>([]);
  const [xpEarned, setXpEarned] = useState(0);
  const [isFinished, setIsFinished] = useState(false);

  const startQuiz = useCallback(() => {
    const { targets, pool } = getQuizWordsAndPool(deckId, 10);
    const generated = generateQuizQuestions(mode, targets, pool, 8);
    setQuestions(generated);
    setCurrentIndex(0);
    setSelectedOptionIndex(null);
    setTypingInput('');
    setRevealedHintLength(0);
    setAnswerSubmitted(false);
    setLastAnswerCorrect(null);
    setMatchingState(initMatching(generated[0]));
    setResults([]);
    setXpEarned(0);
    setIsFinished(generated.length === 0);

    if (generated[0]?.type === 'LISTENING') {
      speakEnglish(generated[0].targetWord.english, preferences.ttsAccent, false);
    }
  }, [deckId, getQuizWordsAndPool, mode, preferences.ttsAccent]);

  useEffect(() => {
    startQuiz();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [mode, deckId]);

  const currentQuestion = questions[currentIndex];

  const handleSelectOption = (idx: number) => {
    if (answerSubmitted || !currentQuestion) return;
    if (currentQuestion.type !== 'MULTIPLE_CHOICE' && currentQuestion.type !== 'LISTENING')
      return;
    const isCorrect = idx === currentQuestion.correctIndex;
    setSelectedOptionIndex(idx);
    setAnswerSubmitted(true);
    setLastAnswerCorrect(isCorrect);
    setResults((prev) => [
      ...prev,
      { word: currentQuestion.targetWord, correct: isCorrect },
    ]);
    setXpEarned((x) => x + (isCorrect ? 8 : 2));
  };

  const handleRevealHint = () => {
    if (!currentQuestion || currentQuestion.type !== 'TYPING' || answerSubmitted) return;
    const nextLen = Math.min(currentQuestion.expectedAnswer.length, revealedHintLength + 1);
    setRevealedHintLength(nextLen);
    setTypingInput(currentQuestion.expectedAnswer.slice(0, nextLen));
  };

  const handleSubmitTyping = (e?: React.FormEvent) => {
    e?.preventDefault();
    if (answerSubmitted || !currentQuestion || currentQuestion.type !== 'TYPING') return;
    if (!typingInput.trim()) return;
    const correct = isTypingAnswerCorrect(typingInput, currentQuestion.expectedAnswer);
    setAnswerSubmitted(true);
    setLastAnswerCorrect(correct);
    setResults((prev) => [...prev, { word: currentQuestion.targetWord, correct }]);
    setXpEarned((x) => x + (correct ? 10 : 2));
  };

  const tryResolveMatching = (nextState: MatchingState) => {
    const { selectedLeftId: left, selectedRightId: right } = nextState;
    if (
      left == null ||
      right == null ||
      !currentQuestion ||
      currentQuestion.type !== 'MATCHING'
    ) {
      setMatchingState(nextState);
      return;
    }

    if (left === right) {
      const nextMatched = new Set(nextState.matchedIds);
      nextMatched.add(left);
      const allMatched = nextMatched.size >= currentQuestion.pairs.length;
      const matchedWord = currentQuestion.pairs.find((w) => w.id === left);
      setMatchingState({
        ...nextState,
        selectedLeftId: null,
        selectedRightId: null,
        matchedIds: nextMatched,
        errorPair: null,
      });
      if (matchedWord) {
        setResults((prev) => [...prev, { word: matchedWord, correct: true }]);
      }
      setXpEarned((x) => x + 5);
      if (allMatched) {
        setAnswerSubmitted(true);
        setLastAnswerCorrect(true);
      }
    } else {
      setMatchingState({
        ...nextState,
        selectedLeftId: null,
        selectedRightId: null,
        errorPair: [left, right],
      });
    }
  };

  const handleSelectLeft = (wordId: number) => {
    if (matchingState.matchedIds.has(wordId)) return;
    tryResolveMatching({ ...matchingState, selectedLeftId: wordId, errorPair: null });
  };

  const handleSelectRight = (wordId: number) => {
    if (matchingState.matchedIds.has(wordId)) return;
    tryResolveMatching({ ...matchingState, selectedRightId: wordId, errorPair: null });
  };

  const handleNext = useCallback(() => {
    const nextIdx = currentIndex + 1;
    if (nextIdx >= questions.length) {
      recordQuizSession(
        results.map((r) => ({ wordId: r.word.id, correct: r.correct })),
        xpEarned
      );
      setIsFinished(true);
    } else {
      const nextQ = questions[nextIdx];
      setCurrentIndex(nextIdx);
      setSelectedOptionIndex(null);
      setTypingInput('');
      setRevealedHintLength(0);
      setAnswerSubmitted(false);
      setLastAnswerCorrect(null);
      setMatchingState(initMatching(nextQ));
      if (nextQ.type === 'LISTENING') {
        speakEnglish(nextQ.targetWord.english, preferences.ttsAccent, false);
      }
    }
  }, [currentIndex, questions, recordQuizSession, results, xpEarned, preferences.ttsAccent]);

  const progressPct =
    questions.length > 0 ? Math.round(((currentIndex + 1) / questions.length) * 100) : 0;

  return (
    <div className="flex flex-col h-full bg-bg overflow-hidden">
      {/* Non-scrolling Top Bar */}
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

          {!isFinished && questions.length > 0 ? (
            <div className="flex-1 flex items-center gap-3 max-w-sm">
              <div className="flex-1 h-2 rounded-full bg-surface-variant overflow-hidden">
                <div
                  className="h-full bg-primary rounded-full transition-all duration-300"
                  style={{ width: `${progressPct}%` }}
                />
              </div>
              <span className="font-mono tabular-nums text-xs font-semibold text-on-surface-variant whitespace-nowrap">
                {currentIndex + 1} / {questions.length}
              </span>
            </div>
          ) : (
            <h1 className="font-display text-base font-bold text-on-surface">
              {isUzbek ? 'Test' : 'Quiz'}
            </h1>
          )}

          <div className="font-mono tabular-nums text-xs font-semibold text-primary whitespace-nowrap min-w-[44px] text-right">
            +{xpEarned} XP
          </div>
        </div>
      </header>

      {/* Scrollable Question Stage */}
      <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar px-4 py-5">
        <div className="max-w-xl mx-auto">
          {isFinished ? (
            <QuizSummaryView
              results={results}
              xpEarned={xpEarned}
              isUzbek={isUzbek}
              onRetry={startQuiz}
              onDone={onBack}
            />
          ) : currentQuestion ? (
            <div key={currentIndex} className="flex flex-col gap-4 animate-fade-in">
              {currentQuestion.type === 'MULTIPLE_CHOICE' && (
                <div className="flex flex-col gap-3">
                  <div className="rounded-3xl bg-surface border border-outline p-7 text-center">
                    <div className="font-display text-2xl sm:text-3xl font-bold text-on-surface tracking-tight">
                      {currentQuestion.prompt}
                    </div>
                    {currentQuestion.subtitle && (
                      <div className="font-mono text-sm text-on-surface-variant mt-2">
                        {currentQuestion.subtitle}
                      </div>
                    )}
                  </div>
                  <div className="flex flex-col gap-2.5">
                    {currentQuestion.options.map((option, idx) => (
                      <OptionCard
                        key={option}
                        index={idx}
                        text={option}
                        isSelected={selectedOptionIndex === idx}
                        isCorrectOption={idx === currentQuestion.correctIndex}
                        submitted={answerSubmitted}
                        onClick={() => handleSelectOption(idx)}
                      />
                    ))}
                  </div>
                </div>
              )}

              {currentQuestion.type === 'LISTENING' && (
                <div className="flex flex-col gap-3">
                  <div className="rounded-3xl bg-surface border border-outline p-6 flex flex-col items-center text-center gap-3.5">
                    <button
                      type="button"
                      onClick={() =>
                        speakEnglish(
                          currentQuestion.targetWord.english,
                          preferences.ttsAccent,
                          false
                        )
                      }
                      aria-label="Play audio"
                      className="w-16 h-16 rounded-2xl bg-primary text-on-primary flex items-center justify-center hover:bg-primary-hover active:scale-95 transition-all"
                    >
                      <Volume2 className="w-7 h-7" />
                    </button>
                    <p className="text-sm font-medium text-on-surface-variant">
                      {isUzbek
                        ? "So'zni tinglang va to'g'ri variantni tanlang"
                        : 'Listen and choose the matching word'}
                    </p>
                    <button
                      type="button"
                      onClick={() =>
                        speakEnglish(
                          currentQuestion.targetWord.english,
                          preferences.ttsAccent,
                          true
                        )
                      }
                      className="h-9 px-3.5 rounded-xl bg-surface-subtle border border-outline text-xs font-semibold text-on-surface inline-flex items-center gap-1.5 hover:bg-surface-variant transition-colors"
                    >
                      <Gauge className="w-3.5 h-3.5 text-on-surface-variant" />
                      {isUzbek ? 'Sekinroq (0.75x)' : 'Play Slowly (0.75x)'}
                    </button>
                  </div>

                  <div className="flex flex-col gap-2.5">
                    {currentQuestion.options.map((option, idx) => (
                      <OptionCard
                        key={option}
                        index={idx}
                        text={option}
                        isSelected={selectedOptionIndex === idx}
                        isCorrectOption={idx === currentQuestion.correctIndex}
                        submitted={answerSubmitted}
                        onClick={() => handleSelectOption(idx)}
                      />
                    ))}
                  </div>
                </div>
              )}

              {currentQuestion.type === 'TYPING' && (
                <form onSubmit={handleSubmitTyping} className="flex flex-col gap-4">
                  <div className="rounded-3xl bg-surface border border-outline p-6 flex flex-col gap-1.5">
                    <div className="font-display text-2xl sm:text-3xl font-bold text-on-surface tracking-tight">
                      {currentQuestion.prompt}
                    </div>
                    {currentQuestion.subtitle && (
                      <div className="text-sm text-on-surface-variant leading-relaxed">
                        {currentQuestion.subtitle}
                      </div>
                    )}
                  </div>

                  <input
                    type="text"
                    value={typingInput}
                    onChange={(e) => setTypingInput(e.target.value)}
                    disabled={answerSubmitted}
                    autoFocus
                    placeholder={isUzbek ? 'Tarjimasini yozing...' : 'Type translation...'}
                    className="w-full h-12 px-4 rounded-xl bg-surface border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary text-base disabled:opacity-70"
                  />

                  {!answerSubmitted ? (
                    <div className="grid grid-cols-2 gap-2.5">
                      <button
                        type="button"
                        onClick={handleRevealHint}
                        className="h-11 rounded-xl border border-outline bg-surface text-on-surface font-semibold text-sm hover:bg-surface-variant active:scale-[0.98] transition-all"
                      >
                        {isUzbek ? 'Yordam (harf)' : 'Reveal Hint'}
                      </button>
                      <button
                        type="submit"
                        disabled={!typingInput.trim()}
                        className="h-11 rounded-xl bg-primary text-on-primary font-semibold text-sm disabled:opacity-45 hover:bg-primary-hover active:scale-[0.98] transition-all"
                      >
                        {isUzbek ? 'Tekshirish' : 'Check Answer'}
                      </button>
                    </div>
                  ) : (
                    <div
                      className={`rounded-2xl border p-4 flex items-center gap-3 text-sm font-semibold ${
                        lastAnswerCorrect
                          ? 'bg-emerald-50 border-emerald-200 text-emerald-800 dark:bg-emerald-950/40 dark:border-emerald-900 dark:text-emerald-300'
                          : 'bg-red-50 border-red-200 text-red-800 dark:bg-red-950/40 dark:border-red-900 dark:text-red-300'
                      }`}
                    >
                      {lastAnswerCorrect ? (
                        <CheckCircle2 className="w-5 h-5 shrink-0" />
                      ) : (
                        <XCircle className="w-5 h-5 shrink-0" />
                      )}
                      <span>
                        {lastAnswerCorrect
                          ? isUzbek
                            ? `To'g'ri! (${currentQuestion.expectedAnswer})`
                            : `Correct! (${currentQuestion.expectedAnswer})`
                          : isUzbek
                            ? `To'g'ri javob: ${currentQuestion.expectedAnswer}`
                            : `Correct answer: ${currentQuestion.expectedAnswer}`}
                      </span>
                    </div>
                  )}
                </form>
              )}

              {currentQuestion.type === 'MATCHING' && (
                <div className="flex flex-col gap-3.5">
                  <p className="text-sm font-medium text-on-surface-variant">
                    {isUzbek
                      ? "Inglizcha va o'zbekcha juftliklarni tanlang"
                      : 'Tap matching English and Uzbek pairs'}
                  </p>
                  <div className="grid grid-cols-2 gap-3">
                    <div className="flex flex-col gap-2.5">
                      {matchingState.leftWords.map((word) => {
                        const matched = matchingState.matchedIds.has(word.id);
                        const selected = matchingState.selectedLeftId === word.id;
                        const isErr = matchingState.errorPair?.[0] === word.id;
                        return (
                          <button
                            key={word.id}
                            type="button"
                            disabled={matched}
                            onClick={() => handleSelectLeft(word.id)}
                            className={`w-full min-h-[52px] rounded-xl px-3.5 py-3 text-left font-medium text-sm sm:text-base border transition-all duration-150 flex items-center justify-between gap-2 ${
                              matched
                                ? 'bg-emerald-50/70 border-emerald-300 text-emerald-800 dark:bg-emerald-950/30 dark:border-emerald-800 dark:text-emerald-300 opacity-75'
                                : isErr
                                  ? 'bg-red-50 border-red-400 text-red-800 dark:bg-red-950/40 dark:border-red-700 dark:text-red-300 animate-shake'
                                  : selected
                                    ? 'bg-primary-container border-primary text-on-primary-container font-semibold'
                                    : 'bg-surface border-outline text-on-surface hover:border-outline-strong'
                            }`}
                          >
                            <span className="truncate">{word.english}</span>
                            {matched && <Check className="w-4 h-4 shrink-0" />}
                          </button>
                        );
                      })}
                    </div>
                    <div className="flex flex-col gap-2.5">
                      {matchingState.rightWords.map((word) => {
                        const matched = matchingState.matchedIds.has(word.id);
                        const selected = matchingState.selectedRightId === word.id;
                        const isErr = matchingState.errorPair?.[1] === word.id;
                        return (
                          <button
                            key={word.id}
                            type="button"
                            disabled={matched}
                            onClick={() => handleSelectRight(word.id)}
                            className={`w-full min-h-[52px] rounded-xl px-3.5 py-3 text-left font-medium text-sm sm:text-base border transition-all duration-150 flex items-center justify-between gap-2 ${
                              matched
                                ? 'bg-emerald-50/70 border-emerald-300 text-emerald-800 dark:bg-emerald-950/30 dark:border-emerald-800 dark:text-emerald-300 opacity-75'
                                : isErr
                                  ? 'bg-red-50 border-red-400 text-red-800 dark:bg-red-950/40 dark:border-red-700 dark:text-red-300 animate-shake'
                                  : selected
                                    ? 'bg-primary-container border-primary text-on-primary-container font-semibold'
                                    : 'bg-surface border-outline text-on-surface hover:border-outline-strong'
                            }`}
                          >
                            <span className="truncate">{word.uzbekLatin}</span>
                            {matched && <Check className="w-4 h-4 shrink-0" />}
                          </button>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}
            </div>
          ) : null}
        </div>
      </div>

      {/* Dedicated Bottom Continue Bar when answered */}
      {!isFinished && answerSubmitted && (
        <footer className="shrink-0 bg-surface border-t border-outline px-4 py-3.5 z-10 animate-fade-in">
          <div className="max-w-xl mx-auto">
            <button
              type="button"
              onClick={handleNext}
              className="w-full h-12 rounded-xl bg-primary text-on-primary font-semibold text-base hover:bg-primary-hover active:scale-[0.99] transition-all duration-150"
            >
              {currentIndex + 1 >= questions.length
                ? isUzbek
                  ? "Natijani ko'rish"
                  : 'Finish Quiz'
                : isUzbek
                  ? 'Keyingi savol'
                  : 'Continue'}
            </button>
          </div>
        </footer>
      )}
    </div>
  );
};

const OptionCard: React.FC<{
  index: number;
  text: string;
  isSelected: boolean;
  isCorrectOption: boolean;
  submitted: boolean;
  onClick: () => void;
}> = ({ index, text, isSelected, isCorrectOption, submitted, onClick }) => {
  let cls =
    'bg-surface border-outline text-on-surface hover:border-primary/60 hover:bg-surface-subtle';
  let statusIcon: React.ReactNode = null;

  if (submitted) {
    if (isCorrectOption) {
      cls =
        'bg-emerald-50 border-emerald-500 text-emerald-900 dark:bg-emerald-950/45 dark:border-emerald-500 dark:text-emerald-200';
      statusIcon = <Check className="w-5 h-5 text-emerald-600 dark:text-emerald-400 shrink-0" />;
    } else if (isSelected) {
      cls =
        'bg-red-50 border-red-500 text-red-900 dark:bg-red-950/45 dark:border-red-500 dark:text-red-200';
      statusIcon = <X className="w-5 h-5 text-red-600 dark:text-red-400 shrink-0" />;
    } else {
      cls = 'bg-surface border-outline/50 text-on-surface-variant opacity-70';
    }
  }

  return (
    <button
      type="button"
      disabled={submitted}
      onClick={onClick}
      className={`w-full min-h-[54px] rounded-2xl px-4 py-3.5 text-left text-[15px] font-medium border flex items-center justify-between gap-3 active:scale-[0.99] transition-all duration-150 ${cls}`}
    >
      <span className="flex items-center gap-3 min-w-0">
        <span className="w-6 h-6 rounded-lg bg-surface-variant text-on-surface-variant font-mono text-xs font-semibold flex items-center justify-center shrink-0">
          {String.fromCharCode(65 + index)}
        </span>
        <span className="break-words">{text}</span>
      </span>
      {statusIcon}
    </button>
  );
};

const QuizSummaryView: React.FC<{
  results: Array<{ word: Word; correct: boolean }>;
  xpEarned: number;
  isUzbek: boolean;
  onRetry: () => void;
  onDone: () => void;
}> = ({ results, xpEarned, isUzbek, onRetry, onDone }) => {
  const total = results.length;
  const correct = results.filter((r) => r.correct).length;
  const accuracy = total > 0 ? Math.round((correct / total) * 100) : 0;
  const missedMap = new Map<number, Word>();
  for (const r of results) {
    if (!r.correct) missedMap.set(r.word.id, r.word);
  }
  const missed = Array.from(missedMap.values());

  return (
    <div className="flex flex-col gap-5 py-4 animate-fade-in">
      <div className="flex flex-col items-center text-center gap-2">
        <div className="w-16 h-16 rounded-2xl bg-success/12 text-success flex items-center justify-center">
          <CheckCircle2 className="w-9 h-9" />
        </div>
        <h2 className="font-display text-2xl font-bold text-on-surface mt-1">
          {isUzbek ? 'Test yakunlandi!' : 'Quiz Complete!'}
        </h2>
        <div className="flex items-center gap-3 font-mono tabular-nums text-sm font-semibold">
          <span className="text-on-surface">
            {correct}/{total} ({accuracy}%)
          </span>
          <span aria-hidden="true" className="text-outline-strong">
            ·
          </span>
          <span className="text-primary">+{xpEarned} XP</span>
        </div>
      </div>

      {missed.length > 0 && (
        <div className="flex flex-col gap-2">
          <h3 className="font-display text-sm font-bold text-on-surface">
            {isUzbek ? "Takrorlash kerak bo'lgan so'zlar" : 'Words to Review'}
          </h3>
          <div className="rounded-2xl bg-surface border border-outline divide-y divide-outline overflow-hidden">
            {missed.map((word) => (
              <div
                key={word.id}
                className="px-4 py-3 flex items-center justify-between gap-3 text-sm"
              >
                <span className="font-semibold text-on-surface">{word.english}</span>
                <span className="font-medium text-primary">{word.uzbekLatin}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="flex flex-col gap-2.5 pt-1">
        <button
          type="button"
          onClick={onDone}
          className="w-full h-12 rounded-xl bg-primary text-on-primary font-semibold text-sm hover:bg-primary-hover active:scale-[0.98] transition-all"
        >
          {isUzbek ? 'Tayyor' : 'Done'}
        </button>
        <button
          type="button"
          onClick={onRetry}
          className="w-full h-12 rounded-xl border border-outline bg-surface text-on-surface font-semibold text-sm inline-flex items-center justify-center gap-2 hover:bg-surface-variant active:scale-[0.98] transition-all"
        >
          <RefreshCw className="w-4 h-4" />
          {isUzbek ? 'Qayta urinish' : 'Try Again'}
        </button>
      </div>
    </div>
  );
};
