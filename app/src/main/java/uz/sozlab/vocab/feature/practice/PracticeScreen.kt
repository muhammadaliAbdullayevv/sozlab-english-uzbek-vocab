package uz.sozlab.vocab.feature.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.usecase.QuizMode
import uz.sozlab.vocab.core.ui.components.CefrBadge
import uz.sozlab.vocab.core.ui.components.toUiStrings
import uz.sozlab.vocab.core.ui.theme.bentoTokens

@Composable
fun PracticeScreen(
    onStartFlashcards: () -> Unit,
    onStartQuizMode: (QuizMode) -> Unit,
    onReviewWeakWords: () -> Unit,
    onOpenDeck: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: PracticeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = state.uiLanguage.toUiStrings()
    val tokens = bentoTokens()
    val goalProgress = (state.streak.todayXp.toFloat() / state.dailyGoalXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with Streak Capsule + Settings button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.navPractice,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (strings.isUzbek) "FSRS algoritmi bilan mustahkam yodlash" else "Smart spaced repetition & active recall",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.streak.currentStreakDays}d",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, tokens.border),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenSettings)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Review Card with subtle ambient circles + crisp white CTA
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF2563EB),
                                Color(0xFF1D4ED8),
                                Color(0xFF3730A3)
                            )
                        )
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = size.height * 0.65f,
                        center = Offset(size.width * 0.92f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = size.height * 0.42f,
                        center = Offset(size.width * 0.72f, size.height * 0.95f)
                    )
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = strings.todayGoal.uppercase(),
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = Color.Black.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${state.streak.todayXp} / ${state.dailyGoalXp} XP",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = if (state.dueCount > 0) {
                            "${state.dueCount} ${strings.dueNow}"
                        } else {
                            strings.allCaughtUp
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    LinearProgressIndicator(
                        progress = { goalProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFFFBBF24),
                        trackColor = Color.White.copy(alpha = 0.22f)
                    )

                    Button(
                        onClick = onStartFlashcards,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF1D4ED8)
                        ),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.dueCount > 0) {
                                "${strings.reviewDueCards} (${state.dueCount})"
                            } else {
                                strings.learnNewWords
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Mistakes Notebook: Review Weak Words (auto-populated from missed quizzes & "Again" reviews)
        if (state.weakWordsCount > 0) {
            item {
                val weakBg = if (tokens.isDark) Color(0xFF3F1D2B) else Color(0xFFFFF1F2)
                val weakBorder = if (tokens.isDark) Color(0xFF881337) else Color(0xFFFECDD3)
                val weakAccent = if (tokens.isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onReviewWeakWords),
                    shape = RoundedCornerShape(16.dp),
                    color = weakBg,
                    border = BorderStroke(1.dp, weakBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (strings.isUzbek) "Xato qilingan so'zlar" else "Needs Review · Weak Words",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (strings.isUzbek) {
                                    "${state.weakWordsCount} ta so'zni qayta mustahkamlang"
                                } else {
                                    "${state.weakWordsCount} words missed in quizzes or flashcards"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = weakAccent,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (strings.isUzbek) "Mashq →" else "Drill →",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: Interactive Quiz Modes (color-coded mode cards)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.quickQuiz,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                val blueTint = if (tokens.isDark) Color(0xFF1E3A8A) else Color(0xFFDBEAFE)
                val blueInk = if (tokens.isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
                val violetTint = if (tokens.isDark) Color(0xFF3B1D6E) else Color(0xFFEDE9FE)
                val violetInk = if (tokens.isDark) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
                val emeraldTint = if (tokens.isDark) Color(0xFF064E3B) else Color(0xFFD1FAE5)
                val emeraldInk = if (tokens.isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                val amberTint = if (tokens.isDark) Color(0xFF451A03) else Color(0xFFFEF3C7)
                val amberInk = if (tokens.isDark) Color(0xFFFCD34D) else Color(0xFFB45309)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuizModeCard(
                        title = if (strings.isUzbek) "Ko'p tanlov" else "Multiple Choice",
                        subtitle = if (strings.isUzbek) "4 variantdan toping" else "4-option recall",
                        badgeText = "EN ↔ UZ",
                        icon = Icons.Rounded.Checklist,
                        iconBg = blueTint,
                        iconTint = blueInk,
                        borderColor = tokens.border,
                        onClick = { onStartQuizMode(QuizMode.MULTIPLE_CHOICE) },
                        modifier = Modifier.weight(1f)
                    )
                    QuizModeCard(
                        title = if (strings.isUzbek) "Yozma mashq" else "Typing",
                        subtitle = if (strings.isUzbek) "Imlo va tarjima" else "Active spelling",
                        badgeText = if (strings.isUzbek) "Imlo" else "Write",
                        icon = Icons.Rounded.EditNote,
                        iconBg = violetTint,
                        iconTint = violetInk,
                        borderColor = tokens.border,
                        onClick = { onStartQuizMode(QuizMode.TYPING) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuizModeCard(
                        title = if (strings.isUzbek) "Juftlash" else "Matching",
                        subtitle = if (strings.isUzbek) "Tezkor juftliklar" else "Speed pairs",
                        badgeText = if (strings.isUzbek) "Tezkor" else "Pairs",
                        icon = Icons.Rounded.Extension,
                        iconBg = emeraldTint,
                        iconTint = emeraldInk,
                        borderColor = tokens.border,
                        onClick = { onStartQuizMode(QuizMode.MATCHING) },
                        modifier = Modifier.weight(1f)
                    )
                    QuizModeCard(
                        title = if (strings.isUzbek) "Tinglash" else "Listening",
                        subtitle = if (strings.isUzbek) "Ovozli tanish" else "Audio recall",
                        badgeText = "TTS",
                        icon = Icons.Rounded.Headphones,
                        iconBg = amberTint,
                        iconTint = amberInk,
                        borderColor = tokens.border,
                        onClick = { onStartQuizMode(QuizMode.LISTENING) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Featured Context Cloze Mode (Fill in the blank from real sentences)
                QuizModeCard(
                    title = if (strings.isUzbek) "Gapni to'ldirish" else "Context Cloze",
                    subtitle = if (strings.isUzbek) "Real inglizcha gap ichidan so'zni toping" else "Pick the missing word in a real example sentence",
                    badgeText = if (strings.isUzbek) "Kontekst" else "Sentence Blank",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconBg = blueTint,
                    iconTint = blueInk,
                    borderColor = tokens.border,
                    onClick = { onStartQuizMode(QuizMode.CONTEXT_CLOZE) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Section: Recommended Study Packs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.recommendedDecks,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
}

@Composable
private fun QuizModeCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = iconBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                color = iconBg.copy(alpha = 0.55f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = iconTint,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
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
    val tokens = bentoTokens()
    Surface(
        modifier = Modifier
            .width(204.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.border)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                deck.cefrLevel?.let { CefrBadge(it) } ?: Icon(
                    Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${deck.wordCount} $wordsLabel",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = if (isUzbek) deck.titleUz else deck.titleEn,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val progress = if (deck.wordCount > 0) deck.masteredCount.toFloat() / deck.wordCount else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = tokens.surfaceAlt
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${deck.masteredCount}/${deck.wordCount}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (isUzbek) "Boshlash →" else "Practice →",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
