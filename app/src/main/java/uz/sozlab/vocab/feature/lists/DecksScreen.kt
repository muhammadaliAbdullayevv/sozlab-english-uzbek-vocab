package uz.sozlab.vocab.feature.lists

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.Deck
import uz.sozlab.vocab.core.domain.model.PartOfSpeech
import uz.sozlab.vocab.core.ui.components.CefrBadge
import uz.sozlab.vocab.core.ui.components.toUiStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecksScreen(
    onOpenDeck: (Long) -> Unit,
    onOpenBookmarksInDictionary: () -> Unit,
    viewModel: DecksViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = state.uiLanguage.toUiStrings()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var showAddWordDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.navDecks,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { showAddWordDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(strings.addCustomWord)
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.curatedDecksTab) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.myListsTab) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.curatedDecks, key = { it.id }) { deck ->
                    DeckCard(
                        deck = deck,
                        isUzbek = strings.isUzbek,
                        wordsLabel = strings.wordsCount,
                        masteredLabel = strings.masteredLabel,
                        onClick = { onOpenDeck(deck.id) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenBookmarksInDictionary),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.bookmarkedFilter,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${state.bookmarkedCount} ${strings.wordsCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = { showCreateListDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.newList)
                    }
                }

                items(state.customDecks, key = { it.id }) { deck ->
                    DeckCard(
                        deck = deck,
                        isUzbek = strings.isUzbek,
                        wordsLabel = strings.wordsCount,
                        masteredLabel = strings.masteredLabel,
                        onClick = { onOpenDeck(deck.id) },
                        onDelete = { viewModel.deleteCustomDeck(deck.id) }
                    )
                }
            }
        }
    }

    if (showCreateListDialog) {
        CreateListDialog(
            isUzbek = strings.isUzbek,
            onDismiss = { showCreateListDialog = false },
            onCreate = { title, desc ->
                viewModel.createCustomDeck(title, desc)
                showCreateListDialog = false
            }
        )
    }

    if (showAddWordDialog) {
        AddCustomWordDialog(
            isUzbek = strings.isUzbek,
            customDecks = state.customDecks,
            onDismiss = { showAddWordDialog = false },
            onSave = { en, uz, pos, cefr, def, exEn, exUz, deckId ->
                viewModel.createCustomWord(en, uz, pos, cefr, def, exEn, exUz, deckId)
                showAddWordDialog = false
            }
        )
    }
}

@Composable
private fun DeckCard(
    deck: Deck,
    isUzbek: Boolean,
    wordsLabel: String,
    masteredLabel: String,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()
    uz.sozlab.vocab.core.ui.components.BentoBox(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.border,
        lipColor = tokens.borderLip,
        borderWidth = 1.5.dp,
        lipHeight = 3.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    deck.cefrLevel?.let { CefrBadge(it) } ?: Icon(
                        Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isUzbek) deck.titleUz else deck.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete list")
                    }
                }
            }

            val desc = if (isUzbek) deck.descriptionUz else deck.descriptionEn
            if (desc.isNotBlank()) {
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val progress = if (deck.wordCount > 0) deck.masteredCount.toFloat() / deck.wordCount else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${deck.wordCount} $wordsLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${deck.masteredCount} $masteredLabel",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CreateListDialog(
    isUzbek: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isUzbek) "Yangi ro'yxat yaratish" else "Create Custom List") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isUzbek) "Ro'yxat nomi" else "List name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isUzbek) "Izoh (ixtiyoriy)" else "Description (optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(title, description) },
                enabled = title.isNotBlank()
            ) {
                Text(if (isUzbek) "Yaratish" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUzbek) "Bekor qilish" else "Cancel")
            }
        }
    )
}

@Composable
private fun AddCustomWordDialog(
    isUzbek: Boolean,
    customDecks: List<Deck>,
    onDismiss: () -> Unit,
    onSave: (
        english: String,
        uzbekLatin: String,
        pos: PartOfSpeech,
        cefr: CefrLevel,
        definitionEn: String,
        exampleEn: String,
        exampleUz: String,
        targetDeckId: Long?
    ) -> Unit
) {
    var english by remember { mutableStateOf("") }
    var uzbek by remember { mutableStateOf("") }
    var exampleEn by remember { mutableStateOf("") }
    var selectedDeckId by remember { mutableStateOf(customDecks.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isUzbek) "Yangi so'z qo'shish" else "Add Custom Word") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text(if (isUzbek) "Inglizcha so'z" else "English word") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = uzbek,
                    onValueChange = { uzbek = it },
                    label = { Text(if (isUzbek) "O'zbekcha tarjima" else "Uzbek translation") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = exampleEn,
                    onValueChange = { exampleEn = it },
                    label = { Text(if (isUzbek) "Misol gap (ixtiyoriy)" else "Example sentence (optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        english,
                        uzbek,
                        PartOfSpeech.NOUN,
                        CefrLevel.B1,
                        "",
                        exampleEn,
                        "",
                        selectedDeckId
                    )
                },
                enabled = english.isNotBlank() && uzbek.isNotBlank()
            ) {
                Text(if (isUzbek) "Saqlash" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isUzbek) "Bekor qilish" else "Cancel")
            }
        }
    )
}
