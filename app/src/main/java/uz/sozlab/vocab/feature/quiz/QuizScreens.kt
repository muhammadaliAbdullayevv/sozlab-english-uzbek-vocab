package uz.sozlab.vocab.feature.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.usecase.QuizMode
import uz.sozlab.vocab.core.domain.usecase.QuizQuestion
import uz.sozlab.vocab.core.ui.theme.AgainRed
import uz.sozlab.vocab.core.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSetupScreen(
    isUzbek: Boolean,
    onBack: () -> Unit,
    onSelectMode: (QuizMode) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isUzbek) "Test turini tanlang" else "Choose Quiz Mode") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuizModeCard(
                title = if (isUzbek) "Ko'p tanlovli test" else "Multiple Choice",
                subtitle = if (isUzbek) "EN ↔ UZ to'g'ri tarjimani toping" else "Pick the right EN ↔ UZ translation",
                icon = Icons.Rounded.Quiz,
                onClick = { onSelectMode(QuizMode.MULTIPLE_CHOICE) }
            )
            QuizModeCard(
                title = if (isUzbek) "Yozma mashq" else "Typing & Spelling",
                subtitle = if (isUzbek) "Tarjimani klaviaturada yozing" else "Type translations with typo tolerance",
                icon = Icons.Rounded.Keyboard,
                onClick = { onSelectMode(QuizMode.TYPING) }
            )
            QuizModeCard(
                title = if (isUzbek) "Juftliklarni moslash" else "Matching Pairs",
                subtitle = if (isUzbek) "Inglizcha va o'zbekcha so'zlarni ulang" else "Tap and pair English & Uzbek words",
                icon = Icons.Rounded.GridView,
                onClick = { onSelectMode(QuizMode.MATCHING) }
            )
            QuizModeCard(
                title = if (isUzbek) "Eshitib tushunish" else "Listening Quiz",
                subtitle = if (isUzbek) "Talaffuzni tinglab ma'nosini toping" else "Hear English audio and select meaning",
                icon = Icons.Rounded.Headphones,
                onClick = { onSelectMode(QuizMode.LISTENING) }
            )
            QuizModeCard(
                title = if (isUzbek) "Gapni to'ldirish" else "Context Cloze",
                subtitle = if (isUzbek) "Real gapdagi bo'sh joyni to'ldiring" else "Fill the blank inside a real sentence",
                icon = Icons.Rounded.MenuBook,
                onClick = { onSelectMode(QuizMode.CONTEXT_CLOZE) }
            )
        }
    }
}

