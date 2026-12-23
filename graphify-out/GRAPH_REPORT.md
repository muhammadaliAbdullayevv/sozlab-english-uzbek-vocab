# Graph Report - englishvocabapp  (2026-12-24)

## Corpus Check
- 92 files · ~68,025 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 20 file(s) not represented in the graph (top: .xml 9, (none) 2, .properties 2)

## Summary
- 1211 nodes · 2952 edges · 59 communities (34 shown, 25 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `bc50701f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- WordEntity
- DictionaryViewModel.kt
- QuizViewModel.kt
- PreferencesDataStore
- SettingsScreen.kt
- CefrLevel
- StudyReminderWorker.kt
- WordDao
- PracticeScreen.kt
- DeckDao
- CefrLevel
- VocabRepository
- AppViewModel.kt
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
- Theme.kt
- vps_setup_root.sh
- QuizViewModel
- PronunciationPlayer
- NoOpSyncRepository
- SozLabDatabaseTest.kt
- Build & Run
- CLAUDE.md
- RecognitionListener
- App.tsx
- package.json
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
- ThemeMode
- Word
- FlashcardViewModel
- StatsViewModel.kt
- So'zLab — Modern English–Uzbek Vocabulary Web App
- FlashcardScreen

## God Nodes (most connected - your core abstractions)
1. `VocabRepository` - 56 edges
2. `PreferencesDataStore` - 41 edges
3. `WordDao` - 28 edges
4. `WordEntity` - 25 edges
5. `SozLabDatabase` - 24 edges
6. `DeckDao` - 24 edges
7. `DeckEntity` - 24 edges
8. `SettingsViewModel` - 24 edges
9. `PronunciationPlayer` - 23 edges
10. `QuizViewModel` - 23 edges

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

## Communities (59 total, 25 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.23
Nodes (5): DailyActivityEntity, UserWordProgressEntity, WordEntity, WordFtsEntity, SozLabDatabase

### Community 1 - "DictionaryViewModel.kt"
Cohesion: 0.09
Nodes (3): DictionaryUiState, DictionaryViewModel, FilterParams

### Community 2 - "QuizViewModel.kt"
Cohesion: 0.18
Nodes (6): AppLanguage, ENGLISH, UZBEK, TtsAccent, UK, US

### Community 5 - "CefrLevel"
Cohesion: 0.07
Nodes (20): CefrLevel, A1, A2, B1, B2, C1, SrsState, LEARNING (+12 more)

### Community 6 - "StudyReminderWorker.kt"
Cohesion: 0.05
Nodes (5): ActivityDao, ProgressDao, DatabaseModule, ReminderScheduler, StudyReminderWorker

### Community 8 - "PracticeScreen.kt"
Cohesion: 0.11
Nodes (5): toUiStrings(), UiStrings, PracticeDeckCard(), PracticeScreen(), QuizModeCard()

### Community 9 - "DeckDao"
Cohesion: 0.15
Nodes (3): DeckDao, DeckEntity, DeckWordCrossRef

### Community 10 - "CefrLevel"
Cohesion: 0.14
Nodes (5): DailyActivity, StreakCalculator, AppUpdateDtoTest, QuizGeneratorTest, StreakCalculatorTest

### Community 13 - "DecksViewModel.kt"
Cohesion: 0.14
Nodes (4): DeckDetailUiState, DeckDetailViewModel, DecksUiState, DecksViewModel

### Community 14 - "AppUpdateManager.kt"
Cohesion: 0.10
Nodes (7): RemoteAppVersionDto, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto, SozLabApiClient, AppUpdateManager

### Community 15 - "CommonComponents.kt"
Cohesion: 0.08
Nodes (6): BentoBox(), CefrBadge(), WordDetailBottomSheet(), WordListItem(), StatHighlightCard(), StatsScreen()

### Community 16 - "MainActivity.kt"
Cohesion: 0.08
Nodes (5): DeckDetailScreen(), OnboardingScreen(), MainActivity, SozLabRoot(), TopLevelTab

### Community 17 - "main.py"
Cohesion: 0.10
Nodes (18): Settings, close_pool(), get_pool(), init_pool(), lifespan(), app_version(), AppVersionDto, DeckDto (+10 more)

### Community 19 - "QuizGenerator"
Cohesion: 0.10
Nodes (25): Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN, QuizGenerator, QuizMode (+17 more)

### Community 22 - "BackupRepository.kt"
Cohesion: 0.32
Nodes (8): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress

### Community 26 - "QuizViewModel"
Cohesion: 0.09
Nodes (13): ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen(), QuizSetupScreen() (+5 more)

### Community 31 - "Build & Run"
Cohesion: 0.25
Nodes (7): Android (`app/`), Backend (`backend/`), Build & Run, Features, Repository Structure, So'zLab — Modern English–Uzbek Vocabulary Platform, Web (`web/`)

### Community 37 - "App.tsx"
Cohesion: 0.18
Nodes (25): lucide-react, react, App(), Route, SozLabShell(), CefrBadge(), TopBar(), TopBarProps (+17 more)

### Community 38 - "package.json"
Cohesion: 0.09
Nodes (29): react-dom, tailwindcss, @tailwindcss/vite, @types/react, @types/react-dom, typescript, vite, @vitejs/plugin-react (+21 more)

### Community 41 - "toDomain"
Cohesion: 0.10
Nodes (13): CefrStatProjection, DeckWithStats, toDomain(), toEntity(), PartOfSpeech, ADJECTIVE, ADVERB, CONJUNCTION (+5 more)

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
Cohesion: 0.08
Nodes (3): CefrFilterPill(), DictionaryScreen(), ShaderBrush

### Community 46 - "CommonComponents.tsx"
Cohesion: 0.11
Nodes (23): CEFR_BADGE_CLASSES, formatNextReview(), WordDetailViewProps, UiStrings, SozLabContextValue, StoredDeck, StoredWord, CefrLevel (+15 more)

### Community 47 - "VocabRepository.kt"
Cohesion: 0.23
Nodes (4): SeedDataLoader, SeedDeck, SeedPayload, SeedWord

### Community 48 - "compilerOptions"
Cohesion: 0.11
Nodes (18): compilerOptions, allowImportingTsExtensions, isolatedModules, jsx, lib, module, moduleDetection, moduleResolution (+10 more)

### Community 49 - "DecksScreen.kt"
Cohesion: 0.11
Nodes (4): CreateListDialog(), DeckCard(), DecksScreen(), DeckTabPill()

### Community 50 - "DecksScreen.tsx"
Cohesion: 0.29
Nodes (14): WordDetailBottomSheet(), WordInspectorPanel(), WordListItem(), DeckDetailScreen(), AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen() (+6 more)

### Community 51 - "ThemeMode"
Cohesion: 0.40
Nodes (4): ThemeMode, DARK, LIGHT, SYSTEM

### Community 52 - "Word"
Cohesion: 0.20
Nodes (4): Deck, UserPreferences, Word, WordProgress

### Community 54 - "StatsViewModel.kt"
Cohesion: 0.12
Nodes (6): StreakSummary, PracticeUiState, PracticeViewModel, DayBarPoint, StatsUiState, StatsViewModel

### Community 58 - "So'zLab — Modern English–Uzbek Vocabulary Web App"
Cohesion: 0.40
Nodes (4): Build, Features, Run Locally, So'zLab — Modern English–Uzbek Vocabulary Web App

### Community 60 - "FlashcardScreen"
Cohesion: 0.36
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

## Knowledge Gaps
- **66 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+61 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 348 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **25 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `QuizViewModel.kt`, `PreferencesDataStore`, `CefrLevel`, `StudyReminderWorker.kt`, `WordDao`, `DeckDao`, `CefrLevel`, `AppViewModel.kt`, `DecksViewModel.kt`, `AppUpdateManager.kt`, `VocabRepository.kt`, `SettingsViewModel.kt`, `FlashcardViewModel`, `StatsViewModel.kt`, `QuizViewModel`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _66 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08817204301075268 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `CefrLevel` to `DictionaryViewModel.kt`, `PreferencesDataStore`, `SettingsScreen.kt`, `toDomain`, `CefrLevel`, `VocabRepository`, `AppViewModel.kt`, `DictionaryScreen.kt`, `CommonComponents.kt`, `SettingsViewModel.kt`, `BackupRepository.kt`?**
  _High betweenness centrality (0.060) - this node is a cross-community bridge._
- **Should `PreferencesDataStore` be split into smaller, more focused modules?**
  _Cohesion score 0.07661290322580645 - nodes in this community are weakly interconnected._
- **Why does `PreferencesDataStore` connect `PreferencesDataStore` to `DictionaryViewModel.kt`, `QuizViewModel.kt`, `StudyReminderWorker.kt`, `toDomain`, `VocabRepository`, `AppViewModel.kt`, `DecksViewModel.kt`, `ThemeMode`, `Word`, `FlashcardViewModel`, `BackupRepository.kt`, `StatsViewModel.kt`, `SettingsViewModel.kt`, `QuizViewModel`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `SettingsScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12561576354679804 - nodes in this community are weakly interconnected._