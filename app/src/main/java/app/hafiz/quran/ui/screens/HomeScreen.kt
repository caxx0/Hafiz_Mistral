package app.hafiz.quran.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.ActionType
import app.hafiz.quran.domain.DailyGoal
import app.hafiz.quran.domain.Levels
import app.hafiz.quran.ui.Mascot
import app.hafiz.quran.ui.PointsChip
import app.hafiz.quran.ui.ReliefButton
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onRead: () -> Unit,
    onListen: () -> Unit,
    onMemorize: () -> Unit,
    onProgress: () -> Unit,
    onFamily: () -> Unit,
    onSettings: () -> Unit,
    viewModel: AppViewModel = viewModel(),
) {
    val profile by viewModel.activeProfile.collectAsState()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    var points by remember { mutableIntStateOf(0) }
    var totalPoints by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var dailyGoal by remember { mutableStateOf(DailyGoal.TEN) }

    LaunchedEffect(profile?.id) {
        val id = profile?.id ?: return@LaunchedEffect
        points = viewModel.repository.dailyPoints(id, LocalDate.now())
        val (stats, currentStreak) = viewModel.repository.stats(id)
        totalPoints = stats.totalPoints
        streak = currentStreak
        val progress = app.hafiz.quran.data.AppDatabase.get(context).progressDao().progress(id)
        dailyGoal = DailyGoal.entries[(progress?.dailyGoalOrdinal ?: 1).coerceIn(0, 2)]
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        profile?.let { p ->
            Text(
                text = "${androidx.compose.ui.res.stringResource(R.string.home_greeting)} ${p.firstName} !",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        Mascot(
            guide = profile?.guide ?: app.hafiz.quran.domain.Guide.GIRL,
            modifier = Modifier.size(140.dp),
            celebrating = points >= dailyGoal.points,
        )
        PointsChip(points = totalPoints, modifier = Modifier.padding(vertical = 8.dp))
        Text(
            text = "${androidx.compose.ui.res.stringResource(R.string.home_streak)} : $streak",
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "${androidx.compose.ui.res.stringResource(R.string.progress_level)} ${Levels.levelFor(totalPoints)}",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 12.dp),
        )

        DailyGoal.entries.forEach { goal ->
            ReliefButton(
                onClick = {
                    dailyGoal = goal
                    profile?.id?.let { id ->
                        scope.launch { viewModel.repository.setDailyGoal(id, goal) }
                    }
                },
                text = "${goal.points} ${androidx.compose.ui.res.stringResource(R.string.home_daily_goal)}",
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                containerColor = if (dailyGoal == goal) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (dailyGoal == goal) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.home_challenges),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(text = androidx.compose.ui.res.stringResource(R.string.challenge_read5))
        Text(text = androidx.compose.ui.res.stringResource(R.string.challenge_listen3))
        Text(text = androidx.compose.ui.res.stringResource(R.string.challenge_memorize3))
        Text(text = androidx.compose.ui.res.stringResource(R.string.chest_20))

        ReliefButton(
            onClick = onRead,
            text = androidx.compose.ui.res.stringResource(R.string.home_read),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        ReliefButton(
            onClick = onListen,
            text = androidx.compose.ui.res.stringResource(R.string.home_listen),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = onMemorize,
            text = androidx.compose.ui.res.stringResource(R.string.home_memorize),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = onProgress,
            text = androidx.compose.ui.res.stringResource(R.string.home_progress),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ReliefButton(
            onClick = onFamily,
            text = androidx.compose.ui.res.stringResource(R.string.home_family),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        ReliefButton(
            onClick = onSettings,
            text = androidx.compose.ui.res.stringResource(R.string.home_settings),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
