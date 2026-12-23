import React, { useEffect, useRef, useState } from 'react';
import {
  Bookmark,
  Check,
  ChevronLeft,
  ChevronRight,
  Copy,
  Gauge,
  ListPlus,
  Plus,
  Sparkles,
  Volume2,
  X,
} from 'lucide-react';
import { UiStrings } from '../i18n/strings';
import {
  CefrLevel,
  Deck,
  POS_LABELS,
  SrsState,
  TtsAccent,
  Word,
} from '../types/vocab';

export const CEFR_BADGE_CLASSES: Record<CefrLevel, string> = {
  [CefrLevel.A1]:
    'bg-[#DCEDE7] text-[#065540] border-[#C1DFD4] dark:bg-[#133128] dark:text-[#8BE0C3] dark:border-[#1E4A3D]',
  [CefrLevel.A2]:
    'bg-[#E4EFEA] text-[#0B5E4E] border-[#C9DFD6] dark:bg-[#122E2B] dark:text-[#7DD3C0] dark:border-[#1D4642]',
  [CefrLevel.B1]:
    'bg-[#F3E4BD] text-[#6E4D0E] border-[#E5CF95] dark:bg-[#2F2614] dark:text-[#F3D283] dark:border-[#4A3B1E]',
  [CefrLevel.B2]:
    'bg-[#EFE6D5] text-[#574931] border-[#DDD0B8] dark:bg-[#27231C] dark:text-[#DECAA7] dark:border-[#3D372B]',
  [CefrLevel.C1]:
    'bg-[#F5DFC4] text-[#7A4414] border-[#E8C79F] dark:bg-[#332215] dark:text-[#F4BE88] dark:border-[#4D331F]',
};

export const CefrBadge: React.FC<{ level: CefrLevel; className?: string }> = ({
  level,
  className = '',
}) => (
  <span
    className={`inline-flex items-center justify-center px-2 py-0.5 rounded-full border font-mono text-[11px] font-bold tracking-tight leading-none shrink-0 ${CEFR_BADGE_CLASSES[level]} ${className}`}
  >
    {level}
  </span>
);

export const WordListItem: React.FC<{
  word: Word;
  isUzbekUi: boolean;
  isSelected?: boolean;
  onWordClick: (wordId: number) => void;
  onSpeakText: (text: string) => void;
  onBookmarkClick: (wordId: number) => void;
}> = ({
  word,
  isSelected = false,
  onWordClick,
  onSpeakText,
  onBookmarkClick,
}) => {
  const isBookmarked = word.progress?.isBookmarked === true;

  return (
    <div
      onClick={() => onWordClick(word.id)}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onWordClick(word.id);
        }
      }}
      className={`group w-full rounded-[22px] border px-5 py-4 flex items-center justify-between gap-3 cursor-pointer transition-all duration-150 text-left shadow-card ${
        isSelected
          ? 'bg-primary-container/75 border-primary/40 shadow-card-hover'
          : 'bg-surface border-outline hover:border-outline-strong hover:shadow-card-hover'
      }`}
    >
      {/* Left Text Stack — 1:1 calm hierarchy from photo: Word -> IPA -> Uzbek */}
      <div className="flex-1 min-w-0 flex flex-col gap-0.5">
        <div className="font-display font-bold text-[20px] text-on-surface truncate leading-tight tracking-[-0.015em]">
          {word.english}
        </div>

        {word.ipaUs && (
          <div className="text-[14px] text-on-surface-variant truncate leading-snug mt-0.5">
            {word.ipaUs}
          </div>
        )}

        <div className="text-[15px] text-on-surface-variant truncate leading-snug mt-0.5">
          {word.uzbekLatin}
        </div>
      </div>

      {/* Right Action Pair — Soft circular speaker + crisp bookmark outline */}
      <div className="flex items-center gap-2.5 shrink-0">
        <button
          type="button"
          aria-label={`Pronounce ${word.english}`}
          onClick={(e) => {
            e.stopPropagation();
            onSpeakText(word.english);
          }}
          className="w-11 h-11 rounded-full bg-surface-variant hover:bg-gold-soft text-on-surface flex items-center justify-center active:scale-95 transition-all duration-150"
        >
          <Volume2 className="w-[20px] h-[20px]" />
        </button>

        <button
          type="button"
          aria-label={`Bookmark ${word.english}`}
          onClick={(e) => {
            e.stopPropagation();
            onBookmarkClick(word.id);
          }}
          className={`w-10 h-10 rounded-full flex items-center justify-center active:scale-95 transition-all duration-150 ${
            isBookmarked
              ? 'text-gold bg-tertiary-container/75'
              : 'text-on-surface hover:bg-surface-subtle'
          }`}
        >
          <Bookmark
            className="w-[21px] h-[21px] stroke-[2]"
            fill={isBookmarked ? 'currentColor' : 'none'}
          />
        </button>
      </div>
    </div>
  );
};

