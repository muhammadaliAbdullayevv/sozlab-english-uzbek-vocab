package uz.sozlab.vocab.feature.dictionary

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Matrix
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
    val context = LocalContext.current

    BackHandler(
        enabled = state.query.isNotEmpty() || state.selectedCefr != null || state.bookmarkedOnly
    ) {
        viewModel.clearAllFilters()
    }

    LaunchedEffect(listState, state.words.size) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to info.totalItemsCount
        }
            .distinctUntilChanged()
            .filter { (lastVisible, total) -> total > 0 && lastVisible >= total - 80 }
            .collect {
                viewModel.loadMoreIfNeeded()
            }
    }

    var isListening by remember { mutableStateOf(false) }
    var voiceStatusHint by remember { mutableStateOf<String?>(null) }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        if (speechRecognizer != null) {
            speechRecognizer.setRecognitionListener(
                object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isListening = true
                        voiceStatusHint = null
                    }

                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        isListening = false
                    }

                    override fun onError(error: Int) {
                        isListening = false
                        if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                            voiceStatusHint = if (strings.isUzbek) "Ovoz eshitilmadi, qayta bosing" else "Didn't catch that, tap mic again"
                        } else if (error != SpeechRecognizer.ERROR_CLIENT) {
                            voiceStatusHint = if (strings.isUzbek) "Ovozli qidiruv mavjud emas" else "Voice recognition unavailable"
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isListening = false
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                        if (!spoken.isNullOrBlank()) {
                            voiceStatusHint = null
                            viewModel.onQueryChange(spoken)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                        if (!partial.isNullOrBlank()) {
                            viewModel.onQueryChange(partial)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                }
            )
        }
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val startInlineListening: () -> Unit = {
        if (speechRecognizer == null) {
            voiceStatusHint = if (strings.isUzbek) "Qurilmada ovozli qidiruv yo'q" else "Speech service not available on device"
        } else if (isListening) {
            runCatching { speechRecognizer.stopListening() }
            isListening = false
        } else {
            voiceStatusHint = null
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            runCatching {
                isListening = true
                speechRecognizer.startListening(intent)
            }.onFailure {
                isListening = false
                voiceStatusHint = if (strings.isUzbek) "Mikrofonni ishga tushirib bo'lmadi" else "Could not start microphone"
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startInlineListening()
        } else {
            voiceStatusHint = if (strings.isUzbek) "Mikrofon ruxsati kerak" else "Microphone permission required"
        }
    }

    val onMicClick: () -> Unit = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startInlineListening()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Clean Uniform-Border Search Box + Live Rotating Border Animation + Inline Voice Search
        val borderTransition = rememberInfiniteTransition(label = "search_border_loop")
        val sweepAngle by borderTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (isListening) 1600 else 3200,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "search_border_angle"
        )

        val sweepColors = remember(isListening, tokens.isDark) {
            if (isListening) {
                intArrayOf(
                    Color(0xFFF59E0B).toArgb(),
                    Color(0xFFEF4444).toArgb(),
                    Color(0xFFEC4899).toArgb(),
                    Color(0xFF3B82F6).toArgb(),
                    Color(0xFFFBBF24).toArgb(),
                    Color(0xFFF59E0B).toArgb()
                )
            } else {
                intArrayOf(
                    Color(0xFF2563EB).toArgb(),
                    Color(0xFF06B6D4).toArgb(),
                    Color(0xFF10B981).toArgb(),
                    Color(0xFFF59E0B).toArgb(),
                    Color(0xFF6366F1).toArgb(),
                    Color(0xFF2563EB).toArgb()
                )
            }
        }
        val sweepPositions = remember { floatArrayOf(0f, 0.20f, 0.40f, 0.60f, 0.80f, 1f) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .drawWithContent {
                        drawContent()
                        val strokePx = (if (isListening) 2.5.dp else 2.dp).toPx()
                        val halfStroke = strokePx / 2f
                        val radiusPx = 16.dp.toPx()
                        val angle = sweepAngle
                        val brush = object : ShaderBrush() {
                            override fun createShader(size: Size): Shader {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                return SweepGradient(cx, cy, sweepColors, sweepPositions).apply {
                                    val matrix = Matrix()
                                    matrix.setRotate(angle, cx, cy)
                                    setLocalMatrix(matrix)
                                }
                            }
                        }
                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(halfStroke, halfStroke),
                            size = Size(size.width - strokePx, size.height - strokePx),
                            cornerRadius = CornerRadius(
                                (radiusPx - halfStroke).coerceAtLeast(0f),
                                (radiusPx - halfStroke).coerceAtLeast(0f)
                            ),
                            style = Stroke(width = strokePx)
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface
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
                        tint = if (isListening) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.query.isEmpty()) {
                            Text(
                                text = when {
                                    isListening && strings.isUzbek -> "Eshitilmoqda... inglizcha so'z ayting"
                                    isListening -> "Listening... speak an English word"
                                    strings.isUzbek -> "Inglizcha yoki o'zbekcha qidiring..."
                                    else -> "Search 12,581 English words..."
                                },
                                fontSize = 15.sp,
                                color = if (isListening) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = state.query,
                            onValueChange = {
                                voiceStatusHint = null
                                viewModel.onQueryChange(it)
                            },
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

                    // Inline Voice Search Button (stays inside search bar, no popup page)
                    BentoBox(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        containerColor = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                        borderColor = if (isListening) MaterialTheme.colorScheme.error else tokens.accentDark,
                        borderWidth = 1.dp,
                        lipHeight = 0.dp,
                        fillHeight = true,
                        onClick = onMicClick
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                                contentDescription = if (strings.isUzbek) "Ovozli qidiruv" else "Voice search",
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            if (voiceStatusHint != null) {
                Text(
                    text = voiceStatusHint.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 6 Compact Uniform-Border CEFR Pills: All | A1 | A2 | B1 | B2 | C1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
            if (state.didYouMean.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (strings.isUzbek) "Balki shuni nazarda tutdingizmi?" else "Did you mean…?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            state.didYouMean.take(3).forEach { suggestion ->
                                Surface(
                                    modifier = Modifier.clickable { viewModel.onQueryChange(suggestion.english) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = tokens.surfaceAlt,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, tokens.border)
                                ) {
                                    Text(
                                        text = suggestion.english,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(
                            items = state.didYouMean,
                            key = { it.id },
                            contentType = { "word_suggestion" }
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
            } else {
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
        modifier = modifier.height(26.dp),
        shape = RoundedCornerShape(8.dp),
        containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        borderColor = if (selected) MaterialTheme.colorScheme.primary else tokens.border,
        borderWidth = 1.dp,
        lipHeight = 0.dp,
        fillHeight = true,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.fillMaxHeight().fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
