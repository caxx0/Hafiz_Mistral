package app.hafiz.quran.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.hafiz.quran.AppViewModel
import app.hafiz.quran.R
import app.hafiz.quran.domain.Badge
import app.hafiz.quran.domain.Levels
import app.hafiz.quran.domain.Stats
import app.hafiz.quran.domain.badgesEarned
import app.hafiz.quran.ui.PointsChip
import kotlin.math.cos
import kotlin.math.sin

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
        Text(
            text = "${androidx.compose.ui.res.stringResource(R.string.progress_level)} ${Levels.levelFor(stats.totalPoints)} / 10",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(text = "${androidx.compose.ui.res.stringResource(R.string.home_streak)} : $streak")
        Text(text = "${stats.versesLearned.size} ${androidx.compose.ui.res.stringResource(R.string.reader_verses)}")

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.progress_badges),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        Badge.entries.forEach { badge ->
            val earned = badge in badges
            Text(
                text = "${if (earned) "✅" else "⬜"} ${badgeLabel(badge)}",
                color = if (earned) MaterialTheme.colorScheme.onBackground
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 2.dp),
            )
        }

        Text(
            text = androidx.compose.ui.res.stringResource(R.string.progress_garden),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp),
        )
        JannahGarden(modifier = Modifier.fillMaxWidth().height(220.dp), stats = stats, badgesCount = badges.size)
    }
}

@androidx.compose.runtime.Composable
private fun badgeLabel(badge: Badge): String = when (badge) {
    Badge.FIRST_STEP -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_first_step)
    Badge.STREAK_3 -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_streak_3)
    Badge.STREAK_7 -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_streak_7)
    Badge.STREAK_30 -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_streak_30)
    Badge.VERSES_10 -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_verses_10)
    Badge.FIRST_SURAH -> androidx.compose.ui.res.stringResource(app.hafiz.quran.R.string.badge_first_surah)
}

@Composable
private fun JannahGarden(
    stats: Stats,
    badgesCount: Int,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val level = Levels.levelFor(stats.totalPoints)
        drawRect(Color(0xFFBFE3FF))
        drawRect(Color(0xFF8BC34A), topLeft = Offset(0f, size.height * 0.55f), size = Size(size.width, size.height * 0.45f))
        drawRect(
            Color(0xFF4FC3F7),
            topLeft = Offset(0f, size.height * 0.75f),
            size = Size(size.width, size.height * 0.08f),
        )

        val treeCount = level.coerceAtLeast(1)
        repeat(treeCount) { i ->
            val x = size.width * (i + 1) / (treeCount + 1)
            val trunkHeight = size.height * 0.18f
            drawRect(
                Color(0xFF795548),
                topLeft = Offset(x - size.width * 0.012f, size.height * 0.55f - trunkHeight),
                size = Size(size.width * 0.024f, trunkHeight),
            )
            drawCircle(
                Color(0xFF43A047),
                radius = size.width * 0.06f,
                center = Offset(x, size.height * 0.55f - trunkHeight),
            )
        }

        val flowerCount = (stats.versesLearned.size / 5).coerceAtMost(12)
        repeat(flowerCount) { i ->
            val angle = i * 2.4
            val x = size.width * 0.5f + cos(angle).toFloat() * size.width * 0.4f
            val y = size.height * 0.88f + sin(angle).toFloat() * size.height * 0.04f
            drawCircle(Color(0xFFFF8A80), radius = size.width * 0.012f, center = Offset(x, y))
            drawCircle(Color(0xFFFFD166), radius = size.width * 0.005f, center = Offset(x, y))
        }

        repeat(badgesCount.coerceAtMost(6)) { i ->
            val x = size.width * (0.15f + i * 0.14f)
            val y = size.height * 0.2f + (i % 2) * size.height * 0.08f
            drawCircle(Color(0xFFFFD166), radius = size.width * 0.015f, center = Offset(x, y))
            val wing = Path().apply {
                moveTo(x, y)
                quadraticBezierTo(x - size.width * 0.03f, y - size.height * 0.04f, x - size.width * 0.05f, y)
                quadraticBezierTo(x - size.width * 0.03f, y + size.height * 0.02f, x, y)
                close()
            }
            drawPath(wing, Color(0xFF7986CB).copy(alpha = 0.8f))
        }
    }
}
