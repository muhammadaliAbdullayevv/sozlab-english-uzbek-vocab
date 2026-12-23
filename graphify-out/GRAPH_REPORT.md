# Graph Report - englishvocabapp  (2026-12-24)

## Corpus Check
- 92 files · ~68,417 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 20 file(s) not represented in the graph (top: .xml 9, (none) 2, .properties 2)

## Summary
- 1222 nodes · 2977 edges · 56 communities (36 shown, 20 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9f5fb97f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WordEntity
- DictionaryViewModel.kt
- QuizViewModel.kt
- PreferencesDataStore
- SettingsScreen.kt
- FsrsScheduler
- StudyReminderWorker.kt
- WordDao
- PracticeScreen.kt
- DeckDao
- CefrLevel
- VocabRepository
- ProgressDao
- DecksViewModel.kt
- AppUpdateManager.kt
- CommonComponents.kt
- MainActivity.kt
- main.py
- Inject
- QuizGenerator
- SettingsViewModel.kt
- DispatcherModule.kt
- BackupRepository.kt
- QuizScreens.kt
- Theme.kt
- vps_setup_root.sh
- QuizViewModel
- PronunciationPlayer
- Composable
- SozLabDatabaseTest.kt
- Build & Run
- CLAUDE.md
- RecognitionListener
- App.tsx
- package.json
- DatabaseModule.kt
- StatsScreen.kt
- toDomain
- SozLabContext.tsx
- FlashcardScreen.tsx
- QuizScreens.tsx
- DictionaryScreen.kt
- CommonComponents.tsx
- VocabRepository.kt
- compilerOptions
- StatsViewModel.kt
- DecksScreen.tsx
- AppLanguage
- Word
- FlashcardViewModel
- PracticeViewModel.kt
- So'zLab — Modern English–Uzbek Vocabulary Web App

## God Nodes (most connected - your core abstractions)
1. `VocabRepository` - 57 edges
2. `PreferencesDataStore` - 41 edges
3. `WordDao` - 29 edges
4. `WordEntity` - 25 edges
5. `SozLabDatabase` - 24 edges
6. `DeckDao` - 24 edges
7. `DeckEntity` - 24 edges
8. `DictionaryViewModel` - 24 edges
9. `SettingsViewModel` - 24 edges
10. `PronunciationPlayer` - 23 edges

## Surprising Connections (you probably didn't know these)
- `FsrsSchedulerTest` --calls--> `FsrsScheduler`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/srs/FsrsSchedulerTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/srs/FsrsScheduler.kt
- `QuizGeneratorTest` --calls--> `QuizGenerator`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/usecase/QuizGeneratorTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/usecase/QuizGenerator.kt
- `MatchingState` --references--> `Word`  [EXTRACTED]
  web/src/screens/QuizScreens.tsx → web/src/types/vocab.ts
- `AppViewModel` --references--> `PronunciationPlayer`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/audio/PronunciationPlayer.kt
- `AppViewModel` --references--> `PreferencesDataStore`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/local/PreferencesDataStore.kt

## Import Cycles
- None detected.

## Communities (56 total, 20 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.32
Nodes (6): DeckEntity, DeckWordCrossRef, UserWordProgressEntity, WordEntity, WordFtsEntity, SozLabDatabase

### Community 1 - "DictionaryViewModel.kt"
Cohesion: 0.08
Nodes (3): DictionaryUiState, DictionaryViewModel, QueryWithLimit

### Community 2 - "QuizViewModel.kt"
Cohesion: 0.17
Nodes (3): TtsAccent, UK, US

### Community 3 - "PreferencesDataStore"
Cohesion: 0.07
Nodes (6): Keys, PreferencesDataStore, ThemeMode, DARK, LIGHT, SYSTEM

### Community 5 - "FsrsScheduler"
Cohesion: 0.17
Nodes (4): WordProgress, FsrsScheduler, ReviewScheduleResult, ScheduleStep

### Community 7 - "WordDao"
Cohesion: 0.17
Nodes (3): WordWithProgress, WordDao, WordSummaryRow

### Community 8 - "PracticeScreen.kt"
Cohesion: 0.10
Nodes (3): PracticeDeckCard(), PracticeScreen(), QuizModeCard()

### Community 10 - "CefrLevel"
Cohesion: 0.05
Nodes (26): CefrLevel, A1, A2, B1, B2, C1, PartOfSpeech, ADJECTIVE (+18 more)

### Community 12 - "ProgressDao"
Cohesion: 0.15
Nodes (3): ActivityDao, ProgressDao, DailyActivityEntity

### Community 13 - "DecksViewModel.kt"
Cohesion: 0.12
Nodes (4): DeckDetailUiState, DeckDetailViewModel, DecksUiState, DecksViewModel

### Community 14 - "AppUpdateManager.kt"
Cohesion: 0.08
Nodes (9): AppViewModel, RemoteAppVersionDto, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto, SozLabApiClient, AppUpdateManager (+1 more)

### Community 15 - "CommonComponents.kt"
Cohesion: 0.07
Nodes (8): BentoBox(), CefrBadge(), WordDetailBottomSheet(), WordListItem(), CreateListDialog(), DeckCard(), DecksScreen(), DeckTabPill()

### Community 16 - "MainActivity.kt"
Cohesion: 0.07
Nodes (5): DeckDetailScreen(), OnboardingScreen(), MainActivity, SozLabRoot(), TopLevelTab

### Community 17 - "main.py"
Cohesion: 0.10
Nodes (18): Settings, close_pool(), get_pool(), init_pool(), lifespan(), app_version(), AppVersionDto, DeckDto (+10 more)

### Community 19 - "QuizGenerator"
Cohesion: 0.10
Nodes (25): Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN, QuizGenerator, QuizMode (+17 more)

### Community 22 - "BackupRepository.kt"
Cohesion: 0.20
Nodes (10): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress (+2 more)

### Community 23 - "QuizScreens.kt"
Cohesion: 0.08
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

### Community 26 - "QuizViewModel"
Cohesion: 0.16
Nodes (3): MatchingState, QuizUiState, QuizViewModel

### Community 28 - "Composable"
Cohesion: 0.25
Nodes (10): ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen(), QuizSetupScreen() (+2 more)

### Community 31 - "Build & Run"
Cohesion: 0.25
Nodes (7): Android (`app/`), Backend (`backend/`), Build & Run, Features, Repository Structure, So'zLab — Modern English–Uzbek Vocabulary Platform, Web (`web/`)

### Community 37 - "App.tsx"
Cohesion: 0.18
Nodes (25): lucide-react, react, App(), Route, SozLabShell(), CefrBadge(), TopBar(), TopBarProps (+17 more)

### Community 38 - "package.json"
Cohesion: 0.09
Nodes (29): react-dom, tailwindcss, @tailwindcss/vite, @types/react, @types/react-dom, typescript, vite, @vitejs/plugin-react (+21 more)

### Community 40 - "StatsScreen.kt"
Cohesion: 0.17
Nodes (3): toUiStrings(), StatHighlightCard(), StatsScreen()

### Community 41 - "toDomain"
Cohesion: 0.11
Nodes (10): CefrStatProjection, DeckWithStats, toDomain(), toEntity(), SrsState, LEARNING, NEW, RELEARNING (+2 more)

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
Cohesion: 0.07
Nodes (3): CefrFilterPill(), DictionaryScreen(), ShaderBrush

### Community 46 - "CommonComponents.tsx"
Cohesion: 0.11
Nodes (23): CEFR_BADGE_CLASSES, formatNextReview(), WordDetailViewProps, UiStrings, SozLabContextValue, StoredDeck, StoredWord, CefrLevel (+15 more)

### Community 47 - "VocabRepository.kt"
Cohesion: 0.16
Nodes (4): SeedDataLoader, SeedDeck, SeedPayload, SeedWord

### Community 48 - "compilerOptions"
Cohesion: 0.11
Nodes (18): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleDetection, moduleResolution (+10 more)

### Community 49 - "StatsViewModel.kt"
Cohesion: 0.29
Nodes (3): DayBarPoint, StatsUiState, StatsViewModel

### Community 50 - "DecksScreen.tsx"
Cohesion: 0.29
Nodes (14): WordDetailBottomSheet(), WordInspectorPanel(), WordListItem(), DeckDetailScreen(), AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen() (+6 more)

### Community 51 - "AppLanguage"
Cohesion: 0.33
Nodes (4): AppLanguage, ENGLISH, UZBEK, UiStrings

### Community 52 - "Word"
Cohesion: 0.24
Nodes (4): Deck, UserPreferences, Word, WordListEntry

### Community 58 - "So'zLab — Modern English–Uzbek Vocabulary Web App"
Cohesion: 0.40
Nodes (4): Build, Features, Run Locally, So'zLab — Modern English–Uzbek Vocabulary Web App

## Knowledge Gaps
- **66 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+61 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 353 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **20 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `QuizViewModel.kt`, `PreferencesDataStore`, `FsrsScheduler`, `WordDao`, `DeckDao`, `CefrLevel`, `ProgressDao`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `StatsViewModel.kt`, `SettingsViewModel.kt`, `FlashcardViewModel`, `PracticeViewModel.kt`, `QuizViewModel`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _66 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0846774193548387 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `CefrLevel` to `DictionaryViewModel.kt`, `PreferencesDataStore`, `SettingsScreen.kt`, `toDomain`, `DictionaryScreen.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `CommonComponents.kt`, `SettingsViewModel.kt`, `BackupRepository.kt`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `PreferencesDataStore` be split into smaller, more focused modules?**
  _Cohesion score 0.06606606606606606 - nodes in this community are weakly interconnected._
- **Why does `PreferencesDataStore` connect `PreferencesDataStore` to `DictionaryViewModel.kt`, `QuizViewModel.kt`, `StudyReminderWorker.kt`, `toDomain`, `VocabRepository`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `StatsViewModel.kt`, `AppLanguage`, `Word`, `FlashcardViewModel`, `BackupRepository.kt`, `PracticeViewModel.kt`, `SettingsViewModel.kt`, `QuizViewModel`?**
  _High betweenness centrality (0.052) - this node is a cross-community bridge._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12183908045977011 - nodes in this community are weakly interconnected._