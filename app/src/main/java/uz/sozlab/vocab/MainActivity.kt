package uz.sozlab.vocab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
            val updateState by appViewModel.updateState.collectAsStateWithLifecycle()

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
                        SystemBarStyle.dark(0xFF091121.toInt())
                    } else {
                        SystemBarStyle.light(0xFFEAF1FF.toInt(), 0xFFEAF1FF.toInt())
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

                    updateState.availableUpdate?.let { update ->
                        val isUz = loadedPrefs.uiLanguage == AppLanguage.UZBEK
                        AlertDialog(
                            onDismissRequest = {
                                if (!update.forceUpdate && !updateState.isDownloading) {
                                    appViewModel.dismissUpdate()
                                }
                            },
                            title = {
                                Text(
                                    text = if (isUz) {
                                        "Yangi versiya mavjud (${update.latestVersionName})"
                                    } else {
                                        "Update Available (${update.latestVersionName})"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    val notes = if (isUz) {
                                        update.releaseNotesUz.ifBlank { update.releaseNotesEn }
                                    } else {
                                        update.releaseNotesEn.ifBlank { update.releaseNotesUz }
                                    }
                                    Text(
                                        text = notes.ifBlank {
                                            if (isUz) "Ilovaning yaxshilangan yangi versiyasini o'rnating."
                                            else "A newer version of So'zLab is ready to install."
                                        }
                                    )
                                    if (updateState.isDownloading) {
                                        LinearProgressIndicator(
                                            progress = { updateState.downloadProgress },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text(
                                            text = if (isUz) {
                                                "Yuklanmoqda: ${(updateState.downloadProgress * 100).toInt()}%"
                                            } else {
                                                "Downloading: ${(updateState.downloadProgress * 100).toInt()}%"
                                            },
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    if (updateState.needsInstallPermission) {
                                        Text(
                                            text = if (isUz) {
                                                "Davom etish uchun sozlamalardan ilova o'rnatishga ruxsat bering."
                                            } else {
                                                "Please allow installing updates from this app in Settings, then tap Update Now again."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    updateState.errorMessage?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = appViewModel::installUpdate,
                                    enabled = !updateState.isDownloading
                                ) {
                                    Text(if (isUz) "Yangilash" else "Update Now")
                                }
                            },
                            dismissButton = if (!update.forceUpdate && !updateState.isDownloading) {
                                {
                                    TextButton(onClick = appViewModel::dismissUpdate) {
                                        Text(if (isUz) "Keyinroq" else "Later")
                                    }
                                }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

private data class TopLevelTab(
    val route: SozLabRoute,
    val label: String,
    val icon: ImageVector,
    val accentColor: androidx.compose.ui.graphics.Color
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
        TopLevelTab(SozLabRoute.Home, strings.navSearch, Icons.Rounded.Search, androidx.compose.ui.graphics.Color(0xFF2563EB)),
        TopLevelTab(SozLabRoute.Decks, strings.navDecks, Icons.Rounded.FolderCopy, androidx.compose.ui.graphics.Color(0xFF059669)),
        TopLevelTab(SozLabRoute.Practice, strings.navPractice, Icons.Rounded.School, androidx.compose.ui.graphics.Color(0xFFD97706)),
        TopLevelTab(SozLabRoute.Progress, strings.navProgress, Icons.Rounded.BarChart, androidx.compose.ui.graphics.Color(0xFF7C3AED))
    )

    val showBottomBar = currentDestination?.let { dest ->
        dest.hasRoute<SozLabRoute.Home>() ||
            dest.hasRoute<SozLabRoute.Practice>() ||
            dest.hasRoute<SozLabRoute.Decks>() ||
            dest.hasRoute<SozLabRoute.Progress>()
    } ?: false

    val isOnHome = currentDestination?.hasRoute<SozLabRoute.Home>() == true
    BackHandler(enabled = showBottomBar && !isOnHome) {
        navController.navigate(SozLabRoute.Home) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = tokens.navBg,
                        border = BorderStroke(1.dp, tokens.border),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    SozLabRoute.Home -> currentDestination?.hasRoute<SozLabRoute.Home>() == true
                                    SozLabRoute.Practice -> currentDestination?.hasRoute<SozLabRoute.Practice>() == true
                                    SozLabRoute.Decks -> currentDestination?.hasRoute<SozLabRoute.Decks>() == true
                                    SozLabRoute.Progress -> currentDestination?.hasRoute<SozLabRoute.Progress>() == true
                                    else -> false
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) {
                                        tab.accentColor
                                    } else {
                                        tab.accentColor.copy(alpha = if (tokens.isDark) 0.14f else 0.08f)
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (selected) {
                                            tab.accentColor
                                        } else {
                                            tab.accentColor.copy(alpha = if (tokens.isDark) 0.28f else 0.20f)
                                        }
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            tint = if (selected) androidx.compose.ui.graphics.Color.White else tab.accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (selected) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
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
                    onReviewWeakWords = {
                        navController.navigate(
                            SozLabRoute.Flashcards(uz.sozlab.vocab.core.data.repository.VocabRepository.WEAK_WORDS_DECK_ID)
                        )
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
