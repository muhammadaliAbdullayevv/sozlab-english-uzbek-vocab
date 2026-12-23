# Graph Report - englishvocabapp  (2026-12-24)

## Corpus Check
- 97 files · ~75,487 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 21 file(s) not represented in the graph (top: .xml 9, (none) 2, .properties 2)

## Summary
- 1282 nodes · 3129 edges · 70 communities (36 shown, 34 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8f503f3b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WordEntity
- DictionaryViewModel.kt
- SrsState
- PreferencesDataStore
- QuizScreens.kt
- FsrsScheduler
- StudyReminderWorker.kt
- WordDao
- PracticeScreen.kt
- DeckDao
- DailyActivity
- VocabRepository
- ProgressDao
- DecksViewModel.kt
- AppUpdateManager.kt
- BentoBox
- MainActivity.kt
- main.py
- QuizGenerator
- SettingsViewModel.kt
- DispatcherModule.kt
- BackupRepository.kt
- FlashcardScreen
- Theme.kt
- vps_setup_root.sh
- QuizViewModel.kt
- PronunciationPlayer
- DecksScreen.kt
- SozLabDatabaseTest.kt
- Build & Run
- CLAUDE.md
- RecognitionListener
- App.tsx
- package.json
- DatabaseModule.kt
- FlashcardViewModel
- SozLabContext.tsx
- FlashcardScreen.tsx
- QuizScreens.tsx
- DictionaryScreen.kt
- CommonComponents.tsx
- VocabRepository.kt
- compilerOptions
- DecksScreen.tsx
- AppLanguage
- Word
- StatsViewModel.kt
- DecksViewModel.kt
- RecognitionListener
- So'zLab — Modern English–Uzbek Vocabulary Web App
- SozLabRoute
- FuzzySearchAndInsightsTest.kt
- .extractInsights
- PartOfSpeech
- CefrLevel
- .findBestMatches
- SozLabApp
- QuizGeneratorTest
- DeckDetailUiState
- UserPreferences

## God Nodes (most connected - your core abstractions)
1. `VocabRepository` - 60 edges
2. `PreferencesDataStore` - 41 edges
3. `WordDao` - 33 edges
4. `WordEntity` - 25 edges
5. `SozLabDatabase` - 24 edges
6. `DeckDao` - 24 edges
7. `DeckEntity` - 24 edges
8. `DictionaryViewModel` - 24 edges
9. `SettingsViewModel` - 24 edges
10. `PronunciationPlayer` - 23 edges

## Surprising Connections (you probably didn't know these)
- `QuizGeneratorTest` --calls--> `QuizGenerator`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/usecase/QuizGeneratorTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/usecase/QuizGenerator.kt
- `MatchingState` --references--> `Word`  [EXTRACTED]
  web/src/screens/QuizScreens.tsx → web/src/types/vocab.ts
- `AppViewModel` --references--> `PronunciationPlayer`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/audio/PronunciationPlayer.kt
- `AppViewModel` --references--> `PreferencesDataStore`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/local/PreferencesDataStore.kt
- `AppViewModel` --references--> `VocabRepository`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/repository/VocabRepository.kt

## Import Cycles
- None detected.

## Communities (70 total, 34 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.23
Nodes (8): CefrStatProjection, DeckWithStats, DeckEntity, DeckWordCrossRef, UserWordProgressEntity, WordEntity, WordFtsEntity, toEntity()

### Community 1 - "DictionaryViewModel.kt"
Cohesion: 0.08
Nodes (3): DictionaryUiState, DictionaryViewModel, QueryWithLimit

### Community 2 - "SrsState"
Cohesion: 0.12
Nodes (14): SrsState, LEARNING, NEW, RELEARNING, REVIEW, StudyRating, AGAIN, EASY (+6 more)

### Community 5 - "FsrsScheduler"
Cohesion: 0.12
Nodes (4): FsrsScheduler, ReviewScheduleResult, ScheduleStep, FsrsSchedulerTest

### Community 7 - "WordDao"
Cohesion: 0.16
Nodes (3): WordWithProgress, WordDao, WordSummaryRow

### Community 8 - "PracticeScreen.kt"
Cohesion: 0.12
Nodes (3): PracticeDeckCard(), PracticeScreen(), QuizModeCard()

### Community 10 - "DailyActivity"
Cohesion: 0.27
Nodes (4): DailyActivity, StreakCalculator, StreakSummary, StreakCalculatorTest

### Community 12 - "ProgressDao"
Cohesion: 0.19
Nodes (3): ActivityDao, ProgressDao, DailyActivityEntity

### Community 14 - "AppUpdateManager.kt"
Cohesion: 0.08
Nodes (9): AppViewModel, RemoteAppVersionDto, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto, SozLabApiClient, AppUpdateManager (+1 more)

### Community 15 - "BentoBox"
Cohesion: 0.13
Nodes (7): BentoBox(), CefrBadge(), WordDetailBottomSheet(), WordListItem(), DeckDetailScreen(), StatHighlightCard(), StatsScreen()

### Community 16 - "MainActivity.kt"
Cohesion: 0.07
Nodes (6): OnboardingScreen(), SettingSectionCard(), SettingsScreen(), MainActivity, SozLabRoot(), TopLevelTab

### Community 17 - "main.py"
Cohesion: 0.08
Nodes (21): Settings, close_pool(), get_pool(), init_pool(), lifespan(), app_version(), AppVersionDto, DeckDto (+13 more)

### Community 19 - "QuizGenerator"
Cohesion: 0.17
Nodes (16): ContextCloze, Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN, QuizGenerator (+8 more)

### Community 22 - "BackupRepository.kt"
Cohesion: 0.20
Nodes (10): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress (+2 more)

### Community 23 - "FlashcardScreen"
Cohesion: 0.36
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

### Community 26 - "QuizViewModel.kt"
Cohesion: 0.09
Nodes (14): ContextClozeView(), ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen() (+6 more)

### Community 28 - "DecksScreen.kt"
Cohesion: 0.14
Nodes (4): CreateListDialog(), DeckCard(), DecksScreen(), DeckTabPill()

### Community 31 - "Build & Run"
Cohesion: 0.25
Nodes (7): Android (`app/`), Backend (`backend/`), Build & Run, Features, Repository Structure, So'zLab — Modern English–Uzbek Vocabulary Platform, Web (`web/`)

### Community 37 - "App.tsx"
Cohesion: 0.18
Nodes (25): lucide-react, react, App(), Route, SozLabShell(), CefrBadge(), TopBar(), TopBarProps (+17 more)

### Community 38 - "package.json"
Cohesion: 0.09
Nodes (29): react-dom, tailwindcss, @tailwindcss/vite, @types/react, @types/react-dom, typescript, vite, @vitejs/plugin-react (+21 more)

### Community 42 - "SozLabContext.tsx"
Cohesion: 0.13
Nodes (25): calculateStreak(), StreakSummary, DayChartPoint, DEFAULT_PREFERENCES, loadPersistedState(), PersistedState, SEED, SEED_DECKS (+17 more)

### Community 43 - "FlashcardScreen.tsx"
Cohesion: 0.12
Nodes (26): adjustDifficulty(), clamp(), computeMasteryLevel(), DAY_MS, formatIntervalShort(), MINUTE_MS, previewIntervals(), ReviewScheduleResult (+18 more)

### Community 44 - "QuizScreens.tsx"
Cohesion: 0.14
Nodes (23): distinctById(), generateQuizQuestions(), isTypingAnswerCorrect(), levenshtein(), normalizeAnswer(), pickDistractors(), QuizQuestion, shuffleArray() (+15 more)

### Community 45 - "DictionaryScreen.kt"
Cohesion: 0.09
Nodes (3): CefrFilterPill(), DictionaryScreen(), ShaderBrush

### Community 46 - "CommonComponents.tsx"
Cohesion: 0.11
Nodes (23): CEFR_BADGE_CLASSES, formatNextReview(), WordDetailViewProps, UiStrings, SozLabContextValue, StoredDeck, StoredWord, CefrLevel (+15 more)

### Community 47 - "VocabRepository.kt"
Cohesion: 0.20
Nodes (5): SeedDataLoader, SeedDeck, SeedPayload, SeedWord, SyncStatus

### Community 48 - "compilerOptions"
Cohesion: 0.11
Nodes (18): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleDetection, moduleResolution (+10 more)

### Community 50 - "DecksScreen.tsx"
Cohesion: 0.29
Nodes (14): WordDetailBottomSheet(), WordInspectorPanel(), WordListItem(), DeckDetailScreen(), AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen() (+6 more)

### Community 51 - "AppLanguage"
Cohesion: 0.33
Nodes (4): AppLanguage, ENGLISH, UZBEK, UiStrings

### Community 52 - "Word"
Cohesion: 0.18
Nodes (6): toDomain(), CefrMasteryStat, Deck, Word, WordListEntry, WordProgress

### Community 54 - "StatsViewModel.kt"
Cohesion: 0.13
Nodes (5): PracticeUiState, PracticeViewModel, DayBarPoint, StatsUiState, StatsViewModel

### Community 56 - "DecksViewModel.kt"
Cohesion: 0.27
Nodes (3): TtsAccent, UK, US

### Community 58 - "So'zLab — Modern English–Uzbek Vocabulary Web App"
Cohesion: 0.40
Nodes (4): Build, Features, Run Locally, So'zLab — Modern English–Uzbek Vocabulary Web App

### Community 59 - "SozLabRoute"
Cohesion: 0.28
Nodes (11): DeckDetail, Decks, Flashcards, Home, Onboarding, Practice, Progress, QuizSession (+3 more)

### Community 62 - "PartOfSpeech"
Cohesion: 0.22
Nodes (8): PartOfSpeech, ADJECTIVE, ADVERB, CONJUNCTION, NOUN, PHRASE, PREPOSITION, VERB

### Community 63 - "CefrLevel"
Cohesion: 0.29
Nodes (6): CefrLevel, A1, A2, B1, B2, C1

## Knowledge Gaps
- **67 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+62 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 358 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `PreferencesDataStore`, `FsrsScheduler`, `WordDao`, `DatabaseModule.kt`, `DeckDao`, `DailyActivity`, `FlashcardViewModel`, `ProgressDao`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `SettingsViewModel.kt`, `StatsViewModel.kt`, `DecksViewModel.kt`, `QuizViewModel.kt`?**
  _High betweenness centrality (0.128) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _67 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08143939393939394 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `CefrLevel` to `WordEntity`, `DictionaryViewModel.kt`, `SrsState`, `PreferencesDataStore`, `QuizScreens.kt`, `CommonComponents.kt`, `DictionaryScreen.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `SettingsViewModel.kt`, `BackupRepository.kt`, `FuzzySearchAndInsightsTest.kt`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `SrsState` be split into smaller, more focused modules?**
  _Cohesion score 0.11764705882352941 - nodes in this community are weakly interconnected._
- **Why does `PreferencesDataStore` connect `PreferencesDataStore` to `DictionaryViewModel.kt`, `SrsState`, `UserPreferences`, `StudyReminderWorker.kt`, `FlashcardViewModel`, `VocabRepository`, `AppUpdateManager.kt`, `VocabRepository.kt`, `AppLanguage`, `SettingsViewModel.kt`, `BackupRepository.kt`, `StatsViewModel.kt`, `DecksViewModel.kt`, `QuizViewModel.kt`, `CefrLevel`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `PreferencesDataStore` be split into smaller, more focused modules?**
  _Cohesion score 0.07661290322580645 - nodes in this community are weakly interconnected._