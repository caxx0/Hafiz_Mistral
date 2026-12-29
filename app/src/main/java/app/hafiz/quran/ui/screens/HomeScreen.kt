package app.hafiz.quran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.data.AppDatabase
import app.hafiz.quran.domain.ChallengeProgress
import app.hafiz.quran.domain.DailyGoal
import app.hafiz.quran.domain.Guide
import app.hafiz.quran.domain.Levels
import app.hafiz.quran.ui.GoalProgressBar
import app.hafiz.quran.ui.Mascot
import app.hafiz.quran.ui.PointsChip
import app.hafiz.quran.ui.ReliefButton
import app.hafiz.quran.ui.SectionCard
import app.hafiz.quran.ui.StatCard
import java.time.LocalDate
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onRead: () -> Unit,
    onListen: () -> Unit,
    onMemorize: () -> Unit,
    onProgress: () -> Unit,
    viewModel: AppViewModel = viewModel(),
) {
    val profile by viewModel.activeProfile.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var points by remember { mutableIntStateOf(0) }
    var totalPoints by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var dailyGoal by remember { mutableStateOf(DailyGoal.TEN) }
    var challenges by remember { mutableStateOf(ChallengeProgress(0, 0, 0)) }
    var chestClaimed by remember { mutableStateOf(false) }

    fun reload(id: Long) {
        scope.launch {
            points = viewModel.repository.dailyPoints(id, LocalDate.now())
            val (stats, currentStreak) = viewModel.repository.stats(id)
            totalPoints = stats.totalPoints
            streak = currentStreak
            val progress = AppDatabase.get(context).progressDao().progress(id)
            dailyGoal = DailyGoal.entries[(progress?.dailyGoalOrdinal ?: 1).coerceIn(0, 2)]
            challenges = viewModel.repository.challengeProgress(id)
            chestClaimed = viewModel.repository.chestClaimed(id)
        }
    }

    LaunchedEffect(profile?.id) {
        profile?.id?.let { reload(it) }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primaryContainer,
                        ),
                    ),
                )
                .padding(16.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "${androidx.compose.ui.res.stringResource(R.string.home_greeting)} ${profile?.firstName ?: ""}!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    PointsChip(totalPoints)
                }
                Mascot(
                    guide = profile?.guide ?: Guide.GIRL,
                    modifier = Modifier.size(150.dp).padding(vertical = 4.dp),
                    celebrating = points >= dailyGoal.points,
                )
            }
            if (points >= dailyGoal.points) {
                app.hafiz.quran.ui.LottieFireworks(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(120.dp),
                )
            }
        }

        SectionCard {
            GoalProgressBar(current = points, goal = dailyGoal.points)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DailyGoal.entries.forEach { goal ->
                    ReliefButton(
                        onClick = {
                            dailyGoal = goal
                            profile?.id?.let { id ->
                                scope.launch {
                                    viewModel.repository.setDailyGoal(id, goal)
                                    reload(id)
                                }
                            }
                        },
                        text = "${goal.points} pts",
                        modifier = Modifier.weight(1f),
                        containerColor = if (dailyGoal == goal) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (dailyGoal == goal) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard("⭐", "$totalPoints", androidx.compose.ui.res.stringResource(R.string.home_points), Modifier.weight(1f))
            StatCard("🔥", "$streak", androidx.compose.ui.res.stringResource(R.string.home_streak), Modifier.weight(1f))
            StatCard("🏆", "${Levels.levelFor(totalPoints)}/10", androidx.compose.ui.res.stringResource(R.string.progress_level), Modifier.weight(1f))
        }

        SectionCard(modifier = Modifier.padding(top = 4.dp)) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.home_challenges),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            ChallengeRow(R.drawable.ic_book_open, androidx.compose.ui.res.stringResource(R.string.challenge_read5), challenges.read, 5)
            ChallengeRow(R.drawable.ic_brain, androidx.compose.ui.res.stringResource(R.string.challenge_learn3), challenges.learn, 3)
            ChallengeRow(R.drawable.ic_repeat, androidx.compose.ui.res.stringResource(R.string.challenge_review3), challenges.review, 3)
            ReliefButton(
                onClick = {
                    profile?.id?.let { id ->
                        scope.launch {
                            if (viewModel.repository.claimChest(id)) {
                                reload(id)
                            }
                        }
                    }
                },
                iconRes = R.drawable.ic_gift,
                enabled = challenges.allDone && !chestClaimed,
                text = if (chestClaimed) androidx.compose.ui.res.stringResource(R.string.chest_claimed)
                else androidx.compose.ui.res.stringResource(R.string.chest_claim),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                containerColor = if (chestClaimed) MaterialTheme.colorScheme.surfaceVariant
                else MaterialTheme.colorScheme.primary,
                contentColor = if (chestClaimed) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onPrimary,
            )
        }

        ReliefButton(
            onClick = onRead,
            iconRes = R.drawable.ic_book_open,
            text = androidx.compose.ui.res.stringResource(R.string.home_read),
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        )
        ReliefButton(
            onClick = onListen,
            iconRes = R.drawable.ic_headset,
            text = androidx.compose.ui.res.stringResource(R.string.home_listen),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = onMemorize,
            iconRes = R.drawable.ic_brain,
            text = androidx.compose.ui.res.stringResource(R.string.home_memorize),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        ReliefButton(
            onClick = onProgress,
            iconRes = R.drawable.ic_nav_trophy,
            text = androidx.compose.ui.res.stringResource(R.string.home_progress),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChallengeRow(iconRes: Int, label: String, current: Int, target: Int) {
    val done = current >= target
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Icon(
            painter = androidx.compose.ui.res.painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.padding(horizontal = 10.dp).weight(1f)) {
            Text(label, fontWeight = if (done) FontWeight.Bold else FontWeight.Normal)
            androidx.compose.material3.LinearProgressIndicator(
                progress = { (current.toFloat() / target).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
        Text(
            text = if (done) "✅" else "$current/$target",
            fontWeight = FontWeight.Bold,
            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
