package uz.sozlab.vocab.feature.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.usecase.QuizMode
import uz.sozlab.vocab.core.ui.components.CefrBadge
import uz.sozlab.vocab.core.ui.components.toUiStrings

@Composable
fun PracticeScreen(
    onStartFlashcards: () -> Unit,
    onStartQuizMode: (QuizMode) -> Unit,
    onOpenDeck: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: PracticeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = state.uiLanguage.toUiStrings()
    val goalProgress = (state.streak.todayXp.toFloat() / state.dailyGoalXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.navPractice,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = strings.settingsTitle)
                }
            }
        }

        // Flashcards & Daily Goal Card (Neo-Bento Cobalt 3D)
        item {
            val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()
            uz.sozlab.vocab.core.ui.components.BentoBox(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                borderColor = tokens.primaryDark,
                lipColor = tokens.primaryDark,
                borderWidth = 2.dp,
                lipHeight = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    androidx.compose.ui.graphics.Color(0xFF2563EB),
                                    androidx.compose.ui.graphics.Color(0xFF1D4ED8)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.todayGoal,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                            Text(
                                text = "${state.streak.todayXp} / ${state.dailyGoalXp} XP",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                        }
                        LinearProgressIndicator(
                            progress = { goalProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = androidx.compose.ui.graphics.Color(0xFFFBBF24),
                            trackColor = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f)
                        )
                        Text(
                            text = if (state.dueCount > 0) {
                                "${state.dueCount} ${strings.dueNow}"
                            } else {
                                strings.allCaughtUp
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.92f)
                        )
                        Button(
                            onClick = onStartFlashcards,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color.White,
                                contentColor = androidx.compose.ui.graphics.Color(0xFF1D4ED8)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.dueCount > 0) {
                                    "${strings.reviewDueCards} (${state.dueCount})"
                                } else {
                                    strings.learnNewWords
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = strings.quickQuiz,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuizShortcutCard(
                        title = if (strings.isUzbek) "Ko'p tanlov" else "Multiple Choice",
                        subtitle = "EN ↔ UZ",
                        icon = Icons.Rounded.Quiz,
                        onClick = { onStartQuizMode(QuizMode.MULTIPLE_CHOICE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuizShortcutCard(
                        title = if (strings.isUzbek) "Yozma mashq" else "Typing",
                        subtitle = if (strings.isUzbek) "Imlo testi" else "Spelling",
                        icon = Icons.Rounded.Keyboard,
                        onClick = { onStartQuizMode(QuizMode.TYPING) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuizShortcutCard(
                        title = if (strings.isUzbek) "Juftlash" else "Matching",
                        subtitle = if (strings.isUzbek) "So'zlarni ulang" else "Pair words",
                        icon = Icons.Rounded.GridView,
                        onClick = { onStartQuizMode(QuizMode.MATCHING) },
                        modifier = Modifier.weight(1f)
                    )
                    QuizShortcutCard(
                        title = if (strings.isUzbek) "Tinglash" else "Listening",
                        subtitle = if (strings.isUzbek) "Talaffuz testi" else "Audio quiz",
                        icon = Icons.Rounded.Headphones,
                        onClick = { onStartQuizMode(QuizMode.LISTENING) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Text(
                text = strings.recommendedDecks,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.recommendedDecks, key = { it.id }) { deck ->
                    PracticeDeckCard(
                        deck = deck,
                        isUzbek = strings.isUzbek,
                        wordsLabel = strings.wordsCount,
                        onClick = { onOpenDeck(deck.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()
    uz.sozlab.vocab.core.ui.components.BentoBox(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.border,
        lipColor = tokens.borderLip,
        borderWidth = 1.5.dp,
        lipHeight = 3.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PracticeDeckCard(
    deck: Deck,
    isUzbek: Boolean,
    wordsLabel: String,
    onClick: () -> Unit
) {
    val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()
    uz.sozlab.vocab.core.ui.components.BentoBox(
        modifier = Modifier.width(196.dp),
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.border,
        lipColor = tokens.borderLip,
        borderWidth = 1.5.dp,
        lipHeight = 3.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            deck.cefrLevel?.let { CefrBadge(it) }
            Text(
                text = if (isUzbek) deck.titleUz else deck.titleEn,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${deck.wordCount} $wordsLabel · ${deck.masteredCount}/${deck.wordCount}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val progress = if (deck.wordCount > 0) deck.masteredCount.toFloat() / deck.wordCount else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
    }
}