function formatNextReview(dueAtEpochMs: number, isUzbek: boolean): string {
  const diffMs = dueAtEpochMs - Date.now();
  if (diffMs <= 0) {
    return isUzbek ? 'Hozir takrorlash kerak' : 'Due now';
  }
  const hours = Math.round(diffMs / 3_600_000);
  if (hours < 24) {
    return isUzbek ? `${Math.max(1, hours)} soatdan keyin` : `In ${Math.max(1, hours)}h`;
  }
  const days = Math.round(diffMs / 86_400_000);
  return isUzbek ? `${days} kundan keyin` : `In ${days}d`;
}

export interface WordDetailViewProps {
  word: Word;
  strings: UiStrings;
  customDecks: Deck[];
  wordDeckIds: Set<number>;
  positionLabel?: string;
  hasPrev?: boolean;
  hasNext?: boolean;
  onPrev?: () => void;
  onNext?: () => void;
  onSpeakText: (text: string, accent?: TtsAccent, slow?: boolean) => void;
  onToggleBookmark: () => void;
  onToggleDeckMembership: (deckId: number, currentlyInDeck: boolean) => void;
  onCreateListAndAdd?: (title: string) => void;
  onClose?: () => void;
}

export const WordInspectorPanel: React.FC<WordDetailViewProps> = ({
  word,
  strings,
  customDecks,
  wordDeckIds,
  positionLabel,
  hasPrev = false,
  hasNext = false,
  onPrev,
  onNext,
  onSpeakText,
  onToggleBookmark,
  onToggleDeckMembership,
  onCreateListAndAdd,
  onClose,
}) => {
  const [copied, setCopied] = useState(false);
  const [addingList, setAddingList] = useState(false);
  const [newListName, setNewListName] = useState('');

  // Reset inline add-list state when switching words
  useEffect(() => {
    setCopied(false);
    setAddingList(false);
    setNewListName('');
  }, [word.id]);

  const isBookmarked = word.progress?.isBookmarked === true;
  const posLabel = strings.isUzbek
    ? POS_LABELS[word.partOfSpeech].uz
    : POS_LABELS[word.partOfSpeech].en;

  const progress = word.progress;
  const masteryLevel = Math.min(4, Math.max(0, progress?.masteryLevel ?? 0));
  const reps = progress?.reps ?? 0;
  const isMastered = masteryLevel >= 3;
  const isStarted = reps > 0 && progress?.srsState !== SrsState.NEW;

  const statusLabel = isMastered
    ? strings.isUzbek
      ? "O'zlashtirildi"
      : 'Mastered'
    : isStarted
      ? strings.isUzbek
        ? "O'rganilmoqda"
        : 'Learning'
      : strings.isUzbek
        ? "Yangi so'z"
        : 'New word';

  const statusBadgeClass = isMastered
    ? 'bg-primary-container text-on-primary-container border-primary/25'
    : isStarted
      ? 'bg-tertiary-container text-on-tertiary-container border-tertiary/30'
      : 'bg-surface-variant text-on-surface-variant border-outline';

  const handleCopy = () => {
    const text = `${word.english} — ${word.uzbekLatin}`;
    navigator.clipboard?.writeText(text).catch(() => {});
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  const handleCreateListSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = newListName.trim();
    if (!trimmed || !onCreateListAndAdd) return;
    onCreateListAndAdd(trimmed);
    setNewListName('');
    setAddingList(false);
  };

  return (
    <div className="flex flex-col h-full min-h-0 bg-surface text-on-surface">
      {/* Sticky Non-Scrolling Top Utility Bar (always reachable while reading!) */}
      <div className="shrink-0 px-5 py-3 border-b border-outline/80 flex items-center justify-between gap-2 bg-surface">
        <div className="flex items-center gap-1.5 min-w-0">
          {(onPrev || onNext) && (
            <div className="inline-flex items-center gap-1">
              <button
                type="button"
                disabled={!hasPrev}
                onClick={onPrev}
                aria-label={strings.isUzbek ? "Oldingi so'z" : 'Previous word'}
                className="w-8 h-8 rounded-full bg-surface-subtle border border-outline flex items-center justify-center text-on-surface disabled:opacity-35 hover:bg-surface-variant active:scale-95 transition-all"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <button
                type="button"
                disabled={!hasNext}
                onClick={onNext}
                aria-label={strings.isUzbek ? "Keyingi so'z" : 'Next word'}
                className="w-8 h-8 rounded-full bg-surface-subtle border border-outline flex items-center justify-center text-on-surface disabled:opacity-35 hover:bg-surface-variant active:scale-95 transition-all"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          )}
          {positionLabel && (
            <span className="font-mono tabular-nums text-xs text-on-surface-variant ml-1 truncate">
              {positionLabel}
            </span>
          )}
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={handleCopy}
            aria-label={strings.isUzbek ? 'Nusxa olish' : 'Copy word'}
            title={strings.isUzbek ? 'Nusxa olish' : 'Copy word'}
            className="w-9 h-9 rounded-full bg-surface-subtle border border-outline flex items-center justify-center text-on-surface-variant hover:text-on-surface hover:bg-surface-variant active:scale-95 transition-all"
          >
            {copied ? (
              <Check className="w-4 h-4 text-primary" />
            ) : (
              <Copy className="w-4 h-4" />
            )}
          </button>

          <button
            type="button"
            onClick={onToggleBookmark}
            aria-label="Bookmark"
            title={strings.bookmarkedFilter}
            className={`w-9 h-9 rounded-full border flex items-center justify-center active:scale-95 transition-all ${
              isBookmarked
                ? 'text-gold bg-tertiary-container border-tertiary/40'
                : 'text-on-surface bg-surface-subtle border-outline hover:bg-surface-variant'
            }`}
          >
            <Bookmark className="w-4.5 h-4.5" fill={isBookmarked ? 'currentColor' : 'none'} />
          </button>

          {onClose && (
            <button
              type="button"
              onClick={onClose}
              aria-label="Close"
              className="w-9 h-9 rounded-full bg-surface-subtle border border-outline flex items-center justify-center text-on-surface hover:bg-surface-variant active:scale-95 transition-all"
            >
              <X className="w-4.5 h-4.5" />
            </button>
          )}
        </div>
      </div>

      {/* Scrollable Detail Content */}
      <div
        key={word.id}
        className="flex-1 min-h-0 overflow-y-auto thin-scrollbar overscroll-contain px-5 py-5 pb-7 flex flex-col gap-4.5 animate-fade-in"
      >
        {/* 1. Natural Reading Order Hero: Word + Audio -> Tappable US/UK IPA -> Translation -> Labeled Metadata */}
        <section className="flex flex-col gap-3">
          <div className="flex items-start justify-between gap-3">
            <div className="flex-1 min-w-0">
              <h2 className="font-display text-[30px] sm:text-[32px] font-bold text-on-surface leading-tight tracking-[-0.02em] break-words">
                {word.english}
              </h2>
              <p className="text-[19px] font-semibold text-on-surface-variant mt-1 leading-snug">
                {word.uzbekLatin}
              </p>
            </div>

            {/* Tactile Circular Speaker + Slow Toggle (consistent with word cards) */}
            <div className="flex items-center gap-1.5 shrink-0 pt-0.5">
              <button
                type="button"
                onClick={() => onSpeakText(word.english, undefined, false)}
                aria-label={strings.listenNormal}
                title={strings.listenNormal}
                className="w-12 h-12 rounded-full bg-surface-variant hover:bg-gold-soft text-on-surface flex items-center justify-center active:scale-95 transition-all shadow-xs"
              >
                <Volume2 className="w-5 h-5" />
              </button>
              <button
                type="button"
                onClick={() => onSpeakText(word.english, undefined, true)}
                aria-label={strings.slowAudio}
                title={strings.slowAudio}
                className="h-10 px-3 rounded-full bg-surface-subtle border border-outline hover:bg-surface-variant text-on-surface text-xs font-semibold inline-flex items-center gap-1 active:scale-95 transition-all"
              >
                <Gauge className="w-3.5 h-3.5 text-primary" />
                <span>0.7×</span>
              </button>
            </div>
          </div>

          {/* Tappable US / UK IPA Pronunciation Pills (no triple-slash clutter) */}
          {(word.ipaUs || word.ipaUk) && (
            <div className="flex flex-wrap items-center gap-2">
              {word.ipaUs && (
                <button
                  type="button"
                  onClick={() => onSpeakText(word.english, TtsAccent.US, false)}
                  className="h-8.5 px-3 rounded-full bg-surface-subtle border border-outline hover:border-primary/45 hover:bg-primary-container/50 inline-flex items-center gap-1.5 text-xs transition-all active:scale-95"
                >
                  <span className="font-bold text-primary">US</span>
                  <span className="font-mono text-on-surface-variant">{word.ipaUs}</span>
                  <Volume2 className="w-3.5 h-3.5 text-on-surface-variant" />
                </button>
              )}
              {word.ipaUk && (
                <button
                  type="button"
                  onClick={() => onSpeakText(word.english, TtsAccent.UK, false)}
                  className="h-8.5 px-3 rounded-full bg-surface-subtle border border-outline hover:border-primary/45 hover:bg-primary-container/50 inline-flex items-center gap-1.5 text-xs transition-all active:scale-95"
                >
                  <span className="font-bold text-primary">UK</span>
                  <span className="font-mono text-on-surface-variant">{word.ipaUk}</span>
                  <Volume2 className="w-3.5 h-3.5 text-on-surface-variant" />
                </button>
              )}
            </div>
          )}

          {/* Clean Labeled Metadata Pills */}
          <div className="flex flex-wrap items-center gap-1.5 pt-0.5">
            <CefrBadge level={word.cefrLevel} />
            <span className="inline-flex items-center px-2.5 py-0.5 rounded-full bg-surface-subtle border border-outline text-[11px] font-semibold text-on-surface-variant">
              {posLabel}
            </span>
            {word.frequencyRank <= 5000 && (
              <span
                title={
                  strings.isUzbek
                    ? "So'zning uchrash chastotasi reytingi"
                    : 'Word frequency rank'
                }
                className="inline-flex items-center px-2.5 py-0.5 rounded-full bg-surface-subtle border border-outline font-mono tabular-nums text-[11px] font-medium text-on-surface-variant"
              >
                {strings.isUzbek
                  ? `Chastota #${word.frequencyRank}`
                  : `Freq #${word.frequencyRank}`}
              </span>
            )}
          </div>
        </section>

        {/* 2. Definition Card — Light Teal (#DCEDE7) Soft Card with EN / UZ tags */}
        {(word.definitionEn || word.definitionUz) && (
          <section className="rounded-[22px] bg-primary-container/75 border border-primary/18 p-4 flex flex-col gap-2.5">
            <span className="text-[11px] font-bold uppercase tracking-wider text-on-primary-container">
              {strings.definitionLabel}
            </span>

            {word.definitionEn && (
              <div className="flex items-start gap-2.5">
                <span className="mt-0.5 px-1.5 py-0.5 rounded-md bg-surface/80 border border-primary/15 font-mono text-[10px] font-bold text-primary shrink-0">
                  EN
                </span>
                <p className="text-[15px] leading-relaxed text-on-surface">
                  {word.definitionEn}
                </p>
              </div>
            )}

            {word.definitionUz && (
              <div className="flex items-start gap-2.5">
                <span className="mt-0.5 px-1.5 py-0.5 rounded-md bg-surface/80 border border-primary/15 font-mono text-[10px] font-bold text-on-surface-variant shrink-0">
                  UZ
                </span>
                <p className="text-[14.5px] leading-relaxed text-on-surface/85">
                  {word.definitionUz}
                </p>
              </div>
            )}
          </section>
        )}

        {/* 3. Example Card — Muted Gold (#F3E4BD) Highlight Card with Example Audio & EN / UZ tags */}
        {(word.exampleEn || word.exampleUz) && (
          <section className="rounded-[22px] bg-tertiary-container/75 border border-tertiary/22 p-4 flex flex-col gap-2.5">
            <div className="flex items-center justify-between gap-2">
              <span className="text-[11px] font-bold uppercase tracking-wider text-on-tertiary-container">
                {strings.exampleLabel}
              </span>
              {word.exampleEn && (
                <button
                  type="button"
                  onClick={() => onSpeakText(word.exampleEn, undefined, false)}
                  aria-label={
                    strings.isUzbek ? 'Misol gapni tinglash' : 'Listen to example sentence'
                  }
                  className="h-8 px-2.5 rounded-full bg-surface/85 border border-tertiary/25 text-on-surface text-xs font-semibold inline-flex items-center gap-1.5 hover:bg-surface active:scale-95 transition-all"
                >
                  <Volume2 className="w-3.5 h-3.5 text-primary" />
                  <span>{strings.isUzbek ? 'Tinglash' : 'Listen'}</span>
                </button>
              )}
            </div>

            {word.exampleEn && (
              <div className="flex items-start gap-2.5">
                <span className="mt-0.5 px-1.5 py-0.5 rounded-md bg-surface/80 border border-tertiary/20 font-mono text-[10px] font-bold text-on-tertiary-container shrink-0">
                  EN
                </span>
                <p className="text-[15px] italic leading-relaxed text-on-surface">
                  “{word.exampleEn}”
                </p>
              </div>
            )}

            {word.exampleUz && (
              <div className="flex items-start gap-2.5">
                <span className="mt-0.5 px-1.5 py-0.5 rounded-md bg-surface/80 border border-tertiary/20 font-mono text-[10px] font-bold text-on-surface-variant shrink-0">
                  UZ
                </span>
                <p className="text-[14.5px] leading-relaxed text-on-surface/85">
                  {word.exampleUz}
                </p>
              </div>
            )}
          </section>
        )}

        {/* 4. Learning Progress (FSRS Mastery) Strip */}
        <section className="rounded-[20px] bg-surface-subtle border border-outline p-3.5 flex flex-col gap-2.5">
          <div className="flex items-center justify-between gap-2">
            <div className="inline-flex items-center gap-1.5 text-xs font-semibold text-on-surface-variant">
              <Sparkles className="w-3.5 h-3.5 text-primary" />
              <span>{strings.isUzbek ? "O'zlashtirish holati" : 'Memory status'}</span>
            </div>
            <span
              className={`px-2.5 py-0.5 rounded-full border text-[11px] font-bold ${statusBadgeClass}`}
            >
              {statusLabel}
            </span>
          </div>

          {/* 4-segment mastery bar */}
          <div className="grid grid-cols-4 gap-1.5">
            {[1, 2, 3, 4].map((step) => (
              <div
                key={step}
                className={`h-1.5 rounded-full transition-colors ${
                  masteryLevel >= step ? 'bg-primary' : 'bg-surface-variant'
                }`}
              />
            ))}
          </div>

          <div className="flex items-center justify-between text-xs text-on-surface-variant font-mono tabular-nums">
            <span>
              {reps} {strings.isUzbek ? 'takrorlash' : reps === 1 ? 'review' : 'reviews'}
            </span>
            <span>
              {progress && progress.dueAtEpochMs > 0 && isStarted
                ? formatNextReview(progress.dueAtEpochMs, strings.isUzbek)
                : strings.isUzbek
                  ? 'Hali mashq qilinmagan'
                  : 'Not practiced yet'}
            </span>
          </div>
        </section>

        {/* 5. Custom Lists Section — Always visible, with inline "+ New list" creation */}
        <section className="flex flex-col gap-2.5">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-1.5 text-xs font-semibold text-on-surface-variant">
              <ListPlus className="w-4 h-4 text-primary" />
              <span>{strings.addToList}</span>
            </div>
            {onCreateListAndAdd && !addingList && (
              <button
                type="button"
                onClick={() => setAddingList(true)}
                className="h-7 px-2.5 rounded-full bg-surface-subtle border border-outline text-xs font-semibold text-on-surface inline-flex items-center gap-1 hover:bg-primary-container/60 transition-colors"
              >
                <Plus className="w-3.5 h-3.5 text-primary" />
                <span>{strings.newList}</span>
              </button>
            )}
          </div>

          {addingList && onCreateListAndAdd && (
            <form onSubmit={handleCreateListSubmit} className="flex items-center gap-2">
              <input
                type="text"
                value={newListName}
                onChange={(e) => setNewListName(e.target.value)}
                placeholder={strings.isUzbek ? "Yangi ro'yxat nomi..." : 'New list name...'}
                autoFocus
                className="flex-1 h-10 px-3.5 rounded-full bg-surface-subtle border border-outline text-sm text-on-surface placeholder:text-on-surface-variant focus:outline-none focus:border-primary"
              />
              <button
                type="submit"
                disabled={!newListName.trim()}
                className="h-10 px-4 rounded-full bg-accent text-on-accent text-xs font-bold disabled:opacity-45 hover:bg-accent-hover transition-all shrink-0"
              >
                {strings.isUzbek ? "Qo'shish" : 'Add'}
              </button>
              <button
                type="button"
                onClick={() => {
                  setAddingList(false);
                  setNewListName('');
                }}
                aria-label="Cancel"
                className="w-9 h-9 rounded-full bg-surface-subtle text-on-surface-variant flex items-center justify-center hover:bg-surface-variant shrink-0"
              >
                <X className="w-4 h-4" />
              </button>
            </form>
          )}

          {customDecks.length > 0 ? (
            <div className="flex flex-wrap gap-2">
              {customDecks.map((deck) => {
                const selected = wordDeckIds.has(deck.id);
                return (
                  <button
                    key={deck.id}
                    type="button"
                    onClick={() => onToggleDeckMembership(deck.id, selected)}
                    className={`h-9 px-3.5 rounded-full text-sm font-semibold border inline-flex items-center gap-1.5 active:scale-95 transition-all ${
                      selected
                        ? 'bg-primary-container border-primary/40 text-on-primary-container'
                        : 'bg-surface-subtle border-outline text-on-surface hover:bg-surface-variant'
                    }`}
                  >
                    {selected && <Check className="w-3.5 h-3.5" />}
                    {deck.titleEn}
                  </button>
                );
              })}
            </div>
          ) : (
            !addingList && (
              <p className="text-xs text-on-surface-variant">
                {strings.isUzbek
                  ? "So'zlarni guruhlash uchun o'z ro'yxatingizni yarating."
                  : 'Create a custom list to group words for focused study.'}
              </p>
            )
          )}
        </section>
      </div>
    </div>
  );
};

