package app.hafiz.quran.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.Badge
import app.hafiz.quran.domain.Levels
import app.hafiz.quran.domain.Stats
import app.hafiz.quran.domain.badgesEarned
import app.hafiz.quran.ui.JannahGarden
import app.hafiz.quran.ui.PointsChip
import app.hafiz.quran.ui.SectionCard
import app.hafiz.quran.ui.StatCard

@Composable
fun ProgressScreen(viewModel: AppViewModel = viewModel()) {
    val profile by viewModel.activeProfile.collectAsState()
    var stats by remember { mutableStateOf(Stats()) }
    var streak by remember { mutableStateOf(0) }
    var badges by remember { mutableStateOf<Set<Badge>>(emptySet()) }

    LaunchedEffect(profile?.id) {
        val id = profile?.id ?: return@LaunchedEffect
        val result = viewModel.repository.stats(id)
        stats = result.first
        streak = result.second
        badges = badgesEarned(stats, streak)
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = androidx.compose.ui.res.stringResource(R.string.progress_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        PointsChip(stats.totalPoints, modifier = Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard(
                icon = "🔥",
                value = "$streak",
                label = androidx.compose.ui.res.stringResource(R.string.home_streak),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                icon = "🏆",
                value = "${Levels.levelFor(stats.totalPoints)}/10",
                label = androidx.compose.ui.res.stringResource(R.string.progress_level),
                modifier = Modifier.weight(1f),
            )
            StatCard(
                icon = "📖",
                value = "${stats.versesLearned.size}",
                label = androidx.compose.ui.res.stringResource(R.string.reader_verses),
                modifier = Modifier.weight(1f),
            )
        }

        SectionCard(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.progress_badges),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Badge.entries.forEach { badge ->
                val earned = badge in badges
                Text(
                    text = "${if (earned) "✅" else "⬜"} ${badgeLabel(badge)}",
                    color = if (earned) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 3.dp),
                )
            }
        }

        SectionCard(modifier = Modifier.padding(top = 8.dp)) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.progress_garden),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${androidx.compose.ui.res.stringResource(R.string.progress_level)} ${Levels.levelFor(stats.totalPoints)} — ${stats.versesLearned.size} ${androidx.compose.ui.res.stringResource(R.string.reader_verses)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            JannahGarden(
                stats = stats,
                badgesCount = badges.size,
                modifier = Modifier.fillMaxWidth().height(240.dp),
            )
        }
    }
}

@Composable
private fun badgeLabel(badge: Badge): String = when (badge) {
    Badge.FIRST_STEP -> androidx.compose.ui.res.stringResource(R.string.badge_first_step)
    Badge.STREAK_3 -> androidx.compose.ui.res.stringResource(R.string.badge_streak_3)
    Badge.STREAK_7 -> androidx.compose.ui.res.stringResource(R.string.badge_streak_7)
    Badge.STREAK_30 -> androidx.compose.ui.res.stringResource(R.string.badge_streak_30)
    Badge.VERSES_10 -> androidx.compose.ui.res.stringResource(R.string.badge_verses_10)
    Badge.FIRST_SURAH -> androidx.compose.ui.res.stringResource(R.string.badge_first_surah)
}