@Composable
private fun QuizModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizSessionScreen(
    onBack: () -> Unit,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isUz = state.uiLanguage == uz.sozlab.vocab.core.domain.model.AppLanguage.UZBEK

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (!state.isFinished && state.questions.isNotEmpty()) {
                        Text("${state.currentIndex + 1} / ${state.questions.size}")
                    } else {
                        Text(if (isUz) "Test" else "Quiz")
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when {
                state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.isFinished -> QuizSummaryView(
                    state = state,
                    isUzbek = isUz,
                    onRetry = viewModel::startQuiz,
                    onDone = onBack
                )
                else -> {
                    val question = state.currentQuestion ?: return@Box
                    val progress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        when (question) {
                            is QuizQuestion.MultipleChoice -> {
                                MultipleChoiceView(
                                    question = question,
                                    selectedIndex = state.selectedOptionIndex,
                                    submitted = state.answerSubmitted,
                                    onSelect = viewModel::selectOption,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is QuizQuestion.Listening -> {
                                ListeningQuestionView(
                                    question = question,
                                    selectedIndex = state.selectedOptionIndex,
                                    submitted = state.answerSubmitted,
                                    isUzbek = isUz,
                                    onPlayNormal = { viewModel.playCurrentListeningWord(slow = false) },
                                    onPlaySlow = { viewModel.playCurrentListeningWord(slow = true) },
                                    onSelect = viewModel::selectOption,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is QuizQuestion.Typing -> {
                                TypingQuestionView(
                                    question = question,
                                    input = state.typingInput,
                                    submitted = state.answerSubmitted,
                                    isCorrect = state.lastAnswerCorrect,
                                    isUzbek = isUz,
                                    onInputChange = viewModel::updateTypingInput,
                                    onHint = viewModel::revealHint,
                                    onSubmit = viewModel::submitTypingAnswer,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is QuizQuestion.MatchingRound -> {
                                MatchingRoundView(
                                    matchingState = state.matchingState,
                                    isUzbek = isUz,
                                    onSelectLeft = viewModel::selectMatchingLeft,
                                    onSelectRight = viewModel::selectMatchingRight,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            is QuizQuestion.ContextCloze -> {
                                ContextClozeView(
                                    question = question,
                                    selectedIndex = state.selectedOptionIndex,
                                    submitted = state.answerSubmitted,
                                    isUzbek = isUz,
                                    onSelect = viewModel::selectOption,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (state.answerSubmitted) {
                            Button(
                                onClick = viewModel::nextQuestion,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                val isLast = state.currentIndex + 1 >= state.questions.size
                                Text(
                                    text = if (isLast) {
                                        if (isUz) "Natijani ko'rish" else "Finish Quiz"
                                    } else {
                                        if (isUz) "Keyingi savol" else "Continue"
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultipleChoiceView(
    question: QuizQuestion.MultipleChoice,
    selectedIndex: Int?,
    submitted: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (question.subtitle.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = question.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        question.options.forEachIndexed { idx, option ->
            OptionCard(
                text = option,
                isSelected = selectedIndex == idx,
                isCorrectOption = idx == question.correctIndex,
                submitted = submitted,
                onClick = { onSelect(idx) }
            )
        }
    }
}

@Composable
private fun ListeningQuestionView(
    question: QuizQuestion.Listening,
    selectedIndex: Int?,
    submitted: Boolean,
    isUzbek: Boolean,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .size(72.dp)
                        .clickable(onClick = onPlayNormal)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Play audio",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                Text(
                    text = if (isUzbek) "So'zni tinglang va to'g'ri variantni tanlang" else "Listen and choose the matching word",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(onClick = onPlaySlow) {
                    Text(if (isUzbek) "Sekinroq tinglash (0.75x)" else "Play Slowly (0.75x)")
                }
            }
        }

        question.options.forEachIndexed { idx, option ->
            OptionCard(
                text = option,
                isSelected = selectedIndex == idx,
                isCorrectOption = idx == question.correctIndex,
                submitted = submitted,
                onClick = { onSelect(idx) }
            )
        }
    }
}

@Composable
private fun ContextClozeView(
    question: QuizQuestion.ContextCloze,
    selectedIndex: Int?,
    submitted: Boolean,
    isUzbek: Boolean,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUzbek) "GAPNI TO'LDIRING" else "COMPLETE THE SENTENCE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = question.blankedSentence,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (submitted) {
                    Text(
                        text = "${question.targetWord.english} — ${question.targetWord.uzbekLatin}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (question.sentenceUz.isNotBlank()) {
                        Text(
                            text = question.sentenceUz,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        question.options.forEachIndexed { idx, option ->
            OptionCard(
                text = option,
                isSelected = selectedIndex == idx,
                isCorrectOption = idx == question.correctIndex,
                submitted = submitted,
                onClick = { onSelect(idx) }
            )
        }
    }
}

@Composable
private fun OptionCard(
    text: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    submitted: Boolean,
    onClick: () -> Unit
) {
    val containerColor = when {
        !submitted -> MaterialTheme.colorScheme.surface
        isCorrectOption -> SuccessGreen.copy(alpha = 0.14f)
        isSelected && !isCorrectOption -> AgainRed.copy(alpha = 0.14f)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        !submitted -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
        isCorrectOption -> SuccessGreen
        isSelected && !isCorrectOption -> AgainRed
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !submitted, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
        )
    }
}

@Composable
private fun TypingQuestionView(
    question: QuizQuestion.Typing,
    input: String,
    submitted: Boolean,
    isCorrect: Boolean?,
    isUzbek: Boolean,
    onInputChange: (String) -> Unit,
    onHint: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (question.subtitle.isNotBlank()) {
                    Text(
                        text = question.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = input,
            onValueChange = onInputChange,
            enabled = !submitted,
            label = { Text(if (isUzbek) "Tarjimasini yozing" else "Type translation") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (!submitted) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onHint, modifier = Modifier.weight(1f)) {
                    Text(if (isUzbek) "Yordam (harf)" else "Hint")
                }
                Button(
                    onClick = onSubmit,
                    enabled = input.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isUzbek) "Tekshirish" else "Check")
                }
            }
        } else {
            Surface(
                color = if (isCorrect == true) SuccessGreen.copy(alpha = 0.14f) else AgainRed.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isCorrect == true) {
                        if (isUzbek) "To'g'ri! (${question.expectedAnswer})" else "Correct! (${question.expectedAnswer})"
                    } else {
                        if (isUzbek) "To'g'ri javob: ${question.expectedAnswer}" else "Correct answer: ${question.expectedAnswer}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCorrect == true) SuccessGreen else AgainRed,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun MatchingRoundView(
    matchingState: MatchingState,
    isUzbek: Boolean,
    onSelectLeft: (Long) -> Unit,
    onSelectRight: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = if (isUzbek) "Inglizcha va o'zbekcha juftliklarni tanlang" else "Tap matching English and Uzbek pairs",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchingState.leftWords.forEach { word ->
                    val matched = matchingState.matchedIds.contains(word.id)
                    val selected = matchingState.selectedLeftId == word.id
                    MatchTile(
                        text = word.english,
                        matched = matched,
                        selected = selected,
                        onClick = { onSelectLeft(word.id) }
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                matchingState.rightWords.forEach { word ->
                    val matched = matchingState.matchedIds.contains(word.id)
                    val selected = matchingState.selectedRightId == word.id
                    MatchTile(
                        text = word.uzbekLatin,
                        matched = matched,
                        selected = selected,
                        onClick = { onSelectRight(word.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchTile(
    text: String,
    matched: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        matched -> SuccessGreen.copy(alpha = 0.14f)
        selected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        matched -> SuccessGreen
        selected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !matched, onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.5.dp, border)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
        )
    }
}

@Composable
private fun QuizSummaryView(
    state: QuizUiState,
    isUzbek: Boolean,
    onRetry: () -> Unit,
    onDone: () -> Unit
) {
    val total = state.results.size
    val correct = state.results.count { it.second }
    val missed = state.results.filter { !it.second }.map { it.first }.distinctBy { it.id }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isUzbek) "Test yakunlandi!" else "Quiz Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$correct / $total · +${state.xpEarned} XP",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (missed.isNotEmpty()) {
            item {
                Text(
                    text = if (isUzbek) "Takrorlash kerak bo'lgan so'zlar" else "Words to Review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(missed, key = { it.id }) { word ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(word.english, fontWeight = FontWeight.Bold)
                        Text(word.uzbekLatin, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isUzbek) "Tayyor" else "Done")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isUzbek) "Qayta urinish" else "Try Again")
            }
        }
    }
}
