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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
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
            initialValue = -18f,
            targetValue = 18f,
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

    val bodyColor = if (guide == Guide.GIRL) Color(0xFFFFB3C6) else Color(0xFF90CAF9)
    val hairColor = if (guide == Guide.GIRL) Color(0xFF6D4C41) else Color(0xFF4E342E)

    Canvas(modifier = modifier) {
        val unit = size.minDimension
        val center = Offset(size.width / 2, size.height * 0.56f)
        val bodyRadius = unit * 0.30f

        if (celebrating) {
            val starColor = Color(0xFFFFC107)
            star(Offset(center.x - unit * 0.42f, center.y - unit * 0.30f), unit * 0.07f, starColor)
            star(Offset(center.x + unit * 0.42f, center.y - unit * 0.22f), unit * 0.06f, starColor)
            star(Offset(center.x + unit * 0.30f, center.y - unit * 0.42f), unit * 0.05f, starColor)
            star(Offset(center.x - unit * 0.30f, center.y - unit * 0.44f), unit * 0.05f, Color(0xFFFF8A65))
        }

        if (guide == Guide.GIRL) {
            drawCircle(hairColor, radius = unit * 0.11f, center = Offset(center.x - bodyRadius * 0.95f, center.y - bodyRadius * 0.55f))
            drawCircle(hairColor, radius = unit * 0.11f, center = Offset(center.x + bodyRadius * 0.95f, center.y - bodyRadius * 0.55f))
        }

        drawCircle(bodyColor, radius = bodyRadius, center = center)
        drawCircle(
            Color.White.copy(alpha = 0.85f),
            radius = bodyRadius * 0.62f,
            center = Offset(center.x, center.y + bodyRadius * 0.35f),
        )

        val hairPath = Path().apply {
            moveTo(center.x - bodyRadius * 0.85f, center.y - bodyRadius * 0.45f)
            quadraticBezierTo(
                center.x, center.y - bodyRadius * 1.45f,
                center.x + bodyRadius * 0.85f, center.y - bodyRadius * 0.45f,
            )
            quadraticBezierTo(
                center.x, center.y - bodyRadius * 0.95f,
                center.x - bodyRadius * 0.85f, center.y - bodyRadius * 0.45f,
            )
            close()
        }
        drawPath(hairPath, hairColor)

        val eyeY = center.y - bodyRadius * 0.05f
        val eyeRadius = unit * 0.035f
        listOf(-1f, 1f).forEach { side ->
            drawOval(
                color = Color(0xFF263238),
                topLeft = Offset(center.x + side * bodyRadius * 0.38f - eyeRadius, eyeY - eyeRadius * blink),
                size = androidx.compose.ui.geometry.Size(eyeRadius * 2, eyeRadius * 2 * blink),
            )
        }

        drawCircle(
            Color(0xFFFF8A80).copy(alpha = 0.6f),
            radius = unit * 0.035f,
            center = Offset(center.x - bodyRadius * 0.62f, eyeY + bodyRadius * 0.28f),
        )
        drawCircle(
            Color(0xFFFF8A80).copy(alpha = 0.6f),
            radius = unit * 0.035f,
            center = Offset(center.x + bodyRadius * 0.62f, eyeY + bodyRadius * 0.28f),
        )

        val smile = Path().apply {
            moveTo(center.x - bodyRadius * 0.25f, center.y + bodyRadius * 0.22f)
            quadraticBezierTo(
                center.x, center.y + bodyRadius * 0.55f,
                center.x + bodyRadius * 0.25f, center.y + bodyRadius * 0.22f,
            )
        }
        drawPath(smile, Color(0xFF263238), style = androidx.compose.ui.graphics.drawscope.Stroke(width = unit * 0.012f))

        rotate(degrees = wave, pivot = Offset(center.x + bodyRadius * 0.8f, center.y)) {
            drawCircle(
                bodyColor,
                radius = unit * 0.09f,
                center = Offset(center.x + bodyRadius * 1.25f, center.y - bodyRadius * 0.35f),
            )
        }
    }
}
