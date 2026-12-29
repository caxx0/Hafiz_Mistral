package app.hafiz.quran.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import app.hafiz.quran.domain.Levels
import app.hafiz.quran.domain.Stats
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JannahGarden(
    stats: Stats,
    badgesCount: Int,
    modifier: Modifier = Modifier,
) {
    val level = Levels.levelFor(stats.totalPoints)
    val t = if (animationsDisabledForTest()) 0.5f else {
        val transition = rememberInfiniteTransition()
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)),
        ).value
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF42A5F5), Color(0xFF90CAF9), Color(0xFFE3F2FD)),
            ),
            size = Size(w, h * 0.62f),
        )

        val sun = Offset(w * 0.84f, h * 0.14f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x66FFD54F), Color.Transparent),
                center = sun,
                radius = w * 0.16f,
            ),
            radius = w * 0.16f,
            center = sun,
        )
        drawCircle(Color(0xFFFFD54F), radius = w * 0.05f, center = sun)
        repeat(8) { i ->
            val angle = (i * 45f + t * 40f) * Math.PI.toFloat() / 180f
            drawLine(
                Color(0xFFFFD54F),
                Offset(sun.x + cos(angle) * w * 0.065f, sun.y + sin(angle) * w * 0.065f),
                Offset(sun.x + cos(angle) * w * 0.09f, sun.y + sin(angle) * w * 0.09f),
                strokeWidth = w * 0.006f,
            )
        }

        repeat(3) { i ->
            val cloudX = ((t + i * 0.37f) % 1.25f - 0.12f) * w
            val cloudY = h * (0.08f + i * 0.06f)
            drawCloud(Offset(cloudX, cloudY), w * 0.045f)
        }

        repeat(2) { i ->
            val birdX = ((t * (0.6f + i * 0.2f) + i * 0.5f) % 1.2f - 0.1f) * w
            val birdY = h * (0.16f + i * 0.06f)
            drawBird(Offset(birdX, birdY), w * 0.02f)
        }

        drawRect(Color(0xFF9CCC65), topLeft = Offset(0f, h * 0.42f), size = Size(w, h * 0.30f))
        drawRect(Color(0xFF81C784), topLeft = Offset(0f, h * 0.52f), size = Size(w, h * 0.34f))
        drawRect(Color(0xFF66BB6A), topLeft = Offset(0f, h * 0.66f), size = Size(w, h * 0.34f))

        repeat(14) { i ->
            val gx = w * (0.03f + ((i * 0.37f) % 1f) * 0.94f)
            val gy = h * (0.70f + ((i * 0.53f) % 1f) * 0.12f)
            drawLine(Color(0xFF2E7D32), Offset(gx, gy), Offset(gx - w * 0.006f, gy - h * 0.02f), strokeWidth = w * 0.003f)
            drawLine(Color(0xFF2E7D32), Offset(gx, gy), Offset(gx + w * 0.006f, gy - h * 0.022f), strokeWidth = w * 0.003f)
        }

        drawRect(Color(0xFFD7CCC8), topLeft = Offset(0f, h * 0.84f), size = Size(w, h * 0.03f))
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))),
            topLeft = Offset(0f, h * 0.87f),
            size = Size(w, h * 0.13f),
        )
        repeat(7) { i ->
            val rx = ((t * 1.6f + i * 0.16f) % 1f) * w
            val ry = h * (0.89f + (i % 3) * 0.025f)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.5f),
                topLeft = Offset(rx, ry),
                size = Size(w * 0.06f, h * 0.008f),
                cornerRadius = CornerRadius(h * 0.004f),
            )
        }

        val treeCount = (1 + level / 2).coerceAtMost(5)
        repeat(treeCount) { i ->
            val x = w * (i + 1) / (treeCount + 1)
            drawTree(x = x, groundY = h * 0.87f, stage = level, unit = w)
        }

        if (level >= 7) {
            drawPalm(x = w * 0.07f, groundY = h * 0.87f, unit = w)
            drawPalm(x = w * 0.94f, groundY = h * 0.87f, unit = w)
        }

        val flowerCount = (stats.versesLearned.size / 4).coerceAtMost(16)
        val petalColors = listOf(Color(0xFFFF8A80), Color(0xFFFFD166), Color(0xFFB388FF), Color(0xFFF48FB1))
        repeat(flowerCount) { i ->
            val fx = w * (0.06f + ((i * 0.61803398f) % 1f) * 0.88f)
            val fy = h * (0.70f + ((i * 0.41f) % 1f) * 0.12f)
            drawFlower(Offset(fx, fy), w * 0.013f, petalColors[i % petalColors.size])
        }

        val butterflyCount = badgesCount.coerceAtMost(5)
        repeat(butterflyCount) { i ->
            val speed = 0.4f + i * 0.11f
            val bx = ((t * speed + i * 0.29f) % 1f) * w
            val by = h * (0.22f + i * 0.07f) + sin((t * 8f + i * 2f) * Math.PI.toFloat()) * h * 0.05f
            val flap = 0.3f + abs(sin(t * 50f + i)) * 0.7f
            drawButterfly(Offset(bx, by), w * 0.02f, flap, i)
        }
    }
}

