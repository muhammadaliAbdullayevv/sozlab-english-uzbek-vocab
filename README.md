# So'zLab — Modern English–Uzbek Vocabulary App

Offline-first native Android vocabulary & dictionary app for **English ↔ Uzbek (Latin)** learners, backed by a **PostgreSQL + FastAPI** vocabulary server.

## Features

- **Search-First Dictionary**: Instant bilingual English/Uzbek search over `12,500+` synced words (or `156` bundled starter words offline) with CEFR (`A1`–`C1`), part-of-speech, and bookmark filters.
- **Rich Word Details & Audio**: US/UK IPA phonetics, Android `TextToSpeech` (`1.0x` and `0.75x` slow speed), English & Uzbek definitions, and contextual example sentences.
- **FSRS Spaced Repetition Flashcards**: Deterministic FSRS-inspired scheduler with `Again`, `Hard`, `Good`, `Easy` interval previews and 3D flip-card study sessions.
- **4 Interactive Quiz Modes**: Multiple Choice (`EN ↔ UZ`), Typing (with Uzbek apostrophe normalization & typo tolerance), Matching Pairs, and Listening Quiz.
- **Curated Decks & Custom Lists**: CEFR & topic decks, bookmarks, custom word lists, and custom user words.
- **Streaks, Analytics, Reminders & Backup**: Daily XP goals, 7-day activity chart, CEFR mastery breakdown, WorkManager study reminders, bilingual UI (`English` / `O'zbekcha`), Light/Dark themes, and local JSON export/import.

## Project Structure

- `app/` — Native Android app (Kotlin, Jetpack Compose, Material 3, Hilt, Room + FTS4, DataStore, WorkManager)
- `backend/` — FastAPI + PostgreSQL (`pg_trgm`) API server and bulk import scripts

## Build & Run (Android)

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## Run Backend Locally

```bash
cd backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --host 127.0.0.1 --port 8125
```
