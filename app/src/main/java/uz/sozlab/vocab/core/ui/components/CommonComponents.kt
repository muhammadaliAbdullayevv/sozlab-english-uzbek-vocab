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
import uz.sozlab.vocab.core.domain.model.WordListEntry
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
    WordListItem(
        word = WordListEntry(
            id = word.id,
            english = word.english,
            uzbekLatin = word.uzbekLatin,
            isBookmarked = word.progress?.isBookmarked == true
        ),
        isUzbekUi = isUzbekUi,
        onWordClick = onWordClick,
        onSpeakText = onSpeakText,
        onBookmarkClick = onBookmarkClick,
        modifier = modifier
    )
}

@Composable
fun WordListItem(
    word: WordListEntry,
    isUzbekUi: Boolean,
    onWordClick: (Long) -> Unit,
    onSpeakText: (String) -> Unit,
    onBookmarkClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = bentoTokens()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onWordClick(word.id) },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tokens.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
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

            // Lightweight rounded Listen button
            Surface(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSpeakText(word.english) },
                shape = RoundedCornerShape(10.dp),
                color = tokens.surfaceAlt,
                border = BorderStroke(1.dp, tokens.border)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${word.english}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Lightweight rounded Bookmark button
            Surface(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onBookmarkClick(word.id) },
                shape = RoundedCornerShape(10.dp),
                color = if (word.isBookmarked) MaterialTheme.colorScheme.secondaryContainer else tokens.surfaceAlt,
                border = BorderStroke(
                    1.dp,
                    if (word.isBookmarked) MaterialTheme.colorScheme.secondary else tokens.border
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (word.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark ${word.english}",
                        tint = if (word.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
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
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp)
        ) {
            // 1. Clean Hero Typography Zone (no surrounding card box)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CefrBadge(word.cefrLevel)
                        Text(
                            text = (if (strings.isUzbek) word.partOfSpeech.labelUz else word.partOfSpeech.labelEn).uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = word.english,
                        fontSize = 30.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = word.uzbekLatin,
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val ipaText = buildList {
                        if (word.ipaUs.isNotBlank()) add("US ${word.ipaUs}")
                        if (word.ipaUk.isNotBlank()) add("UK ${word.ipaUk}")
                    }.joinToString("   ·   ")
                    if (ipaText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ipaText,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

            // 2. Soft Tonal Definition Band (subtle full-width background color, no card border)
            if (word.definitionEn.isNotBlank() || word.definitionUz.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tokens.surfaceAlt.copy(alpha = if (tokens.isDark) 0.55f else 0.45f))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.definitionLabel.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (word.definitionEn.isNotBlank()) {
                        Text(
                            text = word.definitionEn,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (word.definitionUz.isNotBlank() && word.definitionUz != word.uzbekLatin) {
                        Text(
                            text = word.definitionUz,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Editorial Example Section (clean surface + left accent line, no enclosing box)
            if (word.exampleEn.isNotBlank() || word.exampleUz.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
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
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.exampleLabel.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = tokens.emerald
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 3.dp)
                                .width(3.dp)
                                .height(if (word.exampleUz.isNotBlank()) 44.dp else 22.dp)
                                .background(tokens.emerald, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (word.exampleEn.isNotBlank()) {
                                Text(
                                    text = word.exampleEn,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (word.exampleUz.isNotBlank()) {
                                Text(
                                    text = word.exampleUz,
                                    fontSize = 14.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 4. Custom Lists Section
            if (customDecks.isNotEmpty()) {
                HorizontalDivider(
                    color = tokens.border.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = strings.addToList.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