private fun DrawScope.drawCloud(center: Offset, unit: Float) {
    val shade = Color(0xFFB0BEC5).copy(alpha = 0.5f)
    drawCircle(shade, radius = unit * 0.95f, center = Offset(center.x, center.y + unit * 0.35f))
    val color = Color.White.copy(alpha = 0.95f)
    drawCircle(color, radius = unit, center = center)
    drawCircle(color, radius = unit * 0.75f, center = Offset(center.x - unit * 0.9f, center.y + unit * 0.25f))
    drawCircle(color, radius = unit * 0.75f, center = Offset(center.x + unit * 0.9f, center.y + unit * 0.25f))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - unit * 1.6f, center.y + unit * 0.2f),
        size = Size(unit * 3.2f, unit * 0.7f),
        cornerRadius = CornerRadius(unit * 0.35f),
    )
}

private fun DrawScope.drawBird(center: Offset, unit: Float) {
    val left = Path().apply {
        moveTo(center.x - unit, center.y)
        quadraticBezierTo(center.x - unit * 0.5f, center.y - unit * 0.7f, center.x, center.y)
    }
    val right = Path().apply {
        moveTo(center.x, center.y)
        quadraticBezierTo(center.x + unit * 0.5f, center.y - unit * 0.7f, center.x + unit, center.y)
    }
    drawPath(left, Color(0xFF546E7A), style = Stroke(width = unit * 0.18f))
    drawPath(right, Color(0xFF546E7A), style = Stroke(width = unit * 0.18f))
}

