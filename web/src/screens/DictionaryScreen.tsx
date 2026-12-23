import React, { useEffect, useMemo, useRef, useState } from 'react';
import { Mic, MicOff, RotateCcw, Search, X } from 'lucide-react';
import {
  WordDetailBottomSheet,
  WordInspectorPanel,
  WordListItem,
} from '../components/CommonComponents';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { CEFR_ORDER, CefrLevel, TtsAccent } from '../types/vocab';
import { speakEnglish } from '../utils/pronunciation';

interface SpeechRecognitionLike {
  lang: string;
  interimResults: boolean;
  maxAlternatives: number;
  onresult: ((event: { results: ArrayLike<ArrayLike<{ transcript: string }>> }) => void) | null;
  onerror: (() => void) | null;
  onend: (() => void) | null;
  start: () => void;
  stop: () => void;
}

export const DictionaryScreen: React.FC<{
  initialBookmarkedOnly?: boolean;
}> = ({ initialBookmarkedOnly = false }) => {
  const {
    words,
    customDecks,
    preferences,
    getWordById,
    getDeckIdsForWord,
    toggleBookmark,
    toggleWordInDeck,
    createCustomDeck,
  } = useSozLab();

  const strings = getUiStrings(preferences.uiLanguage);
  const searchInputRef = useRef<HTMLInputElement | null>(null);
  const recognitionRef = useRef<SpeechRecognitionLike | null>(null);

  const [query, setQuery] = useState('');
  const [selectedCefr, setSelectedCefr] = useState<CefrLevel | null>(null);
  const [bookmarkedOnly, setBookmarkedOnly] = useState(initialBookmarkedOnly);
  const [selectedWordId, setSelectedWordId] = useState<number | null>(null);
  const [mobileSheetWordId, setMobileSheetWordId] = useState<number | null>(null);
  const [isListening, setIsListening] = useState(false);

  // Press "/" anywhere on desktop to focus search immediately
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (
        e.key === '/' &&
        document.activeElement?.tagName !== 'INPUT' &&
        document.activeElement?.tagName !== 'TEXTAREA'
      ) {
        e.preventDefault();
        searchInputRef.current?.focus();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      recognitionRef.current?.stop();
    };
  }, []);

  const handleVoiceSearch = () => {
    if (isListening) {
      recognitionRef.current?.stop();
      setIsListening(false);
      return;
    }

    const win = window as unknown as {
      SpeechRecognition?: new () => SpeechRecognitionLike;
      webkitSpeechRecognition?: new () => SpeechRecognitionLike;
    };
    const SpeechRec = win.SpeechRecognition || win.webkitSpeechRecognition;

    if (!SpeechRec) {
      searchInputRef.current?.focus();
      return;
    }

    try {
      const rec = new SpeechRec();
      rec.lang = 'en-US';
      rec.interimResults = false;
      rec.maxAlternatives = 1;
      rec.onresult = (event) => {
        const transcript = event.results?.[0]?.[0]?.transcript?.trim();
        if (transcript) {
          setQuery(transcript);
        }
      };
      rec.onerror = () => setIsListening(false);
      rec.onend = () => setIsListening(false);
      recognitionRef.current = rec;
      setIsListening(true);
      rec.start();
    } catch {
      setIsListening(false);
      searchInputRef.current?.focus();
    }
  };

  const hasFilters = query.trim() !== '' || selectedCefr !== null || bookmarkedOnly;

  const { filteredWords, totalMatched } = useMemo(() => {
    const q = query.trim().toLowerCase();
    const matched = words.filter((w) => {
      if (bookmarkedOnly && !w.progress?.isBookmarked) return false;
      if (selectedCefr && w.cefrLevel !== selectedCefr) return false;
      if (!q) return true;
      return (
        w.english.toLowerCase().includes(q) ||
        w.uzbekLatin.toLowerCase().includes(q) ||
        w.definitionEn.toLowerCase().includes(q) ||
        w.definitionUz.toLowerCase().includes(q)
      );
    });

    if (!q) {
      const alphabetical = [...matched].sort((a, b) =>
        a.english.localeCompare(b.english)
      );
      return { filteredWords: alphabetical.slice(0, 150), totalMatched: matched.length };
    }

    const sorted = [...matched].sort((a, b) => {
      const rank = (w: typeof a) => {
        const en = w.english.toLowerCase();
        const uz = w.uzbekLatin.toLowerCase();
        if (en === q) return 0;
        if (uz === q) return 1;
        if (en.startsWith(q)) return 2;
        if (uz.startsWith(q)) return 3;
        return 4;
      };
      return rank(a) - rank(b) || a.english.localeCompare(b.english);
    });

    return { filteredWords: sorted.slice(0, 200), totalMatched: sorted.length };
  }, [words, query, selectedCefr, bookmarkedOnly]);

  const activeInspectorWord =
    (selectedWordId != null ? getWordById(selectedWordId) : undefined) ??
    filteredWords[0];

  const mobileSheetWord =
    mobileSheetWordId != null ? getWordById(mobileSheetWordId) : undefined;

  const activeIndex = activeInspectorWord
    ? filteredWords.findIndex((w) => w.id === activeInspectorWord.id)
    : -1;
  const mobileIndex = mobileSheetWord
    ? filteredWords.findIndex((w) => w.id === mobileSheetWord.id)
    : -1;

  const handleSelectWord = (id: number) => {
    setSelectedWordId(id);
    if (window.innerWidth < 1024) {
      setMobileSheetWordId(id);
    }
  };

  const handleSpeak = (text: string, accent?: TtsAccent, slow = false) => {
    speakEnglish(text, accent ?? preferences.ttsAccent, slow);
  };

  const handleCreateListAndAdd = (wordId: number, title: string) => {
    createCustomDeck(title, '', wordId);
  };

  const resetFilters = () => {
    setQuery('');
    setSelectedCefr(null);
    setBookmarkedOnly(false);
  };

  return (
    <div className="flex flex-col h-full overflow-hidden bg-bg">
      {/* Split Workspace: Clean Photo-Matched Search + Alphabetical List (Left) | Desktop Inspector (Right) */}
      <div className="flex-1 min-h-0 flex overflow-hidden max-w-7xl w-full mx-auto">
        {/* Left Dictionary Column */}
        <div className="flex-1 min-w-0 flex flex-col overflow-hidden">
          {/* Pure Photo Header: Search Pill + 6 CEFR Level Pills — zero top-bar clutter */}
          <div className="shrink-0 px-4 lg:px-6 pt-5 pb-3.5 flex flex-col gap-4 bg-bg z-10">
            {/* 1. Spacious Rounded Pill Search Bar with Circular Gold Voice Button */}
            <div className="relative flex items-center">
              <Search className="w-[22px] h-[22px] text-on-surface absolute left-5 pointer-events-none stroke-[2]" />
              <input
                ref={searchInputRef}
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder={
                  strings.isUzbek
                    ? "Inglizcha so'z qidiring..."
                    : 'Search for an English word...'
                }
                className="w-full h-[58px] pl-14 pr-24 rounded-full bg-surface border border-outline shadow-search-pill text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary/60 focus:ring-2 focus:ring-primary/15 transition-all text-[16px]"
              />
              <div className="absolute right-2 flex items-center gap-1">
                {query && (
                  <button
                    type="button"
                    onClick={() => {
                      setQuery('');
                      searchInputRef.current?.focus();
                    }}
                    aria-label="Clear search"
                    className="w-9 h-9 rounded-full flex items-center justify-center text-on-surface-variant hover:text-on-surface hover:bg-surface-subtle transition-colors"
                  >
                    <X className="w-4.5 h-4.5" />
                  </button>
                )}
                <button
                  type="button"
                  onClick={handleVoiceSearch}
                  aria-label={strings.isUzbek ? 'Ovozli qidiruv' : 'Voice search'}
                  title={strings.isUzbek ? 'Ovozli qidiruv' : 'Voice search'}
                  className={`w-11 h-11 rounded-full flex items-center justify-center active:scale-95 transition-all shadow-xs ${
                    isListening
                      ? 'bg-again text-white animate-pulse'
                      : 'bg-gradient-to-b from-[#E5B74E] to-[#D49C28] border border-[#C38D1F]/35 text-[#05382B] hover:brightness-105'
                  }`}
                >
                  {isListening ? (
                    <MicOff className="w-5 h-5" />
                  ) : (
                    <Mic className="w-5 h-5 stroke-[2.2]" />
                  )}
                </button>
              </div>
            </div>

            {/* 2. Exact 6 Individual Rounded CEFR Level Pills: All | A1 | A2 | B1 | B2 | C1 */}
            <div className="grid grid-cols-6 gap-2">
              <button
                type="button"
                onClick={() => setSelectedCefr(null)}
                className={`h-10 rounded-full text-[14px] font-semibold border transition-all duration-150 whitespace-nowrap ${
                  selectedCefr === null
                    ? 'bg-accent text-on-accent border-transparent shadow-active'
                    : 'bg-surface-subtle border-outline text-on-surface hover:bg-primary-container/60'
                }`}
              >
                {strings.isUzbek ? 'Barcha' : 'All'}
              </button>
              {CEFR_ORDER.map((level) => {
                const active = selectedCefr === level;
                return (
                  <button
                    key={level}
                    type="button"
                    onClick={() => setSelectedCefr(active ? null : level)}
                    className={`h-10 rounded-full text-[14px] font-semibold border transition-all duration-150 whitespace-nowrap ${
                      active
                        ? 'bg-accent text-on-accent border-transparent shadow-active'
                        : 'bg-surface-subtle border-outline text-on-surface hover:bg-primary-container/60'
                    }`}
                  >
                    {level}
                  </button>
                );
              })}
            </div>
          </div>

          {/* Scrollable Alphabetical Word List Feed */}
          <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain px-4 lg:px-6 pt-1 pb-6">
            <div className="flex flex-col gap-3">
              {filteredWords.length === 0 ? (
                <div className="rounded-[22px] bg-surface border border-outline shadow-card p-8 text-center flex flex-col items-center gap-2 mt-2">
                  <p className="font-display text-base font-bold text-on-surface">
                    {strings.isUzbek ? "So'z topilmadi" : 'No matching words found'}
                  </p>
                  <p className="text-sm text-on-surface-variant">
                    {strings.isUzbek
                      ? "Boshqa so'z yoki darajani sinab ko'ring."
                      : 'Try a different keyword or clear your filter.'}
                  </p>
                  {hasFilters && (
                    <button
                      type="button"
                      onClick={resetFilters}
                      className="mt-2 h-10 px-5 rounded-full bg-accent text-on-accent shadow-active text-sm font-bold inline-flex items-center gap-1.5 hover:bg-accent-hover transition-all"
                    >
                      <RotateCcw className="w-3.5 h-3.5" />
                      {strings.isUzbek ? 'Filtrlarni tozalash' : 'Clear filters'}
                    </button>
                  )}
                </div>
              ) : (
                <>
                  {filteredWords.map((word) => (
                    <WordListItem
                      key={word.id}
                      word={word}
                      isUzbekUi={strings.isUzbek}
                      isSelected={activeInspectorWord?.id === word.id}
                      onWordClick={handleSelectWord}
                      onSpeakText={(txt) => handleSpeak(txt)}
                      onBookmarkClick={toggleBookmark}
                    />
                  ))}
                  {totalMatched > filteredWords.length && (
                    <p className="text-center text-xs text-on-surface-variant pt-2 pb-1">
                      {strings.isUzbek
                        ? `${filteredWords.length} / ${totalMatched.toLocaleString()} ta so'z ko'rsatilmoqda — qidiruv orqali tez toping.`
                        : `Showing ${filteredWords.length} of ${totalMatched.toLocaleString()} words — search to jump directly.`}
                    </p>
                  )}
                </>
              )}
            </div>
          </div>
        </div>

        {/* Desktop Right-Hand Word Inspector Panel (sticky utility bar + prev/next stepping) */}
        {activeInspectorWord && (
          <aside className="hidden lg:flex lg:flex-col w-[400px] xl:w-[440px] shrink-0 border-l border-outline bg-surface overflow-hidden">
            <WordInspectorPanel
              word={activeInspectorWord}
              strings={strings}
              customDecks={customDecks}
              wordDeckIds={getDeckIdsForWord(activeInspectorWord.id)}
              positionLabel={
                activeIndex >= 0
                  ? `${activeIndex + 1} / ${filteredWords.length}`
                  : undefined
              }
              hasPrev={activeIndex > 0}
              hasNext={activeIndex >= 0 && activeIndex < filteredWords.length - 1}
              onPrev={() => {
                if (activeIndex > 0) setSelectedWordId(filteredWords[activeIndex - 1].id);
              }}
              onNext={() => {
                if (activeIndex >= 0 && activeIndex < filteredWords.length - 1) {
                  setSelectedWordId(filteredWords[activeIndex + 1].id);
                }
              }}
              onSpeakText={handleSpeak}
              onToggleBookmark={() => toggleBookmark(activeInspectorWord.id)}
              onToggleDeckMembership={(deckId, inDeck) =>
                toggleWordInDeck(deckId, activeInspectorWord.id, inDeck)
              }
              onCreateListAndAdd={(title) =>
                handleCreateListAndAdd(activeInspectorWord.id, title)
              }
            />
          </aside>
        )}
      </div>

      {/* Mobile / Tablet Bottom Sheet */}
      {mobileSheetWord && (
        <WordDetailBottomSheet
          word={mobileSheetWord}
          strings={strings}
          customDecks={customDecks}
          wordDeckIds={getDeckIdsForWord(mobileSheetWord.id)}
          positionLabel={
            mobileIndex >= 0 ? `${mobileIndex + 1} / ${filteredWords.length}` : undefined
          }
          hasPrev={mobileIndex > 0}
          hasNext={mobileIndex >= 0 && mobileIndex < filteredWords.length - 1}
          onPrev={() => {
            if (mobileIndex > 0) {
              const prevId = filteredWords[mobileIndex - 1].id;
              setSelectedWordId(prevId);
              setMobileSheetWordId(prevId);
            }
          }}
          onNext={() => {
            if (mobileIndex >= 0 && mobileIndex < filteredWords.length - 1) {
              const nextId = filteredWords[mobileIndex + 1].id;
              setSelectedWordId(nextId);
              setMobileSheetWordId(nextId);
            }
          }}
          onDismiss={() => setMobileSheetWordId(null)}
          onSpeakText={handleSpeak}
          onToggleBookmark={() => toggleBookmark(mobileSheetWord.id)}
          onToggleDeckMembership={(deckId, inDeck) =>
            toggleWordInDeck(deckId, mobileSheetWord.id, inDeck)
          }
          onCreateListAndAdd={(title) => handleCreateListAndAdd(mobileSheetWord.id, title)}
        />
      )}
    </div>
  );
};
