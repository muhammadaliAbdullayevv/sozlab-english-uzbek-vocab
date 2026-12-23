# So'zLab — Modern English–Uzbek Vocabulary Web App

Offline-first React + TypeScript + Vite vocabulary & dictionary web application for **English ↔ Uzbek (Latin)** learners, ported from the native Android So'zLab app.

## Features

- **Search-First Dictionary**: Instant bilingual English/Uzbek search over the bundled starter dictionary (`156` words) with CEFR (`A1`–`C1`), part-of-speech, and bookmark filters, plus Word of the Day.
- **Rich Word Details & Audio**: US/UK IPA phonetics, Web Speech API pronunciation (`1.0x` and `0.72x` slow speed, US/UK accents), English & Uzbek definitions, and contextual example sentences.
- **FSRS Spaced Repetition Flashcards**: Deterministic FSRS scheduler with `Again`, `Hard`, `Good`, `Easy` interval previews and 3D flip-card study sessions.
- **4 Interactive Quiz Modes**: Multiple Choice (`EN ↔ UZ`), Typing (with Uzbek apostrophe normalization & typo tolerance + letter hints), Matching Pairs, and Listening Quiz.
- **Curated Decks & Custom Lists**: CEFR & topic decks, bookmarks, custom word lists, and custom user words.
- **Streaks, Analytics, Themes & Backup**: Daily XP goals, 7-day activity chart, CEFR mastery breakdown, bilingual UI (`English` / `O'zbekcha`), Light/Dark/System themes, and JSON backup export/restore persisted in `localStorage`.

## Run Locally

```bash
npm install
npm run dev
```

## Build

```bash
npm run build
```