private fun DrawScope.drawTree(x: Float, groundY: Float, stage: Int, unit: Float) {
    when {
        stage <= 2 -> {
            drawLine(Color(0xFF2E7D32), Offset(x, groundY), Offset(x, groundY - unit * 0.05f), strokeWidth = unit * 0.008f)
            drawCircle(Color(0xFF43A047), radius = unit * 0.018f, center = Offset(x - unit * 0.015f, groundY - unit * 0.05f))
            drawCircle(Color(0xFF43A047), radius = unit * 0.018f, center = Offset(x + unit * 0.015f, groundY - unit * 0.06f))
        }
        stage <= 5 -> {
            drawRect(Color(0xFF795548), topLeft = Offset(x - unit * 0.008f, groundY - unit * 0.14f), size = Size(unit * 0.016f, unit * 0.14f))
            drawCircle(Color(0xFF66BB6A), radius = unit * 0.05f, center = Offset(x, groundY - unit * 0.17f))
            drawCircle(Color(0xFF81C784), radius = unit * 0.025f, center = Offset(x - unit * 0.02f, groundY - unit * 0.19f))
        }
        else -> {
            val trunkHeight = unit * (if (stage >= 9) 0.24f else 0.19f)
            val trunkTop = groundY - trunkHeight
            drawRect(Color(0xFF6D4C41), topLeft = Offset(x - unit * 0.014f, trunkTop), size = Size(unit * 0.028f, trunkHeight))
            drawLine(Color(0xFF6D4C41), Offset(x, trunkTop + unit * 0.04f), Offset(x - unit * 0.05f, trunkTop - unit * 0.02f), strokeWidth = unit * 0.01f)
            drawLine(Color(0xFF6D4C41), Offset(x, trunkTop + unit * 0.06f), Offset(x + unit * 0.05f, trunkTop), strokeWidth = unit * 0.01f)
            val canopyColor = if (stage >= 9) Color(0xFF2E7D32) else Color(0xFF43A047)
            val highlight = if (stage >= 9) Color(0xFF43A047) else Color(0xFF66BB6A)
            drawCircle(canopyColor, radius = unit * 0.075f, center = Offset(x, trunkTop - unit * 0.04f))
            drawCircle(canopyColor, radius = unit * 0.055f, center = Offset(x - unit * 0.06f, trunkTop + unit * 0.01f))
            drawCircle(canopyColor, radius = unit * 0.055f, center = Offset(x + unit * 0.06f, trunkTop + unit * 0.01f))
            drawCircle(highlight, radius = unit * 0.035f, center = Offset(x - unit * 0.025f, trunkTop - unit * 0.07f))
            if (stage >= 9) {
                repeat(4) { i ->
                    val angle = i * 1.7f
                    drawCircle(
                        Color(0xFFFFA726),
                        radius = unit * 0.012f,
                        center = Offset(x + cos(angle) * unit * 0.06f, trunkTop - unit * 0.03f + sin(angle) * unit * 0.04f),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawPalm(x: Float, groundY: Float, unit: Float) {
    val trunk = Path().apply {
        moveTo(x, groundY)
        quadraticBezierTo(x - unit * 0.02f, groundY - unit * 0.15f, x + unit * 0.02f, groundY - unit * 0.28f)
    }
    drawPath(trunk, Color(0xFF8D6E63), style = Stroke(width = unit * 0.018f))
    val top = Offset(x + unit * 0.02f, groundY - unit * 0.28f)
    repeat(6) { i ->
        val angle = (i * 60f) * Math.PI.toFloat() / 180f
        val end = Offset(top.x + cos(angle) * unit * 0.09f, top.y + sin(angle) * unit * 0.05f - unit * 0.02f)
        val leaf = Path().apply {
            moveTo(top.x, top.y)
            quadraticBezierTo(
                (top.x + end.x) / 2f, (top.y + end.y) / 2f - unit * 0.02f,
                end.x, end.y,
            )
            quadraticBezierTo(
                (top.x + end.x) / 2f, (top.y + end.y) / 2f + unit * 0.015f,
                top.x, top.y,
            )
            close()
        }
        drawPath(leaf, Color(0xFF2E7D32))
    }
    drawCircle(Color(0xFF795548), radius = unit * 0.012f, center = top)
}

private fun DrawScope.drawFlower(center: Offset, unit: Float, petalColor: Color) {
    drawLine(Color(0xFF2E7D32), Offset(center.x, center.y + unit * 2.2f), center, strokeWidth = unit * 0.35f)
    drawOval(
        color = Color(0xFF43A047),
        topLeft = Offset(center.x, center.y + unit * 0.8f),
        size = Size(unit * 0.9f, unit * 0.4f),
    )
    repeat(5) { i ->
        val angle = i * 72f * Math.PI.toFloat() / 180f
        drawCircle(
            petalColor,
            radius = unit * 0.55f,
            center = Offset(center.x + cos(angle) * unit * 0.7f, center.y + sin(angle) * unit * 0.7f),
        )
    }
    drawCircle(Color(0xFFFFF59D), radius = unit * 0.45f, center = center)
}

private fun DrawScope.drawButterfly(center: Offset, unit: Float, flap: Float, index: Int) {
    val colors = listOf(Color(0xFF7986CB), Color(0xFFFF8A65), Color(0xFF4DB6AC), Color(0xFFBA68C8), Color(0xFFFFD54F))
    val color = colors[index % colors.size]
    listOf(-1f, 1f).forEach { side ->
        drawOval(
            color = color.copy(alpha = 0.85f),
            topLeft = Offset(center.x + side * unit * 0.05f - (if (side < 0) unit * flap else 0f), center.y - unit * 0.7f),
            size = Size(unit * flap, unit * 0.8f),
        )
        drawOval(
            color = color.copy(alpha = 0.7f),
            topLeft = Offset(center.x + side * unit * 0.05f - (if (side < 0) unit * flap * 0.7f else 0f), center.y + unit * 0.05f),
            size = Size(unit * flap * 0.7f, unit * 0.55f),
        )
    }
    drawOval(Color(0xFF37474F), topLeft = Offset(center.x - unit * 0.08f, center.y - unit * 0.7f), size = Size(unit * 0.16f, unit * 1.4f))
    drawLine(Color(0xFF37474F), Offset(center.x, center.y - unit * 0.7f), Offset(center.x - unit * 0.15f, center.y - unit * 1.0f), strokeWidth = unit * 0.05f)
    drawLine(Color(0xFF37474F), Offset(center.x, center.y - unit * 0.7f), Offset(center.x + unit * 0.15f, center.y - unit * 1.0f), strokeWidth = unit * 0.05f)
}
