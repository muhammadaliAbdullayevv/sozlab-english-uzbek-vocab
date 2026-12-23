package uz.sozlab.vocab.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.sozlab.vocab.core.domain.model.AppLanguage
import uz.sozlab.vocab.core.domain.model.CefrLevel
import uz.sozlab.vocab.core.domain.model.ThemeMode
import uz.sozlab.vocab.core.domain.model.TtsAccent
import uz.sozlab.vocab.core.ui.components.toUiStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.preferences
    val strings = prefs.uiLanguage.toUiStrings()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setReminder(granted, prefs.reminderHour, prefs.reminderMinute)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(strings.settingsTitle) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingSectionCard(title = strings.interfaceLanguage) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.uiLanguage == AppLanguage.ENGLISH,
                            onClick = { viewModel.setUiLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = prefs.uiLanguage == AppLanguage.UZBEK,
                            onClick = { viewModel.setUiLanguage(AppLanguage.UZBEK) },
                            label = { Text("O'zbekcha") }
                        )
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.themeLabel) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.SYSTEM,
                            onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                            label = { Text(if (strings.isUzbek) "Tizim" else "System") }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.LIGHT,
                            onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                            label = { Text(if (strings.isUzbek) "Yorug'" else "Light") }
                        )
                        FilterChip(
                            selected = prefs.themeMode == ThemeMode.DARK,
                            onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                            label = { Text(if (strings.isUzbek) "Tungi" else "Dark") }
                        )
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.targetCefrLevel) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CefrLevel.entries.forEach { level ->
                            FilterChip(
                                selected = prefs.targetLevel == level,
                                onClick = { viewModel.setTargetLevel(level) },
                                label = { Text(level.label) }
                            )
                        }
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.dailyGoalLabel) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20, 50, 100).forEach { xp ->
                            FilterChip(
                                selected = prefs.dailyGoalXp == xp,
                                onClick = { viewModel.setDailyGoalXp(xp) },
                                label = { Text("$xp XP") }
                            )
                        }
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.ttsAccentLabel) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.ttsAccent == TtsAccent.US,
                            onClick = { viewModel.setTtsAccent(TtsAccent.US) },
                            label = { Text("US English") }
                        )
                        FilterChip(
                            selected = prefs.ttsAccent == TtsAccent.UK,
                            onClick = { viewModel.setTtsAccent(TtsAccent.UK) },
                            label = { Text("UK English") }
                        )
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.reminderLabel) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d:%02d".format(prefs.reminderHour, prefs.reminderMinute),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Switch(
                            checked = prefs.reminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    viewModel.setReminder(enabled, prefs.reminderHour, prefs.reminderMinute)
                                }
                            }
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(9 to 0, 13 to 0, 20 to 0, 21 to 30).forEach { (h, m) ->
                            FilterChip(
                                selected = prefs.reminderHour == h && prefs.reminderMinute == m,
                                onClick = { viewModel.setReminder(prefs.reminderEnabled, h, m) },
                                label = { Text("%02d:%02d".format(h, m)) }
                            )
                        }
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.serverSyncLabel) {
                    Text(
                        text = if (strings.isUzbek) {
                            "Mahalliy bazada: ${state.localWordCount} ta so'z"
                        } else {
                            "Local offline cache: ${state.localWordCount} words"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = viewModel::syncFromServer,
                        enabled = !state.isSyncing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isSyncing) strings.syncingNow else strings.syncNow)
                    }
                }
            }

            item {
                SettingSectionCard(
                    title = if (strings.isUzbek) "Ilova versiyasi va yangilanish" else "App Version & Updates"
                ) {
                    Text(
                        text = "v${uz.sozlab.vocab.BuildConfig.VERSION_NAME} (${uz.sozlab.vocab.BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = viewModel::checkForAppUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (strings.isUzbek) "Yangilanishni tekshirish" else "Check for Updates")
                    }
                }
            }

            item {
                SettingSectionCard(title = strings.backupRestoreLabel) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("sozlab_backup.json") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.exportBackup)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json")) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.importBackup)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val tokens = uz.sozlab.vocab.core.ui.theme.bentoTokens()
    uz.sozlab.vocab.core.ui.components.BentoBox(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = tokens.border,
        borderWidth = 1.5.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
