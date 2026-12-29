package app.hafiz.quran.ui

import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import app.hafiz.quran.domain.Guide
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        try {
            Settings.Global.getString(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
            ) == "0"
        } catch (e: Exception) {
            false
        }
    }
}

private fun DrawScope.star(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0..9) {
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val angle = Math.toRadians((i * 36 - 90).toDouble())
        val point = Offset(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
        if (i == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun Mascot(
    guide: Guide,
    modifier: Modifier = Modifier,
    celebrating: Boolean = false,
) {
    val reduced = rememberReducedMotion() || animationsDisabledForTest()
    val wave = if (reduced) 0f else {
        val transition = rememberInfiniteTransition()
        transition.animateFloat(
            initialValue = -20f,
            targetValue = 20f,
            animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        ).value
    }
    val blink = if (reduced) 1f else {
        val transition = rememberInfiniteTransition()
        transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                keyframes {
                    durationMillis = 3200
                    1f at 0
                    0.08f at 3050
                    1f at 3200
                },
            ),
        ).value
    }

    val bodyColor = if (guide == Guide.GIRL) Color(0xFFFF9EBB) else Color(0xFF64B5F6)
    val headColor = if (guide == Guide.GIRL) Color(0xFFFFB3C6) else Color(0xFF90CAF9)
    val hairColor = if (guide == Guide.GIRL) Color(0xFF6D4C41) else Color(0xFF4E342E)
    val footColor = if (guide == Guide.GIRL) Color(0xFFE57A9B) else Color(0xFF42A5F5)

    Canvas(modifier = modifier) {
        val unit = size.minDimension
        val cx = size.width / 2

        drawOval(
            color = Color.Black.copy(alpha = 0.08f),
            topLeft = Offset(cx - unit * 0.26f, size.height * 0.90f),
            size = Size(unit * 0.52f, unit * 0.06f),
        )

        if (celebrating) {
            val starColor = Color(0xFFFFC107)
            star(Offset(cx - unit * 0.42f, unit * 0.22f), unit * 0.07f, starColor)
            star(Offset(cx + unit * 0.42f, unit * 0.28f), unit * 0.06f, starColor)
            star(Offset(cx + unit * 0.30f, unit * 0.08f), unit * 0.05f, starColor)
            star(Offset(cx - unit * 0.30f, unit * 0.06f), unit * 0.05f, Color(0xFFFF8A65))
        }

        listOf(-1f, 1f).forEach { side ->
            drawOval(
                color = footColor,
                topLeft = Offset(cx + side * unit * 0.11f - unit * 0.06f, size.height * 0.85f),
                size = Size(unit * 0.12f, unit * 0.07f),
            )
        }

        drawOval(
            color = bodyColor,
            topLeft = Offset(cx - unit * 0.22f, size.height * 0.52f),
            size = Size(unit * 0.44f, unit * 0.36f),
        )
        drawOval(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(cx - unit * 0.13f, size.height * 0.60f),
            size = Size(unit * 0.26f, unit * 0.22f),
        )

        drawCircle(bodyColor, radius = unit * 0.07f, center = Offset(cx - unit * 0.24f, size.height * 0.62f))
        rotate(degrees = wave, pivot = Offset(cx + unit * 0.20f, size.height * 0.60f)) {
            drawCircle(bodyColor, radius = unit * 0.075f, center = Offset(cx + unit * 0.30f, size.height * 0.48f))
        }

        val headCenter = Offset(cx, size.height * 0.34f)
        val headRadius = unit * 0.26f
        drawCircle(headColor, radius = headRadius, center = headCenter)

        if (guide == Guide.GIRL) {
            drawCircle(hairColor, radius = unit * 0.09f, center = Offset(cx - unit * 0.28f, size.height * 0.28f))
            drawCircle(hairColor, radius = unit * 0.09f, center = Offset(cx + unit * 0.28f, size.height * 0.28f))
            drawCircle(Color(0xFFFFD166), radius = unit * 0.025f, center = Offset(cx - unit * 0.21f, size.height * 0.34f))
            drawCircle(Color(0xFFFFD166), radius = unit * 0.025f, center = Offset(cx + unit * 0.21f, size.height * 0.34f))
        }

        val hairPath = Path().apply {
            moveTo(headCenter.x - headRadius * 0.92f, headCenter.y - headRadius * 0.35f)
            quadraticBezierTo(
                headCenter.x, headCenter.y - headRadius * 1.5f,
                headCenter.x + headRadius * 0.92f, headCenter.y - headRadius * 0.35f,
            )
            quadraticBezierTo(
                headCenter.x, headCenter.y - headRadius * 0.95f,
                headCenter.x - headRadius * 0.92f, headCenter.y - headRadius * 0.35f,
            )
            close()
        }
        drawPath(hairPath, hairColor)

        if (guide == Guide.BOY) {
            repeat(3) { i ->
                val spikeX = headCenter.x + (i - 1) * headRadius * 0.45f
                val spike = Path().apply {
                    moveTo(spikeX - headRadius * 0.18f, headCenter.y - headRadius * 0.85f)
                    lineTo(spikeX, headCenter.y - headRadius * 1.35f)
                    lineTo(spikeX + headRadius * 0.18f, headCenter.y - headRadius * 0.85f)
                    close()
                }
                drawPath(spike, hairColor)
            }
        }

        val eyeY = headCenter.y + headRadius * 0.05f
        val eyeW = unit * 0.045f
        val eyeH = unit * 0.06f * blink
        listOf(-1f, 1f).forEach { side ->
            val eyeX = headCenter.x + side * headRadius * 0.38f
            drawOval(
                color = Color(0xFF263238),
                topLeft = Offset(eyeX - eyeW / 2, eyeY - eyeH / 2),
                size = Size(eyeW, eyeH.coerceAtLeast(1f)),
            )
            if (blink > 0.5f) {
                drawCircle(
                    Color.White,
                    radius = unit * 0.012f,
                    center = Offset(eyeX - eyeW * 0.2f, eyeY - eyeH * 0.25f),
                )
            }
            val brow = Path().apply {
                moveTo(eyeX - eyeW * 0.7f, eyeY - unit * 0.055f)
                quadraticBezierTo(eyeX, eyeY - unit * 0.075f, eyeX + eyeW * 0.7f, eyeY - unit * 0.055f)
            }
            drawPath(brow, hairColor, style = Stroke(width = unit * 0.012f))
        }

        listOf(-1f, 1f).forEach { side ->
            drawCircle(
                Color(0xFFFF8A80).copy(alpha = 0.55f),
                radius = unit * 0.035f,
                center = Offset(headCenter.x + side * headRadius * 0.68f, headCenter.y + headRadius * 0.38f),
            )
        }

        val mouth = Path().apply {
            moveTo(headCenter.x - headRadius * 0.28f, headCenter.y + headRadius * 0.38f)
            quadraticBezierTo(
                headCenter.x, headCenter.y + headRadius * 0.85f,
                headCenter.x + headRadius * 0.28f, headCenter.y + headRadius * 0.38f,
            )
            quadraticBezierTo(
                headCenter.x, headCenter.y + headRadius * 0.5f,
                headCenter.x - headRadius * 0.28f, headCenter.y + headRadius * 0.38f,
            )
            close()
        }
        drawPath(mouth, Color(0xFF8D4004))
        drawOval(
            color = Color(0xFFFF8A80),
            topLeft = Offset(headCenter.x - headRadius * 0.12f, headCenter.y + headRadius * 0.55f),
            size = Size(headRadius * 0.24f, headRadius * 0.14f),
        )
    }
}
