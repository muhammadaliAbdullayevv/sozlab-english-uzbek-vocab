import React, { useState } from 'react';
import { HelpCircle, Play } from 'lucide-react';
import {
  WordDetailBottomSheet,
  WordInspectorPanel,
  WordListItem,
} from '../components/CommonComponents';
import { TopBar } from '../components/TopBar';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { TtsAccent } from '../types/vocab';
import { speakEnglish } from '../utils/pronunciation';

export const DeckDetailScreen: React.FC<{
  deckId: number;
  onBack: () => void;
  onStudyDeck: (deckId: number) => void;
  onQuizDeck: (deckId: number) => void;
}> = ({ deckId, onBack, onStudyDeck, onQuizDeck }) => {
  const {
    decks,
    customDecks,
    preferences,
    getWordsInDeck,
    getWordById,
    getDeckIdsForWord,
    toggleBookmark,
    toggleWordInDeck,
    createCustomDeck,
  } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const [selectedWordId, setSelectedWordId] = useState<number | null>(null);
  const [mobileSheetWordId, setMobileSheetWordId] = useState<number | null>(null);

  const deck = decks.find((d) => d.id === deckId);
  const words = getWordsInDeck(deckId);
  const activeWord =
    (selectedWordId != null ? getWordById(selectedWordId) : undefined) ?? words[0];
  const mobileSheetWord =
    mobileSheetWordId != null ? getWordById(mobileSheetWordId) : undefined;

  const activeIndex = activeWord ? words.findIndex((w) => w.id === activeWord.id) : -1;
  const mobileIndex = mobileSheetWord
    ? words.findIndex((w) => w.id === mobileSheetWord.id)
    : -1;

  const title = !deck ? strings.navDecks : strings.isUzbek ? deck.titleUz : deck.titleEn;

  const handleSelectWord = (id: number) => {
    setSelectedWordId(id);
    if (window.innerWidth < 1024) {
      setMobileSheetWordId(id);
    }
  };

  const handleSpeak = (text: string, accent?: TtsAccent, slow = false) => {
    speakEnglish(text, accent ?? preferences.ttsAccent, slow);
  };

  const handleCreateListAndAdd = (wordId: number, listTitle: string) => {
    createCustomDeck(listTitle, '', wordId);
  };

  return (
    <div className="flex flex-col h-full bg-bg overflow-hidden">
      <TopBar
        title={title}
        subtitle={`${words.length} ${strings.wordsCount}`}
        onBack={onBack}
        showUtilityPills={false}
      />

      {/* Action Bar */}
      <div className="shrink-0 bg-bg border-b border-outline/70 z-10">
        <div className="max-w-7xl mx-auto px-4 lg:px-6 py-3 flex items-center gap-2.5">
          <button
            type="button"
            disabled={words.length === 0}
            onClick={() => onStudyDeck(deckId)}
            className="flex-1 sm:flex-none h-11 px-5 rounded-full bg-accent text-on-accent shadow-active font-bold text-sm inline-flex items-center justify-center gap-2 disabled:opacity-45 hover:bg-accent-hover active:scale-[0.98] transition-all whitespace-nowrap"
          >
            <Play className="w-4 h-4" fill="currentColor" />
            {strings.isUzbek ? 'Kartochkalar' : 'Flashcards'}
          </button>
          <button
            type="button"
            disabled={words.length < 3}
            onClick={() => onQuizDeck(deckId)}
            className="flex-1 sm:flex-none h-11 px-5 rounded-full bg-surface border border-outline shadow-card text-on-surface font-bold text-sm inline-flex items-center justify-center gap-2 disabled:opacity-45 hover:border-primary/50 active:scale-[0.98] transition-all whitespace-nowrap"
          >
            <HelpCircle className="w-4 h-4 text-primary" />
            {strings.isUzbek ? 'Test' : 'Quiz'}
          </button>
        </div>
      </div>

      {/* Split Workspace */}
      <div className="flex-1 min-h-0 flex overflow-hidden max-w-7xl w-full mx-auto">
        <div className="flex-1 min-w-0 overflow-y-auto thin-scrollbar overscroll-contain px-4 lg:px-6 py-4">
          {words.length === 0 ? (
            <div className="rounded-[22px] bg-surface border border-outline shadow-card p-8 text-center text-sm text-on-surface-variant">
              {strings.isUzbek
                ? "Bu ro'yxatda hali so'z yo'q. Lug'atdan so'z qo'shing."
                : 'No words in this list yet. Add words from the Dictionary.'}
            </div>
          ) : (
            <div className="flex flex-col gap-3 pb-6">
              {words.map((word) => (
                <WordListItem
                  key={word.id}
                  word={word}
                  isUzbekUi={strings.isUzbek}
                  isSelected={activeWord?.id === word.id}
                  onWordClick={handleSelectWord}
                  onSpeakText={(txt) => handleSpeak(txt)}
                  onBookmarkClick={toggleBookmark}
                />
              ))}
            </div>
          )}
        </div>

        {activeWord && (
          <aside className="hidden lg:flex lg:flex-col w-[400px] xl:w-[440px] shrink-0 border-l border-outline bg-surface overflow-hidden">
            <WordInspectorPanel
              word={activeWord}
              strings={strings}
              customDecks={customDecks}
              wordDeckIds={getDeckIdsForWord(activeWord.id)}
              positionLabel={
                activeIndex >= 0 ? `${activeIndex + 1} / ${words.length}` : undefined
              }
              hasPrev={activeIndex > 0}
              hasNext={activeIndex >= 0 && activeIndex < words.length - 1}
              onPrev={() => {
                if (activeIndex > 0) setSelectedWordId(words[activeIndex - 1].id);
              }}
              onNext={() => {
                if (activeIndex >= 0 && activeIndex < words.length - 1) {
                  setSelectedWordId(words[activeIndex + 1].id);
                }
              }}
              onSpeakText={handleSpeak}
              onToggleBookmark={() => toggleBookmark(activeWord.id)}
              onToggleDeckMembership={(targetDeckId, inDeck) =>
                toggleWordInDeck(targetDeckId, activeWord.id, inDeck)
              }
              onCreateListAndAdd={(listTitle) =>
                handleCreateListAndAdd(activeWord.id, listTitle)
              }
            />
          </aside>
        )}
      </div>

      {mobileSheetWord && (
        <WordDetailBottomSheet
          word={mobileSheetWord}
          strings={strings}
          customDecks={customDecks}
          wordDeckIds={getDeckIdsForWord(mobileSheetWord.id)}
          positionLabel={
            mobileIndex >= 0 ? `${mobileIndex + 1} / ${words.length}` : undefined
          }
          hasPrev={mobileIndex > 0}
          hasNext={mobileIndex >= 0 && mobileIndex < words.length - 1}
          onPrev={() => {
            if (mobileIndex > 0) {
              const prevId = words[mobileIndex - 1].id;
              setSelectedWordId(prevId);
              setMobileSheetWordId(prevId);
            }
          }}
          onNext={() => {
            if (mobileIndex >= 0 && mobileIndex < words.length - 1) {
              const nextId = words[mobileIndex + 1].id;
              setSelectedWordId(nextId);
              setMobileSheetWordId(nextId);
            }
          }}
          onDismiss={() => setMobileSheetWordId(null)}
          onSpeakText={handleSpeak}
          onToggleBookmark={() => toggleBookmark(mobileSheetWord.id)}
          onToggleDeckMembership={(targetDeckId, inDeck) =>
            toggleWordInDeck(targetDeckId, mobileSheetWord.id, inDeck)
          }
          onCreateListAndAdd={(listTitle) =>
            handleCreateListAndAdd(mobileSheetWord.id, listTitle)
          }
        />
      )}
    </div>
  );
};
