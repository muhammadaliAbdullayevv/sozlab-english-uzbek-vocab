package uz.sozlab.vocab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dagger.hilt.android.AndroidEntryPoint
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.ThemeMode
import uz.sozlab.vocab.core.ui.components.toUiStrings
import uz.sozlab.vocab.core.ui.theme.SozLabTheme
import uz.sozlab.vocab.feature.dictionary.DictionaryScreen
import uz.sozlab.vocab.feature.flashcards.FlashcardScreen
import uz.sozlab.vocab.feature.lists.DeckDetailScreen
import uz.sozlab.vocab.feature.lists.DecksScreen
import uz.sozlab.vocab.feature.navigation.SozLabRoute
import uz.sozlab.vocab.feature.onboarding.OnboardingScreen
import uz.sozlab.vocab.feature.practice.PracticeScreen
import uz.sozlab.vocab.feature.quiz.QuizSessionScreen
import uz.sozlab.vocab.feature.quiz.QuizSetupScreen
import uz.sozlab.vocab.feature.settings.SettingsScreen
import uz.sozlab.vocab.feature.stats.StatsScreen

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = hiltViewModel()
            val prefs by appViewModel.preferences.collectAsStateWithLifecycle()

            val darkTheme = when (prefs?.themeMode ?: ThemeMode.SYSTEM) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            SozLabTheme(darkTheme = darkTheme) {
                val loadedPrefs = prefs
                if (loadedPrefs == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    SozLabRoot(
                        onboardingCompleted = loadedPrefs.onboardingCompleted,
                        uiLanguage = loadedPrefs.uiLanguage,
                        onCompleteOnboarding = appViewModel::completeOnboarding
                    )
                }
            }
        }
    }
}

private data class TopLevelTab(
    val route: SozLabRoute,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun SozLabRoot(
    onboardingCompleted: Boolean,
    uiLanguage: AppLanguage,
    onCompleteOnboarding: (
        uiLanguage: AppLanguage,
        targetLevel: uz.sozlab.vocab.core.domain.model.CefrLevel,
        dailyGoalXp: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) -> Unit
) {
    val navController = rememberNavController()
    val strings = uiLanguage.toUiStrings()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val tabs = listOf(
        TopLevelTab(SozLabRoute.Home, strings.navSearch, Icons.Rounded.Search),
        TopLevelTab(SozLabRoute.Practice, strings.navPractice, Icons.Rounded.School),
        TopLevelTab(SozLabRoute.Decks, strings.navDecks, Icons.Rounded.FolderCopy),
        TopLevelTab(SozLabRoute.Progress, strings.navProgress, Icons.Rounded.BarChart)
    )

    val showBottomBar = currentDestination?.let { dest ->
        dest.hasRoute<SozLabRoute.Home>() ||
            dest.hasRoute<SozLabRoute.Practice>() ||
            dest.hasRoute<SozLabRoute.Decks>() ||
            dest.hasRoute<SozLabRoute.Progress>()
    } ?: false

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        tabs.forEach { tab ->
                            val selected = when (tab.route) {
                                SozLabRoute.Home -> currentDestination?.hasRoute<SozLabRoute.Home>() == true
                                SozLabRoute.Practice -> currentDestination?.hasRoute<SozLabRoute.Practice>() == true
                                SozLabRoute.Decks -> currentDestination?.hasRoute<SozLabRoute.Decks>() == true
                                SozLabRoute.Progress -> currentDestination?.hasRoute<SozLabRoute.Progress>() == true
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (onboardingCompleted) SozLabRoute.Home else SozLabRoute.Onboarding,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<SozLabRoute.Onboarding> {
                OnboardingScreen(
                    onFinish = { lang, level, xp, rem, hour, min ->
                        onCompleteOnboarding(lang, level, xp, rem, hour, min)
                        navController.navigate(SozLabRoute.Home) {
                            popUpTo<SozLabRoute.Onboarding> { inclusive = true }
                        }
                    }
                )
            }

            composable<SozLabRoute.Home> {
                DictionaryScreen(
                    onOpenSettings = { navController.navigate(SozLabRoute.Settings) }
                )
            }

            composable<SozLabRoute.Practice> {
                PracticeScreen(
                    onStartFlashcards = { navController.navigate(SozLabRoute.Flashcards()) },
                    onStartQuizMode = { mode ->
                        navController.navigate(SozLabRoute.QuizSession(modeName = mode.name))
                    },
                    onOpenDeck = { deckId -> navController.navigate(SozLabRoute.DeckDetail(deckId)) },
                    onOpenSettings = { navController.navigate(SozLabRoute.Settings) }
                )
            }

            composable<SozLabRoute.Decks> {
                DecksScreen(
                    onOpenDeck = { deckId -> navController.navigate(SozLabRoute.DeckDetail(deckId)) },
                    onOpenBookmarksInDictionary = {
                        navController.navigate(SozLabRoute.Home) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable<SozLabRoute.DeckDetail> {
                DeckDetailScreen(
                    onBack = { navController.popBackStack() },
                    onStudyDeck = { deckId -> navController.navigate(SozLabRoute.Flashcards(deckId)) },
                    onQuizDeck = { deckId -> navController.navigate(SozLabRoute.QuizSetup(deckId)) }
                )
            }

            composable<SozLabRoute.Progress> {
                StatsScreen(
                    onOpenSettings = { navController.navigate(SozLabRoute.Settings) }
                )
            }

            composable<SozLabRoute.Flashcards> {
                FlashcardScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable<SozLabRoute.QuizSetup> { backStackEntry ->
                val route = backStackEntry.toRoute<SozLabRoute.QuizSetup>()
                QuizSetupScreen(
                    isUzbek = strings.isUzbek,
                    onBack = { navController.popBackStack() },
                    onSelectMode = { mode ->
                        navController.navigate(SozLabRoute.QuizSession(mode.name, route.deckId))
                    }
                )
            }

            composable<SozLabRoute.QuizSession> {
                QuizSessionScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable<SozLabRoute.Settings> {
                SettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
