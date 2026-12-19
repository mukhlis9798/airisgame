package com.pocketdev.airisgame.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.pocketdev.airisgame.ui.theme.CandyGradient
import com.pocketdev.airisgame.ui.theme.MagicPurpleGradient
import com.pocketdev.airisgame.ui.theme.MeadowGradient
import com.pocketdev.airisgame.ui.theme.NightStageGradient
import com.pocketdev.airisgame.ui.theme.OceanGradient
import com.pocketdev.airisgame.ui.theme.SkyGradient
import com.pocketdev.airisgame.ui.theme.SunsetGradient
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class WorldTheme {
    SUNNY_PARK,   // Home, Numbers, ABC
    MEADOW,       // Animals
    ROAD_SKY,     // Vehicles, Balloons
    CANDY_CRAFT,  // Tracing, Color Snap, Surprise Eggs
    SUNSET_PLAY,  // Hijaiyah, Shapes
    MAGIC_STAGE,  // Xylophone, Stickers
    NIGHT_SKY     // Bedtime
}

/**
 * Playful animated world backdrop with drifting fluffy clouds, smiling warm sun glow,
 * gentle twinkling stars, and soft rolling hills. Keeps the app feeling alive & joyful!
 */
@Composable
fun HappyWorldBackdrop(
    theme: WorldTheme,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val brush: Brush = when (theme) {
        WorldTheme.SUNNY_PARK -> SkyGradient
        WorldTheme.MEADOW -> MeadowGradient
        WorldTheme.ROAD_SKY -> OceanGradient
        WorldTheme.CANDY_CRAFT -> CandyGradient
        WorldTheme.SUNSET_PLAY -> SunsetGradient
        WorldTheme.MAGIC_STAGE -> MagicPurpleGradient
        WorldTheme.NIGHT_SKY -> NightStageGradient
    }

    val infiniteTransition = rememberInfiniteTransition()
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val hillBackColor = when (theme) {
        WorldTheme.SUNNY_PARK -> Color(0xFFB2F2BB).copy(alpha = 0.55f)
        WorldTheme.MEADOW -> Color(0xFF69DB7C).copy(alpha = 0.45f)
        WorldTheme.ROAD_SKY -> Color(0xFF74C0FC).copy(alpha = 0.35f)
        WorldTheme.CANDY_CRAFT -> Color(0xFFFFB3C6).copy(alpha = 0.40f)
        WorldTheme.SUNSET_PLAY -> Color(0xFFFFD8A8).copy(alpha = 0.45f)
        WorldTheme.MAGIC_STAGE -> Color(0xFFB197FC).copy(alpha = 0.35f)
        WorldTheme.NIGHT_SKY -> Color(0xFF1F2248).copy(alpha = 0.5f)
    }

    val hillFrontColor = when (theme) {
        WorldTheme.SUNNY_PARK -> Color(0xFF8CE99A).copy(alpha = 0.45f)
        WorldTheme.MEADOW -> Color(0xFF51CF66).copy(alpha = 0.45f)
        WorldTheme.ROAD_SKY -> Color(0xFF99E9F2).copy(alpha = 0.40f)
        WorldTheme.CANDY_CRAFT -> Color(0xFFFFCCD5).copy(alpha = 0.45f)
        WorldTheme.SUNSET_PLAY -> Color(0xFFFFEC99).copy(alpha = 0.45f)
        WorldTheme.MAGIC_STAGE -> Color(0xFFD0BFFF).copy(alpha = 0.35f)
        WorldTheme.NIGHT_SKY -> Color(0xFF181A38).copy(alpha = 0.6f)
    }

    val isDark = theme == WorldTheme.NIGHT_SKY

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(brush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft glowing sun halo in top-right (or subtle glow for night)
            if (!isDark) {
                val sunCenter = Offset(w * 0.88f, h * 0.11f)
                drawCircle(
                    color = Color(0xFFFFF3BF).copy(alpha = 0.45f),
                    radius = w * 0.24f,
                    center = sunCenter
                )
                drawCircle(
                    color = Color(0xFFFFEC99).copy(alpha = 0.55f),
                    radius = w * 0.14f,
                    center = sunCenter
                )
            }

            // Drifting fluffy clouds
            if (!isDark) {
                val c1x = ((cloudDrift * (w + w * 0.5f)) - w * 0.25f)
                val c2x = (((cloudDrift + 0.52f) % 1f) * (w + w * 0.5f) - w * 0.25f)
                val c3x = (((cloudDrift + 0.22f) % 1f) * (w + w * 0.4f) - w * 0.2f)
                drawFluffyCloud(Offset(c1x, h * 0.13f), w * 0.11f, Color.White.copy(alpha = 0.68f))
                drawFluffyCloud(Offset(c2x, h * 0.22f), w * 0.09f, Color.White.copy(alpha = 0.52f))
                drawFluffyCloud(Offset(c3x, h * 0.07f), w * 0.07f, Color.White.copy(alpha = 0.45f))
            }

            // Gentle twinkling sparkles / dots
            val sparkleColor = if (isDark) Color(0xFFFFF3BF) else Color.White
            val stars = listOf(
                Triple(0.12f, 0.16f, 7f),
                Triple(0.28f, 0.09f, 5f),
                Triple(0.72f, 0.19f, 6f),
                Triple(0.90f, 0.30f, 5.5f),
                Triple(0.08f, 0.42f, 4.5f),
                Triple(0.84f, 0.52f, 5f)
            )
            stars.forEachIndexed { idx, (fx, fy, r) ->
                val phase = if (idx % 2 == 0) twinkle else (1.35f - twinkle).coerceIn(0.3f, 1f)
                drawSparkle(
                    center = Offset(w * fx, h * fy),
                    radius = r * density * (0.75f + phase * 0.35f),
                    color = sparkleColor.copy(alpha = (if (isDark) 0.85f else 0.65f) * phase)
                )
            }

            // Soft rolling back hill
            val backHill = Path().apply {
                moveTo(0f, h * 0.88f)
                cubicTo(w * 0.25f, h * 0.80f, w * 0.60f, h * 0.92f, w, h * 0.83f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(backHill, color = hillBackColor)

            // Soft rolling front hill
            val frontHill = Path().apply {
                moveTo(0f, h * 0.92f)
                cubicTo(w * 0.35f, h * 0.87f, w * 0.70f, h * 0.95f, w, h * 0.89f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(frontHill, color = hillFrontColor)
        }

        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFluffyCloud(
    center: Offset,
    radius: Float,
    color: Color
) {
    drawCircle(color = color, radius = radius * 0.72f, center = Offset(center.x - radius * 0.62f, center.y + radius * 0.12f))
    drawCircle(color = color, radius = radius * 0.95f, center = Offset(center.x, center.y - radius * 0.1f))
    drawCircle(color = color, radius = radius * 0.68f, center = Offset(center.x + radius * 0.66f, center.y + radius * 0.14f))
    drawOval(
        color = color,
        topLeft = Offset(center.x - radius * 1.15f, center.y - radius * 0.05f),
        size = Size(radius * 2.3f, radius * 0.9f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path()
    val pts = 4
    val inner = radius * 0.32f
    val step = (PI / pts).toFloat()
    var angle = -PI.toFloat() / 2f
    path.moveTo(center.x + radius * cos(angle), center.y + radius * sin(angle))
    for (i in 0 until pts) {
        angle += step
        path.lineTo(center.x + inner * cos(angle), center.y + inner * sin(angle))
        angle += step
        path.lineTo(center.x + radius * cos(angle), center.y + radius * sin(angle))
    }
    path.close()
    drawPath(path, color = color)
}
