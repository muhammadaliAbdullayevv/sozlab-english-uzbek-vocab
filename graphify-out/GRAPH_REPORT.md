# Graph Report - englishvocabapp  (2026-12-23)

## Corpus Check
- 64 files · ~36,185 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 18 file(s) not represented in the graph (top: .xml 8, (none) 2, .properties 2)

## Summary
- 843 nodes · 2209 edges · 39 communities (21 shown, 18 thin omitted)
- Extraction: 100% EXTRACTED · 0% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- WordEntity
- DictionaryViewModel.kt
- Word
- BackupRepository.kt
- StudyRating
- StudyReminderWorker.kt
- WordDao
- PreferencesDataStore
- DeckDao
- QuizGeneratorTest.kt
- VocabRepository
- ProgressDao
- DecksViewModel.kt
- Inject
- CommonComponents.kt
- MainActivity.kt
- main.py
- PreferencesDataStore
- QuizScreens.kt
- SettingsViewModel.kt
- DispatcherModule.kt
- SozLabRoute
- QuizScreens.kt
- Theme.kt
- vps_setup_root.sh
- PracticeScreen.kt
- SozLabDatabase
- SozLabDatabaseTest.kt
- So'zLab — Modern English–Uzbek Vocabulary App
- CLAUDE.md
- PartOfSpeech
- toUiStrings
- ThemeMode

## God Nodes (most connected - your core abstractions)
1. `VocabRepository` - 56 edges
2. `PreferencesDataStore` - 40 edges
3. `Word` - 39 edges
4. `CefrLevel` - 37 edges
5. `AppLanguage` - 32 edges
6. `WordDao` - 28 edges
7. `WordEntity` - 25 edges
8. `SozLabDatabase` - 24 edges
9. `DeckDao` - 24 edges
10. `DeckEntity` - 24 edges

## Surprising Connections (you probably didn't know these)
- `FsrsSchedulerTest` --calls--> `FsrsScheduler`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/srs/FsrsSchedulerTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/srs/FsrsScheduler.kt
- `QuizGeneratorTest` --calls--> `QuizGenerator`  [INFERRED]
  app/src/test/java/uz/sozlab/vocab/core/domain/usecase/QuizGeneratorTest.kt → app/src/main/java/uz/sozlab/vocab/core/domain/usecase/QuizGenerator.kt
- `AppViewModel` --references--> `PronunciationPlayer`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/audio/PronunciationPlayer.kt
- `AppViewModel` --references--> `PreferencesDataStore`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/local/PreferencesDataStore.kt
- `AppViewModel` --references--> `VocabRepository`  [EXTRACTED]
  app/src/main/java/uz/sozlab/vocab/AppViewModel.kt → app/src/main/java/uz/sozlab/vocab/core/data/repository/VocabRepository.kt

## Import Cycles
- None detected.

## Communities (39 total, 18 thin omitted)

### Community 0 - "WordEntity"
Cohesion: 0.20
Nodes (8): CefrStatProjection, DeckWithStats, DeckEntity, DeckWordCrossRef, UserWordProgressEntity, WordEntity, WordFtsEntity, toEntity()

### Community 1 - "DictionaryViewModel.kt"
Cohesion: 0.11
Nodes (3): SyncStatus, DictionaryUiState, DictionaryViewModel

### Community 2 - "Word"
Cohesion: 0.06
Nodes (19): PronunciationPlayer, Word, Listening, MatchingRound, MultipleChoice, QuizDirection, EN_TO_UZ, UZ_TO_EN (+11 more)

### Community 3 - "BackupRepository.kt"
Cohesion: 0.20
Nodes (10): BackupCustomDeck, BackupCustomWord, BackupDailyActivity, BackupDeckRef, BackupPayload, BackupPreferences, BackupRepository, BackupWordProgress (+2 more)

### Community 5 - "StudyRating"
Cohesion: 0.09
Nodes (16): SrsState, LEARNING, NEW, RELEARNING, REVIEW, StudyRating, AGAIN, EASY (+8 more)

### Community 8 - "PreferencesDataStore"
Cohesion: 0.09
Nodes (5): Keys, PreferencesDataStore, TtsAccent, UK, US

### Community 11 - "VocabRepository"
Cohesion: 0.07
Nodes (10): toDomain(), VocabRepository, CefrMasteryStat, DailyActivity, StreakCalculator, StreakSummary, DayBarPoint, StatsUiState (+2 more)

### Community 12 - "ProgressDao"
Cohesion: 0.19
Nodes (3): ActivityDao, ProgressDao, DailyActivityEntity

### Community 13 - "DecksViewModel.kt"
Cohesion: 0.13
Nodes (7): Deck, DeckDetailUiState, DeckDetailViewModel, DecksUiState, DecksViewModel, PracticeUiState, PracticeViewModel

