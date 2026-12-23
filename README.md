# So'zLab — Modern English–Uzbek Vocabulary Platform

Offline-first English ↔ Uzbek (Latin) dictionary and vocabulary learning platform with a **native Android app**, **FastAPI + PostgreSQL backend**, and **React + TypeScript web app**.

## Repository Structure

- `app/` — Native Android app (Kotlin, Jetpack Compose, Material 3, Hilt, Room + FTS4, DataStore, WorkManager, Speech-to-Text, TextToSpeech, PostgreSQL sync)
- `backend/` — FastAPI + PostgreSQL (`pg_trgm`) vocabulary server (`12,581+` words across `9` curated decks) and Nginx/systemd deployment scripts
- `web/` — React 19 + TypeScript + Vite + Tailwind CSS v4 web app (`src/`, `public/`, `package.json`)

## Features

- **Search-First Dictionary**: Instant bilingual English/Uzbek search, CEFR (`A1`–`C1`) pills, voice search mic button, and bookmarking.
- **Pronunciation & Details**: US/UK IPA phonetics, `TextToSpeech` (`1.0x` and `0.72x` slow playback), definitions, and contextual example sentences.
- **FSRS Spaced Repetition Flashcards**: Deterministic FSRS-inspired scheduler with `Again`, `Hard`, `Good`, `Easy` interval previews and 3D flip-card study sessions.
- **4 Interactive Quiz Modes**: Multiple Choice (`EN ↔ UZ`), Typing (Uzbek apostrophe normalization + typo tolerance), Matching Pairs, and Listening Quiz.
- **Decks, Stats & Backup**: Curated CEFR/topic decks, custom word lists, daily XP streaks, 7-day activity chart, bilingual UI (`English` / `O'zbekcha`), Day/Night themes, and JSON backup/restore.

## Build & Run

### Android (`app/`)
```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

### Backend (`backend/`)
```bash
cd backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 127.0.0.1 --port 8125
```

### Web (`web/`)
```bash
cd web
npm install
npm run dev
```
