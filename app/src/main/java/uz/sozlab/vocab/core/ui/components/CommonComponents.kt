package uz.sozlab.vocab.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.Word
import uz.sozlab.vocab.core.ui.theme.bentoTokens

/**
 * Clean bordered container with crisp uniform edges across all four sides.
 */
@Composable
fun BentoBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    lipColor: Color = bentoTokens().borderLip,
    borderWidth: Dp = 1.5.dp,
    lipHeight: Dp = 0.dp,
    fillHeight: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val surfaceMod = Modifier
        .fillMaxWidth()
        .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)

    val boxMod = if (lipHeight > 0.dp) {
        modifier
            .clip(shape)
            .background(lipColor)
            .padding(bottom = lipHeight)
    } else {
        modifier.clip(shape)
    }

    val clickableMod = if (onClick != null) boxMod.clickable(onClick = onClick) else boxMod

    Box(modifier = clickableMod) {
        Surface(
            modifier = surfaceMod,
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Box(content = content)
        }
    }
}

@Composable
fun CefrBadge(level: CefrLevel, modifier: Modifier = Modifier) {
    val tokens = bentoTokens()
    val (bg, fg) = if (tokens.isDark) {
        when (level) {
            CefrLevel.A1, CefrLevel.A2 -> Color(0xFF0D3326) to Color(0xFF6EE7B7)
            CefrLevel.B1, CefrLevel.B2 -> Color(0xFF1E3A8A) to Color(0xFF93C5FD)
            CefrLevel.C1 -> Color(0xFF33260C) to Color(0xFFFCD34D)
        }
    } else {
        when (level) {
            CefrLevel.A1, CefrLevel.A2 -> Color(0xFFD1FAE5) to Color(0xFF065F46)
            CefrLevel.B1, CefrLevel.B2 -> Color(0xFFDCE8FF) to Color(0xFF1E40AF)
            CefrLevel.C1 -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        }
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Text(
            text = level.label,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun WordListItem(
    word: Word,
    isUzbekUi: Boolean,
    onWordClick: (Long) -> Unit,
    onSpeakText: (String) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBookmarked = word.progress?.isBookmarked == true
    val tokens = bentoTokens()

    BentoBox(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.border,
        borderWidth = 1.5.dp,
        lipHeight = 0.dp,
        onClick = { onWordClick(word.id) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact 2-line layout: English word + Uzbek translation only
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = word.english,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = word.uzbekLatin,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Listen pronunciation mini button
            BentoBox(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(10.dp),
                containerColor = tokens.surfaceAlt,
                borderColor = tokens.border,
                borderWidth = 1.dp,
                lipHeight = 0.dp,
                fillHeight = true,
                onClick = { onSpeakText(word.english) }
            ) {
                Box(
                    modifier = Modifier.fillMaxHeight().fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${word.english}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Save bookmark mini button
            BentoBox(
                modifier = Modifier.size(34.dp),
                shape = RoundedCornerShape(10.dp),
                containerColor = if (isBookmarked) MaterialTheme.colorScheme.secondaryContainer else tokens.surfaceAlt,
                borderColor = if (isBookmarked) MaterialTheme.colorScheme.secondary else tokens.border,
                borderWidth = 1.dp,
                lipHeight = 0.dp,
                fillHeight = true,
                onClick = { onBookmarkClick(word.id) }
            ) {
                Box(
                    modifier = Modifier.fillMaxHeight().fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark ${word.english}",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordDetailBottomSheet(
    word: Word,
    strings: UiStrings,
    customDecks: List<Deck>,
    wordDeckIds: Set<Long>,
    onDismiss: () -> Unit,
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleDeckMembership: (Long, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isBookmarked = word.progress?.isBookmarked == true
    val tokens = bentoTokens()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Word Headword, Level, Part of Speech, IPA & Audio Controls
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, tokens.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CefrBadge(word.cefrLevel)
                            Surface(
                                color = tokens.surfaceAlt,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, tokens.border)
                            ) {
                                Text(
                                    text = (if (strings.isUzbek) word.partOfSpeech.labelUz else word.partOfSpeech.labelEn).uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(11.dp),
                            color = if (isBookmarked) MaterialTheme.colorScheme.secondaryContainer else tokens.surfaceAlt,
                            border = BorderStroke(
                                1.dp,
                                if (isBookmarked) MaterialTheme.colorScheme.secondary else tokens.border
                            ),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable(onClick = onToggleBookmark)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = word.english,
                            fontSize = 26.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = word.uzbekLatin,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    val ipaText = buildList {
                        if (word.ipaUs.isNotBlank()) add("US ${word.ipaUs}")
                        if (word.ipaUk.isNotBlank()) add("UK ${word.ipaUk}")
                    }.joinToString("  ·  ")

                    if (ipaText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = tokens.surfaceAlt.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = ipaText,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onSpeakNormal,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                            modifier = Modifier
                                .weight(1.25f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.listenNormal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onSpeakSlow,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.surfaceAlt,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            border = BorderStroke(1.dp, tokens.border),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.Rounded.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.slowAudio, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Card 2: Definition Section
            if (word.definitionEn.isNotBlank() || word.definitionUz.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.definitionLabel.uppercase(),
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (word.definitionEn.isNotBlank()) {
                            Text(
                                text = word.definitionEn,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (word.definitionUz.isNotBlank() && word.definitionUz != word.uzbekLatin) {
                            HorizontalDivider(color = tokens.border.copy(alpha = 0.6f))
                            Text(
                                text = word.definitionUz,
                                fontSize = 14.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Card 3: Example in Context
            if (word.exampleEn.isNotBlank() || word.exampleUz.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = tokens.emerald,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = strings.exampleLabel.uppercase(),
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = tokens.emerald
                            )
                        }

                        Surface(
                            color = tokens.surfaceAlt.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(if (word.exampleUz.isNotBlank()) 64.dp else 40.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (word.exampleEn.isNotBlank()) {
                                        Text(
                                            text = word.exampleEn,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (word.exampleUz.isNotBlank()) {
                                        Text(
                                            text = word.exampleUz,
                                            fontSize = 13.5.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 4: Add to Custom Lists
            if (customDecks.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, tokens.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.PlaylistAdd,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.addToList.uppercase(),
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            customDecks.forEach { deck ->
                                val selected = wordDeckIds.contains(deck.id)
                                FilterChip(
                                    selected = selected,
                                    onClick = { onToggleDeckMembership(deck.id, selected) },
                                    label = { Text(deck.titleEn) },
                                    leadingIcon = if (selected) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
