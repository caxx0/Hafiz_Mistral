package app.hafiz.quran.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.Profile
import app.hafiz.quran.domain.ThemeId
import app.hafiz.quran.domain.WeekGoal
import app.hafiz.quran.domain.familyDailyGoalReached
import app.hafiz.quran.domain.parentChallenge
import app.hafiz.quran.domain.weekGoalReached
import app.hafiz.quran.ui.ReliefButton
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun FamilyScreen(viewModel: AppViewModel = viewModel()) {
    val profiles by viewModel.profiles.collectAsState()
    val weekGoal by viewModel.settings.weekGoal.collectAsState(initial = WeekGoal.NONE)
    val scope = rememberCoroutineScope()
    var weeklyPoints by remember { mutableStateOf<Map<Long, Int>>(emptyMap()) }
    var parentGate by remember { mutableStateOf(false) }
    var challenge by remember { mutableStateOf(app.hafiz.quran.domain.ParentChallenge(2, 3, '+')) }
    var answer by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf(false) }
    var showSummary by remember { mutableStateOf(false) }

    LaunchedEffect(profiles) {
        val today = LocalDate.now()
        val from = today.with(java.time.DayOfWeek.MONDAY)
        weeklyPoints = profiles.associate { p ->
            p.id to viewModel.repository.weekPoints(p.id, from, today)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.family_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.family_week_goal),
            modifier = Modifier.padding(top = 12.dp),
        )
        WeekGoal.entries.forEach { goal ->
            ReliefButton(
                onClick = { scope.launch { viewModel.settings.setWeekGoal(goal) } },
                text = when (goal) {
                    WeekGoal.NONE -> androidx.compose.ui.res.stringResource(R.string.week_goal_none)
                    WeekGoal.HUNDRED -> androidx.compose.ui.res.stringResource(R.string.week_goal_100)
                    WeekGoal.TWO_HUNDRED_FIFTY -> androidx.compose.ui.res.stringResource(R.string.week_goal_250)
                    WeekGoal.FIVE_HUNDRED -> androidx.compose.ui.res.stringResource(R.string.week_goal_500)
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                containerColor = if (weekGoal == goal) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (weekGoal == goal) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        profiles.forEach { profile ->
            Text(
                text = "${profile.firstName} : ${weeklyPoints[profile.id] ?: 0} pts",
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        ReliefButton(
            onClick = {
                challenge = parentChallenge()
                answer = ""
                gateError = false
                parentGate = true
            },
            text = androidx.compose.ui.res.stringResource(R.string.family_parent_summary),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )

        if (parentGate) {
            Text(text = challenge.question, style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = gateError,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                singleLine = true,
            )
            ReliefButton(
                onClick = {
                    if (challenge.validate(answer.toIntOrNull() ?: Int.MIN_VALUE)) {
                        parentGate = false
                        showSummary = true
                    } else {
                        gateError = true
                    }
                },
                text = androidx.compose.ui.res.stringResource(R.string.family_parent_gate),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (showSummary) {
            val today = LocalDate.now()
            val from = today.with(java.time.DayOfWeek.MONDAY)
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.family_parent_summary),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp),
            )
            profiles.forEach { profile ->
                val points = weeklyPoints[profile.id] ?: 0
                Text(text = "${profile.firstName} : $points pts / ${weekGoal.points ?: 0}")
            }
            Text(
                text = "${androidx.compose.ui.res.stringResource(R.string.family_week_goal)} : " +
                    if (weekGoalReached(weekGoal, weeklyPoints.values)) "✅" else "⬜",
            )
            profiles.forEach { profile ->
                ReliefButton(
                    onClick = {
                        scope.launch {
                            viewModel.repository.deleteProfile(profile.id)
                            if (profile.id == viewModel.activeProfileId.value) viewModel.selectProfile(null)
                        }
                    },
                    text = "${androidx.compose.ui.res.stringResource(R.string.family_delete)} : ${profile.firstName}",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    containerColor = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: AppViewModel = viewModel()) {
    val profile by viewModel.activeProfile.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reminderTime by viewModel.settings.reminderTime.collectAsState(initial = null)
    var showTimePicker by remember { mutableStateOf(false) }
    var backupText by remember { mutableStateOf<String?>(null) }
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.backupRepository.exportJson()
                context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (json != null) viewModel.backupRepository.importJson(json)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.settings_theme),
            modifier = Modifier.padding(top = 12.dp),
        )
        ThemeId.entries.forEach { theme ->
            ReliefButton(
                onClick = {
                    profile?.let { p ->
                        scope.launch {
                            viewModel.repository.updateProfile(p.copy(theme = theme))
                        }
                    }
                },
                text = when (theme) {
                    ThemeId.SYSTEM -> androidx.compose.ui.res.stringResource(R.string.theme_system)
                    ThemeId.LIGHT -> androidx.compose.ui.res.stringResource(R.string.theme_light)
                    ThemeId.DARK -> androidx.compose.ui.res.stringResource(R.string.theme_dark)
                    ThemeId.PINK -> androidx.compose.ui.res.stringResource(R.string.theme_pink)
                    ThemeId.PURPLE -> androidx.compose.ui.res.stringResource(R.string.theme_purple)
                    ThemeId.SKY -> androidx.compose.ui.res.stringResource(R.string.theme_sky)
                    ThemeId.BEIGE -> androidx.compose.ui.res.stringResource(R.string.theme_beige)
                    ThemeId.WHITE -> androidx.compose.ui.res.stringResource(R.string.theme_white)
                    ThemeId.BLACK -> androidx.compose.ui.res.stringResource(R.string.theme_black)
                    ThemeId.NIGHT -> androidx.compose.ui.res.stringResource(R.string.theme_night)
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                containerColor = if (profile?.theme == theme) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (profile?.theme == theme) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.settings_reminder),
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(text = reminderTime?.toString() ?: androidx.compose.ui.res.stringResource(R.string.settings_reminder_off))
        ReliefButton(
            onClick = { showTimePicker = true },
            text = androidx.compose.ui.res.stringResource(R.string.settings_reminder),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = {
                scope.launch {
                    viewModel.settings.setReminderTime(null)
                    app.hafiz.quran.services.ReminderScheduler.schedule(context, null)
                }
            },
            text = androidx.compose.ui.res.stringResource(R.string.settings_reminder_off),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        ReliefButton(
            onClick = { exportLauncher.launch("hafiz-sauvegarde.json") },
            text = androidx.compose.ui.res.stringResource(R.string.settings_backup_export),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        ReliefButton(
            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
            text = androidx.compose.ui.res.stringResource(R.string.settings_backup_import),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.settings_sources),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.sources_text),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.external_credits),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp),
        )
    }

    if (showTimePicker) {
        val state = rememberTimePickerState()
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = state)
                ReliefButton(
                    onClick = {
                        val time = java.time.LocalTime.of(state.hour, state.minute)
                        scope.launch {
                            viewModel.settings.setReminderTime(time)
                            app.hafiz.quran.services.ReminderScheduler.schedule(context, time)
                        }
                        if (android.os.Build.VERSION.SDK_INT >= 33) {
                            notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showTimePicker = false
                    },
                    text = androidx.compose.ui.res.stringResource(R.string.common_save),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        }
    }
}