export const WordDetailBottomSheet: React.FC<
  Omit<WordDetailViewProps, 'onClose'> & { onDismiss: () => void }
> = ({ onDismiss, onPrev, onNext, hasPrev, hasNext, ...props }) => {
  const dragStartY = useRef<number | null>(null);
  const [dragOffset, setDragOffset] = useState(0);

  // Keyboard support: Escape closes, Left/Right steps through words
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const tag = document.activeElement?.tagName;
      if (tag === 'INPUT' || tag === 'TEXTAREA') {
        if (e.key === 'Escape') onDismiss();
        return;
      }
      if (e.key === 'Escape') {
        onDismiss();
      } else if (e.key === 'ArrowLeft' && hasPrev && onPrev) {
        e.preventDefault();
        onPrev();
      } else if (e.key === 'ArrowRight' && hasNext && onNext) {
        e.preventDefault();
        onNext();
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [onDismiss, onPrev, onNext, hasPrev, hasNext]);

  const handleTouchStart = (e: React.TouchEvent) => {
    dragStartY.current = e.touches[0].clientY;
  };

  const handleTouchMove = (e: React.TouchEvent) => {
    if (dragStartY.current == null) return;
    const delta = e.touches[0].clientY - dragStartY.current;
    if (delta > 0) setDragOffset(delta);
  };

  const handleTouchEnd = () => {
    if (dragOffset > 90) {
      onDismiss();
    } else {
      setDragOffset(0);
    }
    dragStartY.current = null;
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center bg-black/45 backdrop-blur-[2px] p-0 sm:p-4"
      onClick={onDismiss}
    >
      <div
        onClick={(e) => e.stopPropagation()}
        style={
          dragOffset > 0
            ? { transform: `translateY(${dragOffset}px)`, transition: 'none' }
            : undefined
        }
        className="animate-sheet-up w-full sm:max-w-lg bg-surface text-on-surface rounded-t-[28px] sm:rounded-[28px] border border-outline shadow-2xl h-[86vh] sm:h-auto sm:max-h-[86vh] flex flex-col overflow-hidden"
      >
        {/* Functional Drag Handle on Mobile */}
        <div
          onTouchStart={handleTouchStart}
          onTouchMove={handleTouchMove}
          onTouchEnd={handleTouchEnd}
          className="pt-3 pb-1.5 shrink-0 sm:hidden cursor-grab active:cursor-grabbing"
        >
          <div className="w-11 h-1.5 rounded-full bg-outline-strong mx-auto" />
        </div>

        <div className="flex-1 min-h-0 flex flex-col overflow-hidden">
          <WordInspectorPanel
            {...props}
            hasPrev={hasPrev}
            hasNext={hasNext}
            onPrev={onPrev}
            onNext={onNext}
            onClose={onDismiss}
          />
        </div>
      </div>
    </div>
  );
};
