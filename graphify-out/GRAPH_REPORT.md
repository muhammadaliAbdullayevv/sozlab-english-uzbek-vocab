# Graph Report - englishvocabapp  (2026-12-23)

## Corpus Check
- 92 files · ~65,532 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 20 file(s) not represented in the graph (top: .xml 9, (none) 2, .properties 2)

## Summary
- 1174 nodes · 2868 edges · 63 communities (32 shown, 31 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fc5c2f9a`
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
- CefrLevel
- VocabRepository
- ProgressDao
- DeckDetailViewModel
- AppUpdateManager.kt
- DeckDetailScreen.kt
- MainActivity.kt
- main.py
- DecksViewModel.kt
- QuizViewModel
- SettingsViewModel.kt
- DispatcherModule.kt
- SozLabRoute
- QuizScreens.kt
- Theme.kt
- vps_setup_root.sh
- PracticeScreen.kt
- SozLabDatabase
- SozLabDatabaseTest.kt
- Build & Run
- CLAUDE.md
- App.tsx
- package.json
- toUiStrings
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
- PronunciationPlayer
- StatsScreen.kt
- FlashcardViewModel
- StatsViewModel.kt
- PracticeViewModel.kt
- SozLabApp
- StreakCalculator
- So'zLab — Modern English–Uzbek Vocabulary Web App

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

## Communities (63 total, 31 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.23
Nodes (7): CefrStatProjection, DeckWithStats, DeckEntity, DeckWordCrossRef, UserWordProgressEntity, WordEntity, WordFtsEntity

### Community 1 - "DictionaryViewModel.kt"
Cohesion: 0.09
Nodes (3): DictionaryUiState, DictionaryViewModel, FilterParams

### Community 2 - "QuizGenerator"
Cohesion: 0.16
Nodes (14): Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN, QuizGenerator, QuizMode (+6 more)

### Community 3 - "BackupRepository.kt"
Cohesion: 0.20
Nodes (10): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress (+2 more)

### Community 5 - "FsrsScheduler"
Cohesion: 0.20
Nodes (3): FsrsScheduler, ReviewScheduleResult, ScheduleStep

### Community 10 - "CefrLevel"
Cohesion: 0.06
Nodes (24): CefrLevel, A1, A2, B1, B2, C1, PartOfSpeech, ADJECTIVE (+16 more)

### Community 12 - "ProgressDao"
Cohesion: 0.21
Nodes (3): ActivityDao, ProgressDao, DailyActivityEntity

### Community 13 - "DeckDetailViewModel"
Cohesion: 0.13
Nodes (4): DeckDetailUiState, DeckDetailViewModel, DecksUiState, DecksViewModel

### Community 14 - "AppUpdateManager.kt"
Cohesion: 0.08
Nodes (9): AppViewModel, RemoteAppVersionDto, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto, SozLabApiClient, AppUpdateManager (+1 more)

### Community 15 - "DeckDetailScreen.kt"
Cohesion: 0.12
Nodes (4): CefrBadge(), WordDetailBottomSheet(), WordListItem(), DeckDetailScreen()

### Community 16 - "MainActivity.kt"
Cohesion: 0.08
Nodes (4): OnboardingScreen(), MainActivity, SozLabRoot(), TopLevelTab

### Community 17 - "main.py"
Cohesion: 0.10
Nodes (18): Settings, close_pool(), get_pool(), init_pool(), lifespan(), app_version(), AppVersionDto, DeckDto (+10 more)

### Community 18 - "DecksViewModel.kt"
Cohesion: 0.19
Nodes (6): AppLanguage, ENGLISH, UZBEK, TtsAccent, UK, US

### Community 19 - "QuizViewModel"
Cohesion: 0.09
Nodes (13): ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen(), QuizSetupScreen() (+5 more)

### Community 22 - "SozLabRoute"
Cohesion: 0.28
Nodes (11): DeckDetail, Decks, Flashcards, Home, Onboarding, Practice, Progress, QuizSession (+3 more)

### Community 23 - "QuizScreens.kt"
Cohesion: 0.08
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

### Community 26 - "PracticeScreen.kt"
Cohesion: 0.15
Nodes (3): PracticeDeckCard(), PracticeScreen(), QuizShortcutCard()

### Community 31 - "Build & Run"
Cohesion: 0.25
Nodes (7): Android (`app/`), Backend (`backend/`), Build & Run, Features, Repository Structure, So'zLab — Modern English–Uzbek Vocabulary Platform, Web (`web/`)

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
Cohesion: 0.10
Nodes (11): toDomain(), SrsState, LEARNING, NEW, RELEARNING, REVIEW, CefrMasteryStat, Deck (+3 more)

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
Cohesion: 0.18
Nodes (6): SeedDataLoader, SeedDeck, SeedPayload, SeedWord, toEntity(), SyncStatus

### Community 48 - "compilerOptions"
Cohesion: 0.11
Nodes (18): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleDetection, moduleResolution (+10 more)

### Community 49 - "DecksScreen.kt"
Cohesion: 0.16
Nodes (4): AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen()

### Community 50 - "DecksScreen.tsx"
Cohesion: 0.29
Nodes (14): WordDetailBottomSheet(), WordInspectorPanel(), WordListItem(), DeckDetailScreen(), AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen() (+6 more)

### Community 54 - "StatsViewModel.kt"
Cohesion: 0.26
Nodes (3): DayBarPoint, StatsUiState, StatsViewModel

### Community 58 - "So'zLab — Modern English–Uzbek Vocabulary Web App"
Cohesion: 0.40
Nodes (4): Build, Features, Run Locally, So'zLab — Modern English–Uzbek Vocabulary Web App

## Knowledge Gaps
- **66 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+61 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 337 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **31 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `FsrsScheduler`, `WordDao`, `PreferencesDataStore`, `DeckDao`, `ProgressDao`, `DeckDetailViewModel`, `AppUpdateManager.kt`, `VocabRepository.kt`, `DecksViewModel.kt`, `QuizViewModel`, `SettingsViewModel.kt`, `FlashcardViewModel`, `StatsViewModel.kt`, `PracticeViewModel.kt`, `StreakCalculator`, `SozLabDatabase`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _66 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08817204301075268 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `CefrLevel` to `DictionaryViewModel.kt`, `BackupRepository.kt`, `SettingsScreen.kt`, `PreferencesDataStore`, `toDomain`, `DictionaryScreen.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `DecksScreen.kt`, `DecksViewModel.kt`, `SettingsViewModel.kt`, `QuizScreens.kt`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10574712643678161 - nodes in this community are weakly interconnected._
- **Why does `AppLanguage` connect `DecksViewModel.kt` to `DictionaryViewModel.kt`, `BackupRepository.kt`, `SettingsScreen.kt`, `StudyReminderWorker.kt`, `toUiStrings`, `PreferencesDataStore`, `CefrLevel`, `AppUpdateManager.kt`, `MainActivity.kt`, `SettingsViewModel.kt`, `StatsViewModel.kt`, `PracticeViewModel.kt`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Should `StudyReminderWorker.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08602150537634409 - nodes in this community are weakly interconnected._