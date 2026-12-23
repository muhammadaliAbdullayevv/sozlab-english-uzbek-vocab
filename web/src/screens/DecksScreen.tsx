import React, { useMemo, useState } from 'react';
import { Bookmark, ChevronRight, Folder, Plus, Trash2 } from 'lucide-react';
import {
  CefrBadge,
  WordDetailBottomSheet,
  WordInspectorPanel,
  WordListItem,
} from '../components/CommonComponents';
import { TopBar } from '../components/TopBar';
import { getUiStrings } from '../i18n/strings';
import { useSozLab } from '../store/SozLabContext';
import { CefrLevel, Deck, PartOfSpeech, TtsAccent } from '../types/vocab';
import { speakEnglish } from '../utils/pronunciation';

export const DecksScreen: React.FC<{
  onOpenDeck: (deckId: number) => void;
  onOpenStats: () => void;
  onOpenSettings: () => void;
}> = ({ onOpenDeck, onOpenStats, onOpenSettings }) => {
  const {
    words,
    preferences,
    curatedDecks,
    customDecks,
    getWordById,
    getDeckIdsForWord,
    toggleBookmark,
    toggleWordInDeck,
    createCustomDeck,
    deleteCustomDeck,
    createCustomWord,
  } = useSozLab();
  const strings = getUiStrings(preferences.uiLanguage);

  const [selectedTab, setSelectedTab] = useState<'saved' | 'curated' | 'mine'>('saved');
  const [showCreateList, setShowCreateList] = useState(false);
  const [showAddWord, setShowAddWord] = useState(false);
  const [selectedWordId, setSelectedWordId] = useState<number | null>(null);
  const [mobileSheetWordId, setMobileSheetWordId] = useState<number | null>(null);

  const bookmarkedWords = useMemo(
    () =>
      words
        .filter((w) => w.progress?.isBookmarked)
        .sort((a, b) => a.english.localeCompare(b.english)),
    [words]
  );

  const activeSavedWord =
    (selectedWordId != null
      ? bookmarkedWords.find((w) => w.id === selectedWordId)
      : undefined) ?? bookmarkedWords[0];

  const mobileSheetWord =
    mobileSheetWordId != null ? getWordById(mobileSheetWordId) : undefined;

  const activeIndex = activeSavedWord
    ? bookmarkedWords.findIndex((w) => w.id === activeSavedWord.id)
    : -1;
  const mobileIndex = mobileSheetWord
    ? bookmarkedWords.findIndex((w) => w.id === mobileSheetWord.id)
    : -1;

  const handleSelectSavedWord = (id: number) => {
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

  return (
    <div className="flex flex-col h-full overflow-hidden bg-bg">
      <TopBar
        title={strings.isUzbek ? 'Saqlangan' : 'Favorites'}
        onOpenStats={onOpenStats}
        onOpenSettings={onOpenSettings}
      />

      {/* Clean Pill Switcher + Add Word */}
      <div className="shrink-0 bg-bg border-b border-outline/60 z-10">
        <div className="max-w-7xl mx-auto px-4 lg:px-6 py-3 flex flex-wrap items-center justify-between gap-3">
          <div className="inline-grid grid-cols-3 p-1 rounded-full bg-surface-subtle border border-outline w-full sm:w-auto sm:min-w-[360px] gap-1">
            <button
              type="button"
              onClick={() => setSelectedTab('saved')}
              className={`h-9 px-3.5 rounded-full text-xs sm:text-sm font-semibold transition-all duration-150 whitespace-nowrap ${
                selectedTab === 'saved'
                  ? 'bg-accent text-on-accent shadow-active'
                  : 'text-on-surface-variant hover:text-on-surface'
              }`}
            >
              {strings.isUzbek
                ? `Sevimli (${bookmarkedWords.length})`
                : `Saved (${bookmarkedWords.length})`}
            </button>
            <button
              type="button"
              onClick={() => setSelectedTab('curated')}
              className={`h-9 px-3.5 rounded-full text-xs sm:text-sm font-semibold transition-all duration-150 whitespace-nowrap ${
                selectedTab === 'curated'
                  ? 'bg-accent text-on-accent shadow-active'
                  : 'text-on-surface-variant hover:text-on-surface'
              }`}
            >
              {strings.isUzbek ? "To'plamlar" : 'Decks'}
            </button>
            <button
              type="button"
              onClick={() => setSelectedTab('mine')}
              className={`h-9 px-3.5 rounded-full text-xs sm:text-sm font-semibold transition-all duration-150 whitespace-nowrap ${
                selectedTab === 'mine'
                  ? 'bg-accent text-on-accent shadow-active'
                  : 'text-on-surface-variant hover:text-on-surface'
              }`}
            >
              {strings.myListsTab}
            </button>
          </div>

          <button
            type="button"
            onClick={() => setShowAddWord(true)}
            className="w-full sm:w-auto h-10 px-4 rounded-full bg-surface border border-outline shadow-card text-on-surface font-semibold text-sm inline-flex items-center justify-center gap-1.5 hover:bg-primary-container/60 active:scale-[0.98] transition-all whitespace-nowrap"
          >
            <Plus className="w-4 h-4 text-primary" />
            {strings.addCustomWord}
          </button>
        </div>
      </div>

      {/* Body */}
      {selectedTab === 'saved' ? (
        <div className="flex-1 min-h-0 flex overflow-hidden max-w-7xl w-full mx-auto">
          <div className="flex-1 min-w-0 overflow-y-auto thin-scrollbar overscroll-contain px-4 lg:px-6 py-4 pb-8 animate-fade-in">
            {bookmarkedWords.length === 0 ? (
              <div className="rounded-[22px] bg-surface border border-outline shadow-card p-8 text-center flex flex-col items-center gap-2 max-w-xl mx-auto mt-4">
                <div className="w-12 h-12 rounded-full bg-tertiary-container text-gold flex items-center justify-center mb-1">
                  <Bookmark className="w-5 h-5" />
                </div>
                <p className="font-display text-base font-bold text-on-surface">
                  {strings.isUzbek ? "Hali saqlangan so'zlar yo'q" : 'No favorite words yet'}
                </p>
                <p className="text-sm text-on-surface-variant max-w-sm">
                  {strings.isUzbek
                    ? "Qidiruv bo'limida istalgan so'zdagi belgi tugmasini bosing — ular shu yerda ko'rinadi."
                    : 'Tap the bookmark icon on any word in Search to save it here for quick review.'}
                </p>
              </div>
            ) : (
              <div className="flex flex-col gap-3">
                {bookmarkedWords.map((word) => (
                  <WordListItem
                    key={word.id}
                    word={word}
                    isUzbekUi={strings.isUzbek}
                    isSelected={activeSavedWord?.id === word.id}
                    onWordClick={handleSelectSavedWord}
                    onSpeakText={(txt) => handleSpeak(txt)}
                    onBookmarkClick={toggleBookmark}
                  />
                ))}
              </div>
            )}
          </div>

          {/* Consistent Desktop Right-Hand Word Inspector (matches Search & Deck Detail) */}
          {activeSavedWord && (
            <aside className="hidden lg:flex lg:flex-col w-[400px] xl:w-[440px] shrink-0 border-l border-outline bg-surface overflow-hidden">
              <WordInspectorPanel
                word={activeSavedWord}
                strings={strings}
                customDecks={customDecks}
                wordDeckIds={getDeckIdsForWord(activeSavedWord.id)}
                positionLabel={
                  activeIndex >= 0
                    ? `${activeIndex + 1} / ${bookmarkedWords.length}`
                    : undefined
                }
                hasPrev={activeIndex > 0}
                hasNext={activeIndex >= 0 && activeIndex < bookmarkedWords.length - 1}
                onPrev={() => {
                  if (activeIndex > 0) {
                    setSelectedWordId(bookmarkedWords[activeIndex - 1].id);
                  }
                }}
                onNext={() => {
                  if (activeIndex >= 0 && activeIndex < bookmarkedWords.length - 1) {
                    setSelectedWordId(bookmarkedWords[activeIndex + 1].id);
                  }
                }}
                onSpeakText={handleSpeak}
                onToggleBookmark={() => toggleBookmark(activeSavedWord.id)}
                onToggleDeckMembership={(deckId, inDeck) =>
                  toggleWordInDeck(deckId, activeSavedWord.id, inDeck)
                }
                onCreateListAndAdd={(title) =>
                  handleCreateListAndAdd(activeSavedWord.id, title)
                }
              />
            </aside>
          )}
        </div>
      ) : (
        <div className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain">
          <div className="max-w-7xl mx-auto px-4 lg:px-6 py-4 pb-8 animate-fade-in">
            {selectedTab === 'curated' && (
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
                {curatedDecks.map((deck) => (
                  <DeckCard
                    key={deck.id}
                    deck={deck}
                    isUzbek={strings.isUzbek}
                    wordsLabel={strings.wordsCount}
                    masteredLabel={strings.masteredLabel}
                    onClick={() => onOpenDeck(deck.id)}
                  />
                ))}
              </div>
            )}

            {selectedTab === 'mine' && (
              <div className="flex flex-col gap-4">
                <button
                  type="button"
                  onClick={() => setShowCreateList(true)}
                  className="rounded-[22px] bg-primary-container/70 border border-dashed border-primary/45 shadow-card p-4 flex items-center justify-center gap-2 text-on-primary-container font-bold text-sm hover:bg-primary-container transition-colors"
                >
                  <Plus className="w-4.5 h-4.5" />
                  {strings.newList}
                </button>

                {customDecks.length > 0 && (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3.5">
                    {customDecks.map((deck) => (
                      <DeckCard
                        key={deck.id}
                        deck={deck}
                        isUzbek={strings.isUzbek}
                        wordsLabel={strings.wordsCount}
                        masteredLabel={strings.masteredLabel}
                        onClick={() => onOpenDeck(deck.id)}
                        onDelete={() => deleteCustomDeck(deck.id)}
                      />
                    ))}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}

      {mobileSheetWord && (
        <WordDetailBottomSheet
          word={mobileSheetWord}
          strings={strings}
          customDecks={customDecks}
          wordDeckIds={getDeckIdsForWord(mobileSheetWord.id)}
          positionLabel={
            mobileIndex >= 0
              ? `${mobileIndex + 1} / ${bookmarkedWords.length}`
              : undefined
          }
          hasPrev={mobileIndex > 0}
          hasNext={mobileIndex >= 0 && mobileIndex < bookmarkedWords.length - 1}
          onPrev={() => {
            if (mobileIndex > 0) {
              const prevId = bookmarkedWords[mobileIndex - 1].id;
              setSelectedWordId(prevId);
              setMobileSheetWordId(prevId);
            }
          }}
          onNext={() => {
            if (mobileIndex >= 0 && mobileIndex < bookmarkedWords.length - 1) {
              const nextId = bookmarkedWords[mobileIndex + 1].id;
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
          onCreateListAndAdd={(title) =>
            handleCreateListAndAdd(mobileSheetWord.id, title)
          }
        />
      )}

      {showCreateList && (
        <CreateListDialog
          isUzbek={strings.isUzbek}
          onDismiss={() => setShowCreateList(false)}
          onCreate={(title, desc) => {
            createCustomDeck(title, desc);
            setShowCreateList(false);
          }}
        />
      )}

      {showAddWord && (
        <AddCustomWordDialog
          isUzbek={strings.isUzbek}
          customDecks={customDecks}
          onDismiss={() => setShowAddWord(false)}
          onSave={(params) => {
            createCustomWord(params);
            setShowAddWord(false);
          }}
        />
      )}
    </div>
  );
};

const DeckCard: React.FC<{
  deck: Deck;
  isUzbek: boolean;
  wordsLabel: string;
  masteredLabel: string;
  onClick: () => void;
  onDelete?: () => void;
}> = ({ deck, isUzbek, wordsLabel, masteredLabel, onClick, onDelete }) => {
  const desc = isUzbek ? deck.descriptionUz : deck.descriptionEn;
  const progress =
    deck.wordCount > 0 ? Math.round((deck.masteredCount / deck.wordCount) * 100) : 0;

  return (
    <div
      role="button"
      tabIndex={0}
      onClick={onClick}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onClick();
        }
      }}
      className="group w-full rounded-[22px] bg-surface border border-outline shadow-card p-4.5 flex flex-col gap-2.5 cursor-pointer hover:border-outline-strong hover:shadow-card-hover transition-all duration-150"
    >
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2.5 min-w-0">
          {deck.cefrLevel ? (
            <CefrBadge level={deck.cefrLevel} />
          ) : (
            <div className="w-8 h-8 rounded-full bg-primary-container text-primary flex items-center justify-center shrink-0">
              <Folder className="w-4 h-4" />
            </div>
          )}
          <span className="font-display font-bold text-base text-on-surface truncate">
            {isUzbek ? deck.titleUz : deck.titleEn}
          </span>
        </div>
        {onDelete ? (
          <button
            type="button"
            aria-label="Delete list"
            onClick={(e) => {
              e.stopPropagation();
              onDelete();
            }}
            className="min-w-[36px] min-h-[36px] rounded-full flex items-center justify-center text-on-surface-variant hover:text-error hover:bg-surface-variant transition-colors"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        ) : (
          <ChevronRight className="w-4 h-4 text-on-surface-variant group-hover:text-primary group-hover:translate-x-0.5 transition-all shrink-0" />
        )}
      </div>

      {desc && (
        <p className="text-sm text-on-surface-variant line-clamp-2 leading-snug">{desc}</p>
      )}

      <div className="mt-auto pt-1 flex flex-col gap-2">
        <div className="w-full h-1.5 rounded-full bg-surface-variant overflow-hidden">
          <div
            className="h-full bg-primary rounded-full transition-all duration-300"
            style={{ width: `${progress}%` }}
          />
        </div>

        <div className="flex items-center justify-between text-xs font-mono tabular-nums">
          <span className="text-on-surface-variant">
            {deck.wordCount} {wordsLabel}
          </span>
          <span className="font-bold text-primary">
            {deck.masteredCount} {masteredLabel}
          </span>
        </div>
      </div>
    </div>
  );
};

const CreateListDialog: React.FC<{
  isUzbek: boolean;
  onDismiss: () => void;
  onCreate: (title: string, description: string) => void;
}> = ({ isUzbek, onDismiss, onCreate }) => {
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');

  return (
    <div
      className="fixed inset-0 z-50 bg-black/45 backdrop-blur-[2px] flex items-center justify-center p-4"
      onClick={onDismiss}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-modal-pop w-full max-w-md rounded-[26px] bg-surface border border-outline p-6 flex flex-col gap-4 shadow-2xl"
      >
        <h2 className="font-display text-lg font-bold text-on-surface">
          {isUzbek ? "Yangi ro'yxat yaratish" : 'Create Custom List'}
        </h2>
        <div className="flex flex-col gap-3">
          <input
            type="text"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder={isUzbek ? "Ro'yxat nomi" : 'List name'}
            autoFocus
            className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
          />
          <input
            type="text"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            placeholder={isUzbek ? 'Izoh (ixtiyoriy)' : 'Description (optional)'}
            className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
          />
        </div>
        <div className="flex justify-end gap-2 pt-1">
          <button
            type="button"
            onClick={onDismiss}
            className="h-10 px-4 rounded-full text-sm font-semibold text-on-surface-variant hover:bg-surface-variant transition-colors"
          >
            {isUzbek ? 'Bekor qilish' : 'Cancel'}
          </button>
          <button
            type="button"
            disabled={!title.trim()}
            onClick={() => onCreate(title, description)}
            className="h-10 px-5 rounded-full text-sm font-bold bg-accent text-on-accent shadow-active hover:bg-accent-hover disabled:opacity-45 transition-all"
          >
            {isUzbek ? 'Yaratish' : 'Create'}
          </button>
        </div>
      </div>
    </div>
  );
};

const AddCustomWordDialog: React.FC<{
  isUzbek: boolean;
  customDecks: Deck[];
  onDismiss: () => void;
  onSave: (params: {
    english: string;
    uzbekLatin: string;
    partOfSpeech: PartOfSpeech;
    cefrLevel: CefrLevel;
    definitionEn: string;
    exampleEn: string;
    exampleUz: string;
    targetDeckId: number | null;
  }) => void;
}> = ({ isUzbek, customDecks, onDismiss, onSave }) => {
  const [english, setEnglish] = useState('');
  const [uzbek, setUzbek] = useState('');
  const [exampleEn, setExampleEn] = useState('');
  const [selectedDeckId, setSelectedDeckId] = useState<number | null>(
    customDecks[0]?.id ?? null
  );

  return (
    <div
      className="fixed inset-0 z-50 bg-black/45 backdrop-blur-[2px] flex items-center justify-center p-4"
      onClick={onDismiss}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        className="animate-modal-pop w-full max-w-md rounded-[26px] bg-surface border border-outline p-6 flex flex-col gap-4 shadow-2xl"
      >
        <h2 className="font-display text-lg font-bold text-on-surface">
          {isUzbek ? "Yangi so'z qo'shish" : 'Add Custom Word'}
        </h2>
        <div className="flex flex-col gap-3">
          <input
            type="text"
            value={english}
            onChange={(e) => setEnglish(e.target.value)}
            placeholder={isUzbek ? "Inglizcha so'z" : 'English word'}
            autoFocus
            className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
          />
          <input
            type="text"
            value={uzbek}
            onChange={(e) => setUzbek(e.target.value)}
            placeholder={isUzbek ? "O'zbekcha tarjima" : 'Uzbek translation'}
            className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
          />
          <input
            type="text"
            value={exampleEn}
            onChange={(e) => setExampleEn(e.target.value)}
            placeholder={isUzbek ? 'Misol gap (ixtiyoriy)' : 'Example sentence (optional)'}
            className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
          />
          {customDecks.length > 0 && (
            <select
              value={selectedDeckId ?? ''}
              onChange={(e) =>
                setSelectedDeckId(e.target.value ? Number(e.target.value) : null)
              }
              className="w-full h-12 px-4 rounded-2xl bg-surface-subtle border border-outline text-on-surface focus:outline-none focus:border-primary text-sm"
            >
              <option value="">{isUzbek ? "Ro'yxatsiz" : 'No custom list'}</option>
              {customDecks.map((d) => (
                <option key={d.id} value={d.id}>
                  {d.titleEn}
                </option>
              ))}
            </select>
          )}
        </div>
        <div className="flex justify-end gap-2 pt-1">
          <button
            type="button"
            onClick={onDismiss}
            className="h-10 px-4 rounded-full text-sm font-semibold text-on-surface-variant hover:bg-surface-variant transition-colors"
          >
            {isUzbek ? 'Bekor qilish' : 'Cancel'}
          </button>
          <button
            type="button"
            disabled={!english.trim() || !uzbek.trim()}
            onClick={() =>
              onSave({
                english,
                uzbekLatin: uzbek,
                partOfSpeech: PartOfSpeech.NOUN,
                cefrLevel: CefrLevel.B1,
                definitionEn: '',
                exampleEn,
                exampleUz: '',
                targetDeckId: selectedDeckId,
              })
            }
            className="h-10 px-5 rounded-full text-sm font-bold bg-accent text-on-accent shadow-active hover:bg-accent-hover disabled:opacity-45 transition-all"
          >
            {isUzbek ? 'Saqlash' : 'Save'}
          </button>
        </div>
      </div>
    </div>
  );
};