### Community 14 - "Inject"
Cohesion: 0.07
Nodes (11): SeedDataLoader, SeedDeck, SeedPayload, SeedWord, RemoteDeckDto, RemoteHealthDto, RemoteWordDto, RemoteWordsPageDto (+3 more)

### Community 15 - "CommonComponents.kt"
Cohesion: 0.21
Nodes (5): CefrBadge(), WordDetailBottomSheet(), WordListItem(), DictionaryScreen(), DeckDetailScreen()

### Community 16 - "MainActivity.kt"
Cohesion: 0.06
Nodes (10): AddCustomWordDialog(), CreateListDialog(), DeckCard(), DecksScreen(), OnboardingScreen(), SettingSectionCard(), SettingsScreen(), MainActivity (+2 more)

### Community 17 - "main.py"
Cohesion: 0.13
Nodes (14): Settings, close_pool(), get_pool(), init_pool(), lifespan(), DeckDto, export_words(), get_word() (+6 more)

### Community 18 - "PreferencesDataStore"
Cohesion: 0.21
Nodes (5): AppViewModel, AppLanguage, ENGLISH, UZBEK, UserPreferences

### Community 19 - "QuizScreens.kt"
Cohesion: 0.17
Nodes (10): ListeningQuestionView(), MatchingRoundView(), MatchTile(), MultipleChoiceView(), OptionCard(), QuizModeCard(), QuizSessionScreen(), QuizSetupScreen() (+2 more)

### Community 22 - "SozLabRoute"
Cohesion: 0.28
Nodes (11): DeckDetail, Decks, Flashcards, Home, Onboarding, Practice, Progress, QuizSession (+3 more)

### Community 23 - "QuizScreens.kt"
Cohesion: 0.12
Nodes (4): FlashcardScreen(), FlashcardSummaryView(), RatingButton(), SummaryStat()

### Community 26 - "PracticeScreen.kt"
Cohesion: 0.11
Nodes (5): PracticeDeckCard(), PracticeScreen(), QuizShortcutCard(), StatHighlightCard(), StatsScreen()

### Community 31 - "So'zLab — Modern English–Uzbek Vocabulary App"
Cohesion: 0.33
Nodes (5): Build & Run (Android), Features, Project Structure, Run Backend Locally, So'zLab — Modern English–Uzbek Vocabulary App

### Community 36 - "PartOfSpeech"
Cohesion: 0.11
Nodes (15): CefrLevel, A1, A2, B1, B2, C1, PartOfSpeech, ADJECTIVE (+7 more)

### Community 40 - "ThemeMode"
Cohesion: 0.29
Nodes (4): ThemeMode, DARK, LIGHT, SYSTEM

## Knowledge Gaps
- **33 isolated node(s):** `A1`, `A2`, `B1`, `B2`, `C1` (+28 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 195 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `VocabRepository` connect `VocabRepository` to `WordEntity`, `DictionaryViewModel.kt`, `Word`, `StudyRating`, `WordDao`, `PreferencesDataStore`, `DeckDao`, `ProgressDao`, `DecksViewModel.kt`, `Inject`, `PreferencesDataStore`, `SettingsViewModel.kt`, `SozLabDatabase`?**
  _High betweenness centrality (0.130) - this node is a cross-community bridge._
- **What connects `A1`, `A2`, `B1` to the rest of the system?**
  _33 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `DictionaryViewModel.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11231884057971014 - nodes in this community are weakly interconnected._
- **Why does `CefrLevel` connect `PartOfSpeech` to `WordEntity`, `DictionaryViewModel.kt`, `Word`, `BackupRepository.kt`, `DecksScreen.kt`, `StudyRating`, `PreferencesDataStore`, `QuizGeneratorTest.kt`, `VocabRepository`, `DecksViewModel.kt`, `CommonComponents.kt`, `PreferencesDataStore`, `SettingsViewModel.kt`?**
  _High betweenness centrality (0.116) - this node is a cross-community bridge._
- **Should `Word` be split into smaller, more focused modules?**
  _Cohesion score 0.06349206349206349 - nodes in this community are weakly interconnected._
- **Why does `AppLanguage` connect `PreferencesDataStore` to `DictionaryViewModel.kt`, `Word`, `BackupRepository.kt`, `DecksScreen.kt`, `StudyRating`, `StudyReminderWorker.kt`, `toUiStrings`, `PreferencesDataStore`, `VocabRepository`, `DecksViewModel.kt`, `MainActivity.kt`, `SettingsViewModel.kt`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `DecksScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08287961282516637 - nodes in this community are weakly interconnected._