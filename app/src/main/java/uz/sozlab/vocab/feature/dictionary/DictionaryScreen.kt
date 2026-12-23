package uz.sozlab.vocab.feature.dictionary

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.ui.components.BentoBox
import uz.sozlab.vocab.core.ui.components.WordDetailBottomSheet
import uz.sozlab.vocab.core.ui.components.WordListItem
import uz.sozlab.vocab.core.ui.components.toUiStrings
import uz.sozlab.vocab.core.ui.theme.bentoTokens

@Composable
fun DictionaryScreen(
    onOpenSettings: () -> Unit,
    viewModel: DictionaryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = state.uiLanguage.toUiStrings()
    val listState = rememberLazyListState()
    val tokens = bentoTokens()

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                viewModel.onQueryChange(spoken)
            }
        }
    }

    val launchVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (strings.isUzbek) "Inglizcha so'z ayting..." else "Speak an English word..."
            )
        }
        runCatching { voiceSearchLauncher.launch(intent) }
        Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Neo-Bento Bold Header: 3D Search Box + 6 3D CEFR Filter Pills
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BentoBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = tokens.border,
                lipColor = tokens.borderLip,
                borderWidth = 2.dp,
                lipHeight = 3.dp,
                fillHeight = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 14.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.query.isEmpty()) {
                            Text(
                                text = if (strings.isUzbek) "Inglizcha yoki o'zbekcha qidiring..." else "Search 12,581 English words...",
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = viewModel::onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (state.query.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onQueryChange("") },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Gold 3D Voice Search Button
                    BentoBox(
                        modifier = Modifier.size(width = 38.dp, height = 39.dp),
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        borderColor = tokens.accentDark,
                        lipColor = tokens.accentDark,
                        borderWidth = 1.dp,
                        lipHeight = 2.dp,
                        fillHeight = true,
                        onClick = launchVoiceSearch
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = if (strings.isUzbek) "Ovozli qidiruv" else "Voice search",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 6 Tactile 3D CEFR Pills: All | A1 | A2 | B1 | B2 | C1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CefrFilterPill(
                    label = if (strings.isUzbek) "Barcha" else "All",
                    selected = state.selectedCefr == null,
                    onClick = { viewModel.toggleCefrFilter(null) },
                    modifier = Modifier.weight(1f)
                )
                CefrLevel.entries.forEach { level ->
                    CefrFilterPill(
                        label = level.label,
                        selected = state.selectedCefr == level,
                        onClick = { viewModel.toggleCefrFilter(level) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (state.syncStatus.isSyncing) {
                val target = state.syncStatus.totalTarget.coerceAtLeast(1)
                val progress = (state.syncStatus.syncedSoFar.toFloat() / target).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (strings.isUzbek) {
                            "Yuklanmoqda: ${state.syncStatus.syncedSoFar} / ${state.syncStatus.totalTarget}"
                        } else {
                            "Syncing: ${state.syncStatus.syncedSoFar} / ${state.syncStatus.totalTarget}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (state.syncStatus.lastError != null && state.totalWordCount < 1000) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (strings.isUzbek) "Serverdan yuklashda xato" else "Sync failed: ${state.syncStatus.lastError}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::retrySync) {
                        Text(if (strings.isUzbek) "Qayta urinish" else "Retry")
                    }
                }
            }
        }

        if (state.words.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (strings.isUzbek) "So'z topilmadi" else "No matching words found",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (strings.isUzbek) "Boshqa so'z yoki filtrni sinab ko'ring." else "Try a different keyword or clear filters.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = state.words,
                    key = { it.id },
                    contentType = { "word_item" }
                ) { word ->
                    WordListItem(
                        word = word,
                        isUzbekUi = strings.isUzbek,
                        onWordClick = viewModel::selectWord,
                        onSpeakText = viewModel::speak,
                        onBookmarkClick = viewModel::toggleBookmark
                    )
                }
            }
        }
    }

    state.selectedWord?.let { selected ->
        WordDetailBottomSheet(
            word = selected,
            strings = strings,
            customDecks = state.customDecks,
            wordDeckIds = state.selectedWordDeckIds,
            onDismiss = { viewModel.selectWord(null) },
            onSpeakNormal = { viewModel.speak(selected.english, slow = false) },
            onSpeakSlow = { viewModel.speak(selected.english, slow = true) },
            onToggleBookmark = { viewModel.toggleBookmark(selected.id) },
            onToggleDeckMembership = { deckId, inDeck ->
                viewModel.toggleDeckMembership(deckId, selected.id, inDeck)
            }
        )
    }
}

@Composable
private fun CefrFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = bentoTokens()
    BentoBox(
        modifier = modifier.height(34.dp),
        shape = RoundedCornerShape(11.dp),
        containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        borderColor = if (selected) tokens.primaryDark else tokens.border,
        lipColor = if (selected) tokens.primaryDark else tokens.borderLip,
        borderWidth = 1.5.dp,
        lipHeight = 2.dp,
        fillHeight = true,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.fillMaxHeight().fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
