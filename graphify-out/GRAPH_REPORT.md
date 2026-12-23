# Graph Report - englishvocabapp  (2026-12-23)

## Corpus Check
- 92 files · ~66,040 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 20 file(s) not represented in the graph (top: .xml 9, (none) 2, .properties 2)

## Summary
- 1173 nodes · 2882 edges · 66 communities (33 shown, 33 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `783a0b4e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WordEntity
- DictionaryViewModel.kt
- QuizGenerator
- BackupRepository.kt
- SettingsScreen.kt
- FsrsScheduler
- StudyReminderWorker.kt
- WordDao
- PreferencesDataStore
- DeckDao
- PartOfSpeech
- VocabRepository
- ProgressDao
- DecksViewModel.kt
- AppUpdateManager.kt
- BentoBox
- MainActivity.kt
- main.py
- AppLanguage
- QuizViewModel
- SettingsViewModel.kt
- DispatcherModule.kt
- SozLabRoute
- QuizScreens.kt
- Theme.kt
- vps_setup_root.sh
- DictionaryUiState
- SozLabDatabase
- SozLabDatabaseTest.kt
- Build & Run
- CLAUDE.md
- SrsState
- App.tsx
- package.json
- QuizGeneratorTest.kt
- ThemeMode
- toDomain
- SozLabContext.tsx
- FlashcardScreen.tsx
- QuizScreens.tsx
- DictionaryScreen.kt
- CommonComponents.tsx
- VocabRepository.kt
- compilerOptions
- DecksScreen.kt
- DecksScreen.tsx
- FlashcardScreen
- FsrsSchedulerTest
- CefrLevel
- StatsViewModel.kt
- PracticeViewModel.kt
- DailyActivity
- StreakCalculator
- So'zLab — Modern English–Uzbek Vocabulary Web App
- QuizGeneratorTest
- TtsAccent

## God Nodes (most connected - your core abstractions)
1. `VocabRepository` - 56 edges
2. `PreferencesDataStore` - 41 edges
3. `WordDao` - 28 edges
4. `WordEntity` - 25 edges
5. `SozLabDatabase` - 24 edges
6. `DeckDao` - 24 edges
7. `DeckEntity` - 24 edges
8. `SettingsViewModel` - 24 edges
9. `QuizViewModel` - 23 edges
10. `PronunciationPlayer` - 22 edges

## Surprising Connections (you probably didn't know these)
- `FsrsSchedulerTest` --calls--> `FsrsScheduler`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/srs/FsrsSchedulerTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/srs/FsrsScheduler.kt
- `QuizGeneratorTest` --calls--> `QuizGenerator`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/usecase/QuizGeneratorTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/usecase/QuizGenerator.kt
- `StreakCalculatorTest` --calls--> `StreakCalculator`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/usecase/StreakCalculatorTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/usecase/StreakCalculator.kt
- `MatchingState` --references--> `Word`  [EXTRACTED]
  web/src/screens/QuizScreens.tsx → web/src/types/vocab.ts
- `AppViewModel` --references--> `PronunciationPlayer`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/audio/PronunciationPlayer.kt

## Import Cycles
- None detected.

## Communities (66 total, 33 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.19
Nodes (10): CefrStatProjection, DeckWithStats, DailyActivityEntity, DeckEntity, DeckWordCrossRef, UserWordProgressEntity, WordEntity, WordFtsEntity (+2 more)

### Community 2 - "QuizGenerator"
Cohesion: 0.16
Nodes (14): Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN, QuizGenerator, QuizMode (+6 more)

### Community 3 - "BackupRepository.kt"
Cohesion: 0.20
Nodes (10): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress (+2 more)

### Community 5 - "FsrsScheduler"
Cohesion: 0.20
Nodes (3): FsrsScheduler, ReviewScheduleResult, ScheduleStep

### Community 10 - "PartOfSpeech"
Cohesion: 0.22
Nodes (8): PartOfSpeech, ADJECTIVE, ADVERB, CONJUNCTION, NOUN, PHRASE, PREPOSITION, VERB

### Community 13 - "DecksViewModel.kt"
Cohesion: 0.06
Nodes (7): PronunciationPlayer, FlashcardUiState, FlashcardViewModel, DeckDetailUiState, DeckDetailViewModel, DecksUiState, DecksViewModel

### Community 14 - "AppUpdateManager.kt"
Cohesion: 0.06
Nodes (10): AppViewModel, RemoteAppVersionDto, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto, SozLabApiClient, AppUpdateManager (+2 more)

### Community 15 - "BentoBox"
Cohesion: 0.10
Nodes (10): BentoBox(), CefrBadge(), WordDetailBottomSheet(), WordListItem(), DeckDetailScreen(), PracticeDeckCard(), PracticeScreen(), QuizShortcutCard() (+2 more)

### Community 16 - "MainActivity.kt"
Cohesion: 0.09
Nodes (4): OnboardingScreen(), MainActivity, SozLabRoot(), TopLevelTab

### Community 17 - "main.py"
Cohesion: 0.10
Nodes (18): Settings, close_pool(), get_pool(), init_pool(), lifespan(), app_version(), AppVersionDto, DeckDto (+10 more)

### Community 18 - "AppLanguage"
Cohesion: 0.33
Nodes (4): AppLanguage, ENGLISH, UZBEK, UiStrings

### Community 19 - "QuizViewModel"
Cohesion: 0.09
Nodes (13): ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen(), QuizSetupScreen() (+5 more)

### Community 22 - "SozLabRoute"
Cohesion: 0.28
Nodes (11): DeckDetail, Decks, Flashcards, Home, Onboarding, Practice, Progress, QuizSession (+3 more)

### Community 27 - "DictionaryUiState"
Cohesion: 0.18
Nodes (3): SyncStatus, DictionaryUiState, FilterParams

### Community 31 - "Build & Run"
Cohesion: 0.25
Nodes (7): Android (`app/`), Backend (`backend/`), Build & Run, Features, Repository Structure, So'zLab — Modern English–Uzbek Vocabulary Platform, Web (`web/`)

### Community 36 - "SrsState"
Cohesion: 0.17
Nodes (10): SrsState, LEARNING, NEW, RELEARNING, REVIEW, StudyRating, AGAIN, EASY (+2 more)

### Community 37 - "App.tsx"
Cohesion: 0.18
Nodes (25): lucide-react, react, App(), Route, SozLabShell(), CefrBadge(), TopBar(), TopBarProps (+17 more)

### Community 38 - "package.json"
Cohesion: 0.09
Nodes (29): react-dom, tailwindcss, @tailwindcss/vite, @types/react, @types/react-dom, typescript, vite, @vitejs/plugin-react (+21 more)

### Community 40 - "ThemeMode"
Cohesion: 0.40
Nodes (4): ThemeMode, DARK, LIGHT, SYSTEM

### Community 41 - "toDomain"
Cohesion: 0.14
Nodes (6): toDomain(), CefrMasteryStat, Deck, UserPreferences, Word, WordProgress

### Community 42 - "SozLabContext.tsx"
Cohesion: 0.13
Nodes (25): calculateStreak(), StreakSummary, DayChartPoint, DEFAULT_PREFERENCES, loadPersistedState(), PersistedState, SEED, SEED_DECKS (+17 more)

### Community 43 - "FlashcardScreen.tsx"
Cohesion: 0.12
Nodes (26): adjustDifficulty(), clamp(), computeMasteryLevel(), DAY_MS, formatIntervalShort(), MINUTE_MS, previewIntervals(), ReviewScheduleResult (+18 more)

### Community 44 - "QuizScreens.tsx"
Cohesion: 0.14
Nodes (23): distinctById(), generateQuizQuestions(), isTypingAnswerCorrect(), levenshtein(), normalizeAnswer(), pickDistractors(), QuizQuestion, shuffleArray() (+15 more)

### Community 46 - "CommonComponents.tsx"
Cohesion: 0.11
Nodes (23): CEFR_BADGE_CLASSES, formatNextReview(), WordDetailViewProps, UiStrings, SozLabContextValue, StoredDeck, StoredWord, CefrLevel (+15 more)

### Community 47 - "VocabRepository.kt"
Cohesion: 0.15
Nodes (4): SeedDataLoader, SeedDeck, SeedPayload, SeedWord

### Community 48 - "compilerOptions"
Cohesion: 0.11
Nodes (18): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleDetection, moduleResolution (+10 more)

### Community 49 - "DecksScreen.kt"
Cohesion: 0.19
Nodes (4): AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen()

### Community 50 - "DecksScreen.tsx"
Cohesion: 0.29
Nodes (14): WordDetailBottomSheet(), WordInspectorPanel(), WordListItem(), DeckDetailScreen(), AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen() (+6 more)

### Community 51 - "FlashcardScreen"
Cohesion: 0.36
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

### Community 53 - "CefrLevel"
Cohesion: 0.29
Nodes (6): CefrLevel, A1, A2, B1, B2, C1

### Community 54 - "StatsViewModel.kt"
Cohesion: 0.26
Nodes (3): DayBarPoint, StatsUiState, StatsViewModel

### Community 58 - "So'zLab — Modern English–Uzbek Vocabulary Web App"
Cohesion: 0.40
Nodes (4): Build, Features, Run Locally, So'zLab — Modern English–Uzbek Vocabulary Web App

### Community 64 - "TtsAccent"
Cohesion: 0.50
Nodes (3): TtsAccent, UK, US

## Knowledge Gaps
- **66 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+61 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 330 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `FsrsScheduler`, `WordDao`, `PreferencesDataStore`, `DeckDao`, `ProgressDao`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `QuizViewModel`, `SettingsViewModel.kt`, `StatsViewModel.kt`, `PracticeViewModel.kt`, `StreakCalculator`, `DictionaryUiState`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _66 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12631578947368421 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `CefrLevel` to `WordEntity`, `DictionaryViewModel.kt`, `BackupRepository.kt`, `SrsState`, `SettingsScreen.kt`, `QuizGeneratorTest.kt`, `DictionaryScreen.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `DecksViewModel.kt`, `DecksScreen.kt`, `SettingsViewModel.kt`, `QuizScreens.kt`, `PreferencesDataStore.kt`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11724137931034483 - nodes in this community are weakly interconnected._
- **Why does `AppLanguage` connect `AppLanguage` to `DictionaryViewModel.kt`, `BackupRepository.kt`, `SrsState`, `SettingsScreen.kt`, `StudyReminderWorker.kt`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `MainActivity.kt`, `QuizViewModel`, `SettingsViewModel.kt`, `StatsViewModel.kt`, `PracticeViewModel.kt`, `PreferencesDataStore.kt`?**
  _High betweenness centrality (0.051) - this node is a cross-community bridge._
- **Should `StudyReminderWorker.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08602150537634409 - nodes in this community are weakly interconnected._