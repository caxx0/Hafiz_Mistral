package app.hafiz.quran.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import app.hafiz.quran.R
import kotlin.random.Random

private fun Color.darken(factor: Float = 0.8f): Color =
    Color(red * factor, green * factor, blue * factor, alpha)

@Composable
fun ReliefButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    iconRes: Int? = null,
) {
    val textColor = if (enabled) contentColor else MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) containerColor.darken() else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(bottom = 5.dp),
    ) {
        Surface(
            color = if (enabled) containerColor else MaterialTheme.colorScheme.onSurfaceVariant,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            ) {
                if (iconRes != null) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(16.dp),
    )
}

@Composable
fun PointsChip(points: Int, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(50),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("⭐", fontSize = 16.sp)
            Text(
                text = "$points",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun StatCard(
    icon: String,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier) {
        Text(icon, fontSize = 26.sp)
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun GoalProgressBar(
    current: Int,
    goal: Int,
    modifier: Modifier = Modifier,
) {
    val ratio = (current.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = androidx.compose.ui.res.stringResource(R.string.home_daily_goal),
                fontWeight = FontWeight.Bold,
            )
            Text("$current / $goal", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary),
            )
        }
        if (ratio >= 1f) {
            Text(
                text = "🎉 ${androidx.compose.ui.res.stringResource(R.string.home_goal_reached)}",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val offset: Float,
    val speed: Float,
    val color: Color,
    val rotationSpeed: Float,
    val size: Float,
)

@Composable
fun Confetti(modifier: Modifier = Modifier, pieceCount: Int = 36) {
    val pieces = remember {
        val random = Random(20260101)
        val colors = listOf(
            Color(0xFFFFC107), Color(0xFFFF5252), Color(0xFF40C4FF),
            Color(0xFF69F0AE), Color(0xFFB388FF), Color(0xFFFF8A65),
        )
        List(pieceCount) {
            ConfettiPiece(
                x = random.nextFloat(),
                offset = random.nextFloat(),
                speed = 0.6f + random.nextFloat() * 0.8f,
                color = colors.random(random),
                rotationSpeed = 2f + random.nextFloat() * 6f,
                size = 6f + random.nextFloat() * 8f,
            )
        }
    }
    val t = if (animationsDisabledForTest()) 0.5f else {
        val transition = rememberInfiniteTransition()
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        ).value
    }
    androidx.compose.foundation.Canvas(modifier = modifier) {
        pieces.forEach { piece ->
            val progress = (piece.offset + t * piece.speed) % 1f
            val y = progress * size.height
            val x = piece.x * size.width + (progress * 40 - 20) * kotlin.math.sin(progress * 12).toFloat()
            val rotation = t * 360 * piece.rotationSpeed + piece.offset * 360
            rotate(degrees = rotation, pivot = Offset(x, y)) {
                drawRect(
                    color = piece.color,
                    topLeft = Offset(x - piece.size / 2, y - piece.size / 4),
                    size = androidx.compose.ui.geometry.Size(piece.size, piece.size / 2),
                )
            }
        }
    }
}

data class NavItem(val route: String, val labelKey: Int, val iconRes: Int)

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember {
        listOf(
            NavItem("home", R.string.nav_home, R.drawable.ic_nav_home),
            NavItem("surahs", R.string.nav_surahs, R.drawable.ic_nav_book),
            NavItem("progress", R.string.nav_progress, R.drawable.ic_nav_trophy),
            NavItem("family", R.string.nav_family, R.drawable.ic_nav_group),
            NavItem("settings", R.string.nav_settings, R.drawable.ic_nav_settings),
        )
    }
    NavigationBar(modifier = modifier, containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = stringResource(item.labelKey),
                    )
                },
                label = { Text(stringResource(item.labelKey), fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
}
