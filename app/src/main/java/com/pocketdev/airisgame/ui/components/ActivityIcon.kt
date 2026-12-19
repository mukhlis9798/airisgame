package com.pocketdev.airisgame.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pocketdev.airisgame.ui.screens.GameDestination
import com.pocketdev.airisgame.ui.theme.BubblePink
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.DeepIndigo
import com.pocketdev.airisgame.ui.theme.FreshTeal
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.MintFresh
import com.pocketdev.airisgame.ui.theme.SkyVibrant
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import com.pocketdev.airisgame.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cohesive, playful, custom cartoon vector icons for every Home activity tile.
 * Replaces mismatched stock photos and tiny plain text placeholders!
 */
@Composable
fun ActivityVectorIcon(
    destination: GameDestination,
    modifier: Modifier = Modifier,
    iconSize: Dp = 62.dp
) {
    Canvas(modifier = modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        when (destination) {
            GameDestination.ABC -> drawAbcBlocks(w, h)
            GameDestination.NUMBERS -> draw123Blocks(w, h)
            GameDestination.HIJAIYAH -> drawMoonAndStar(w, h)
            GameDestination.ABC_DOTS -> drawTraceAbc(w, h)
            GameDestination.THINGS_DOTS -> drawCuteCake(w, h)
            GameDestination.ANIMALS -> drawCuteCat(w, h)
            GameDestination.TRANSPORTATION -> drawCuteCar(w, h)
            GameDestination.XYLOPHONE -> drawXylophone(w, h)
            GameDestination.COLOR_MATCH -> drawPaintPalette(w, h)
            GameDestination.SHAPES -> drawShapesTrio(w, h)
            GameDestination.BALLOONS -> drawBalloons(w, h)
            GameDestination.PEEKABOO -> drawSurpriseEgg(w, h)
            GameDestination.DRAWING -> drawMagicCrayon(w, h)
            else -> drawStarIcon(Offset(w / 2f, h / 2f), w * 0.35f, SunnyYellow)
        }
    }
}

private fun DrawScope.drawCenteredLabel(
    text: String,
    cx: Float,
    cy: Float,
    textSizePx: Float,
    colorArgb: Int
) {
    drawContext.canvas.nativeCanvas.drawText(
        text,
        cx,
        cy + textSizePx * 0.35f,
        Paint().apply {
            isAntiAlias = true
            color = colorArgb
            textSize = textSizePx
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    )
}

private fun DrawScope.drawAbcBlocks(w: Float, h: Float) {
    // Back green C block
    rotate(-8f, Offset(w * 0.68f, h * 0.35f)) {
        drawRoundRect(
            color = MintFresh,
            topLeft = Offset(w * 0.48f, h * 0.14f),
            size = Size(w * 0.38f, h * 0.38f),
            cornerRadius = CornerRadius(w * 0.08f)
        )
        drawCenteredLabel("B", w * 0.67f, h * 0.33f, w * 0.24f, android.graphics.Color.WHITE)
    }
    // Front coral A block
    rotate(7f, Offset(w * 0.34f, h * 0.56f)) {
        drawRoundRect(
            color = CandyCoral,
            topLeft = Offset(w * 0.12f, h * 0.32f),
            size = Size(w * 0.46f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.09f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(w * 0.16f, h * 0.36f),
            size = Size(w * 0.38f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawCenteredLabel("A", w * 0.35f, h * 0.56f, w * 0.30f, android.graphics.Color.WHITE)
    }
    // Small yellow C block bottom-right
    rotate(-4f, Offset(w * 0.72f, h * 0.70f)) {
        drawRoundRect(
            color = SunnyYellow,
            topLeft = Offset(w * 0.54f, h * 0.52f),
            size = Size(w * 0.34f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.07f)
        )
        drawCenteredLabel("C", w * 0.71f, h * 0.69f, w * 0.22f, android.graphics.Color.rgb(31, 45, 61))
    }
}

private fun DrawScope.draw123Blocks(w: Float, h: Float) {
    // 1 (Coral circle top-left)
    drawCircle(color = CandyCoral, radius = w * 0.22f, center = Offset(w * 0.30f, h * 0.34f))
    drawCenteredLabel("1", w * 0.30f, h * 0.34f, w * 0.27f, android.graphics.Color.WHITE)
    // 2 (Yellow circle top-right)
    drawCircle(color = SunnyYellow, radius = w * 0.22f, center = Offset(w * 0.70f, h * 0.38f))
    drawCenteredLabel("2", w * 0.70f, h * 0.38f, w * 0.27f, android.graphics.Color.rgb(31, 45, 61))
    // 3 (SkyVibrant big circle bottom-center)
    drawCircle(color = SkyVibrant, radius = w * 0.25f, center = Offset(w * 0.48f, h * 0.71f))
    drawCircle(color = Color.White.copy(alpha = 0.25f), radius = w * 0.08f, center = Offset(w * 0.39f, h * 0.60f))
    drawCenteredLabel("3", w * 0.48f, h * 0.71f, w * 0.30f, android.graphics.Color.WHITE)
}

private fun DrawScope.drawMoonAndStar(w: Float, h: Float) {
    // Crescent moon
    drawCircle(color = SunnyYellow, radius = w * 0.34f, center = Offset(w * 0.45f, h * 0.52f))
    drawCircle(color = Color.White, radius = w * 0.28f, center = Offset(w * 0.58f, h * 0.45f))
    // Little twinkling star
    drawStarIcon(Offset(w * 0.66f, h * 0.34f), w * 0.16f, WarmOrange)
    drawCircle(color = BubblePink, radius = w * 0.05f, center = Offset(w * 0.76f, h * 0.62f))
    drawCircle(color = SkyVibrant, radius = w * 0.04f, center = Offset(w * 0.24f, h * 0.26f))
}

private fun DrawScope.drawTraceAbc(w: Float, h: Float) {
    // Dotted letter A
    val aPath = Path().apply {
        moveTo(w * 0.20f, h * 0.78f)
        lineTo(w * 0.44f, h * 0.20f)
        lineTo(w * 0.68f, h * 0.78f)
        moveTo(w * 0.29f, h * 0.58f)
        lineTo(w * 0.59f, h * 0.58f)
    }
    drawPath(
        path = aPath,
        color = DeepIndigo,
        style = Stroke(
            width = w * 0.085f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.07f, w * 0.06f), 0f)
        )
    )
    // Cute tilted yellow pencil
    rotate(32f, Offset(w * 0.72f, h * 0.42f)) {
        drawRoundRect(
            color = SunnyYellow,
            topLeft = Offset(w * 0.66f, h * 0.14f),
            size = Size(w * 0.16f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        drawRoundRect(
            color = BubblePink,
            topLeft = Offset(w * 0.66f, h * 0.10f),
            size = Size(w * 0.16f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.04f)
        )
        val tip = Path().apply {
            moveTo(w * 0.66f, h * 0.60f)
            lineTo(w * 0.82f, h * 0.60f)
            lineTo(w * 0.74f, h * 0.74f)
            close()
        }
        drawPath(tip, color = Color(0xFFFFD8A8))
        drawCircle(color = TextDark, radius = w * 0.03f, center = Offset(w * 0.74f, h * 0.71f))
    }
}

private fun DrawScope.drawCuteCake(w: Float, h: Float) {
    // Bottom tier
    drawRoundRect(
        color = BubblePink,
        topLeft = Offset(w * 0.14f, h * 0.56f),
        size = Size(w * 0.72f, h * 0.28f),
        cornerRadius = CornerRadius(w * 0.08f)
    )
    // Cream icing drip
    drawRoundRect(
        color = Color(0xFFFFF0F6),
        topLeft = Offset(w * 0.14f, h * 0.52f),
        size = Size(w * 0.72f, h * 0.12f),
        cornerRadius = CornerRadius(w * 0.06f)
    )
    // Top tier
    drawRoundRect(
        color = SunnyYellow,
        topLeft = Offset(w * 0.26f, h * 0.34f),
        size = Size(w * 0.48f, h * 0.22f),
        cornerRadius = CornerRadius(w * 0.07f)
    )
    // Candle
    drawRoundRect(
        color = SkyVibrant,
        topLeft = Offset(w * 0.45f, h * 0.18f),
        size = Size(w * 0.10f, h * 0.18f),
        cornerRadius = CornerRadius(w * 0.03f)
    )
    // Glowing flame
    drawOval(
        color = WarmOrange,
        topLeft = Offset(w * 0.44f, h * 0.06f),
        size = Size(w * 0.12f, h * 0.14f)
    )
    // Little sprinkles
    drawCircle(color = CandyCoral, radius = w * 0.035f, center = Offset(w * 0.28f, h * 0.70f))
    drawCircle(color = SunnyYellow, radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.74f))
    drawCircle(color = MintFresh, radius = w * 0.035f, center = Offset(w * 0.70f, h * 0.69f))
}

private fun DrawScope.drawCuteCat(w: Float, h: Float) {
    // Ears
    val leftEar = Path().apply {
        moveTo(w * 0.20f, h * 0.46f)
        lineTo(w * 0.24f, h * 0.15f)
        lineTo(w * 0.44f, h * 0.32f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(w * 0.80f, h * 0.46f)
        lineTo(w * 0.76f, h * 0.15f)
        lineTo(w * 0.56f, h * 0.32f)
        close()
    }
    drawPath(leftEar, color = WarmOrange)
    drawPath(rightEar, color = WarmOrange)
    // Inner pink ears
    val lInner = Path().apply {
        moveTo(w * 0.25f, h * 0.40f)
        lineTo(w * 0.27f, h * 0.23f)
        lineTo(w * 0.39f, h * 0.33f)
        close()
    }
    val rInner = Path().apply {
        moveTo(w * 0.75f, h * 0.40f)
        lineTo(w * 0.73f, h * 0.23f)
        lineTo(w * 0.61f, h * 0.33f)
        close()
    }
    drawPath(lInner, color = BubblePink)
    drawPath(rInner, color = BubblePink)
    // Face
    drawOval(
        color = WarmOrange,
        topLeft = Offset(w * 0.16f, h * 0.29f),
        size = Size(w * 0.68f, h * 0.56f)
    )
    // Cheeks
    drawCircle(color = Color(0xFFFFD8A8), radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.63f))
    drawCircle(color = Color(0xFFFFD8A8), radius = w * 0.08f, center = Offset(w * 0.70f, h * 0.63f))
    // Eyes
    drawCircle(color = TextDark, radius = w * 0.06f, center = Offset(w * 0.36f, h * 0.51f))
    drawCircle(color = TextDark, radius = w * 0.06f, center = Offset(w * 0.64f, h * 0.51f))
    drawCircle(color = Color.White, radius = w * 0.022f, center = Offset(w * 0.34f, h * 0.49f))
    drawCircle(color = Color.White, radius = w * 0.022f, center = Offset(w * 0.62f, h * 0.49f))
    // Pink nose
    drawOval(
        color = BubblePink,
        topLeft = Offset(w * 0.45f, h * 0.57f),
        size = Size(w * 0.10f, h * 0.07f)
    )
    // Happy smile
    val smile = Path().apply {
        moveTo(w * 0.40f, h * 0.66f)
        quadraticBezierTo(w * 0.45f, h * 0.72f, w * 0.50f, h * 0.65f)
        quadraticBezierTo(w * 0.55f, h * 0.72f, w * 0.60f, h * 0.66f)
    }
    drawPath(smile, color = TextDark, style = Stroke(width = w * 0.032f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCuteCar(w: Float, h: Float) {
    // Car cabin top
    drawRoundRect(
        color = CandyCoral,
        topLeft = Offset(w * 0.24f, h * 0.26f),
        size = Size(w * 0.50f, h * 0.30f),
        cornerRadius = CornerRadius(w * 0.12f)
    )
    // Windows
    drawRoundRect(
        color = Color(0xFFB3E5FC),
        topLeft = Offset(w * 0.30f, h * 0.31f),
        size = Size(w * 0.17f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFFB3E5FC),
        topLeft = Offset(w * 0.51f, h * 0.31f),
        size = Size(w * 0.17f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.04f)
    )
    // Main body
    drawRoundRect(
        color = CandyCoral,
        topLeft = Offset(w * 0.10f, h * 0.46f),
        size = Size(w * 0.80f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.11f)
    )
    // Headlight
    drawCircle(color = SunnyYellow, radius = w * 0.055f, center = Offset(w * 0.82f, h * 0.56f))
    // Wheels
    drawCircle(color = TextDark, radius = w * 0.13f, center = Offset(w * 0.29f, h * 0.72f))
    drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.29f, h * 0.72f))
    drawCircle(color = TextDark, radius = w * 0.13f, center = Offset(w * 0.71f, h * 0.72f))
    drawCircle(color = Color.White, radius = w * 0.055f, center = Offset(w * 0.71f, h * 0.72f))
}

private fun DrawScope.drawXylophone(w: Float, h: Float) {
    val colors = listOf(CandyCoral, WarmOrange, SunnyYellow, MintFresh, SkyVibrant)
    val startX = w * 0.12f
    val barW = w * 0.13f
    val gap = w * 0.025f
    colors.forEachIndexed { idx, col ->
        val barH = h * (0.68f - idx * 0.08f)
        val topY = (h - barH) / 2f + h * 0.06f
        val x = startX + idx * (barW + gap)
        drawRoundRect(
            color = col,
            topLeft = Offset(x, topY),
            size = Size(barW, barH),
            cornerRadius = CornerRadius(barW * 0.45f)
        )
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = barW * 0.18f, center = Offset(x + barW / 2f, topY + barH * 0.18f))
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = barW * 0.18f, center = Offset(x + barW / 2f, topY + barH * 0.82f))
    }
    // Cute tilted mallet
    rotate(-28f, Offset(w * 0.70f, h * 0.22f)) {
        drawLine(
            color = TextDark,
            start = Offset(w * 0.44f, h * 0.26f),
            end = Offset(w * 0.78f, h * 0.14f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round
        )
        drawCircle(color = MagicLavender, radius = w * 0.08f, center = Offset(w * 0.44f, h * 0.26f))
    }
}

private fun DrawScope.drawPaintPalette(w: Float, h: Float) {
    // Cream palette
    drawOval(
        color = Color(0xFFFFE8CC),
        topLeft = Offset(w * 0.10f, h * 0.18f),
        size = Size(w * 0.80f, h * 0.64f)
    )
    // Paint blobs
    drawCircle(color = CandyCoral, radius = w * 0.10f, center = Offset(w * 0.30f, h * 0.42f))
    drawCircle(color = SunnyYellow, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.30f))
    drawCircle(color = SkyVibrant, radius = w * 0.10f, center = Offset(w * 0.70f, h * 0.40f))
    drawCircle(color = MintFresh, radius = w * 0.095f, center = Offset(w * 0.68f, h * 0.63f))
    drawCircle(color = MagicLavender, radius = w * 0.09f, center = Offset(w * 0.46f, h * 0.69f))
    // Thumb hole
    drawCircle(color = Color.White, radius = w * 0.075f, center = Offset(w * 0.28f, h * 0.64f))
}

private fun DrawScope.drawShapesTrio(w: Float, h: Float) {
    // Circle
    drawCircle(color = CandyCoral, radius = w * 0.22f, center = Offset(w * 0.31f, h * 0.64f))
    // Square
    rotate(-10f, Offset(w * 0.68f, h * 0.62f)) {
        drawRoundRect(
            color = SkyVibrant,
            topLeft = Offset(w * 0.49f, h * 0.43f),
            size = Size(w * 0.36f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.06f)
        )
    }
    // Star on top
    drawStarIcon(Offset(w * 0.50f, h * 0.31f), w * 0.25f, SunnyYellow)
}

private fun DrawScope.drawBalloons(w: Float, h: Float) {
    // Strings
    val sColor = Color(0xFF94A3B8)
    drawLine(sColor, Offset(w * 0.30f, h * 0.58f), Offset(w * 0.44f, h * 0.88f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    drawLine(sColor, Offset(w * 0.68f, h * 0.54f), Offset(w * 0.52f, h * 0.88f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    drawLine(sColor, Offset(w * 0.50f, h * 0.46f), Offset(w * 0.49f, h * 0.90f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
    // Left Sky Balloon
    drawOval(SkyVibrant, Offset(w * 0.12f, h * 0.24f), Size(w * 0.34f, h * 0.40f))
    drawCircle(Color.White.copy(alpha = 0.4f), w * 0.055f, Offset(w * 0.22f, h * 0.35f))
    // Right Yellow Balloon
    drawOval(SunnyYellow, Offset(w * 0.54f, h * 0.20f), Size(w * 0.34f, h * 0.40f))
    drawCircle(Color.White.copy(alpha = 0.45f), w * 0.055f, Offset(w * 0.64f, h * 0.31f))
    // Front Coral Balloon
    drawOval(CandyCoral, Offset(w * 0.31f, h * 0.10f), Size(w * 0.38f, h * 0.44f))
    drawCircle(Color.White.copy(alpha = 0.4f), w * 0.065f, Offset(w * 0.42f, h * 0.23f))
}

private fun DrawScope.drawSurpriseEgg(w: Float, h: Float) {
    // Bottom pastel egg half
    drawOval(
        color = BubblePink,
        topLeft = Offset(w * 0.20f, h * 0.18f),
        size = Size(w * 0.60f, h * 0.68f)
    )
    // Peeking yellow chick eyes band!
    drawRoundRect(
        color = SunnyYellow,
        topLeft = Offset(w * 0.24f, h * 0.38f),
        size = Size(w * 0.52f, h * 0.24f),
        cornerRadius = CornerRadius(w * 0.08f)
    )
    drawCircle(color = TextDark, radius = w * 0.045f, center = Offset(w * 0.40f, h * 0.48f))
    drawCircle(color = TextDark, radius = w * 0.045f, center = Offset(w * 0.60f, h * 0.48f))
    val beak = Path().apply {
        moveTo(w * 0.45f, h * 0.53f)
        lineTo(w * 0.55f, h * 0.53f)
        lineTo(w * 0.50f, h * 0.60f)
        close()
    }
    drawPath(beak, color = WarmOrange)
    // Zigzag shell crack edge
    val crack = Path().apply {
        moveTo(w * 0.20f, h * 0.44f)
        lineTo(w * 0.34f, h * 0.37f)
        lineTo(w * 0.50f, h * 0.44f)
        lineTo(w * 0.66f, h * 0.37f)
        lineTo(w * 0.80f, h * 0.44f)
    }
    drawPath(crack, color = Color.White, style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Sparkle star above egg
    drawStarIcon(Offset(w * 0.78f, h * 0.19f), w * 0.11f, SunnyYellow)
}

private fun DrawScope.drawMagicCrayon(w: Float, h: Float) {
    // Rainbow swirl line
    val swirl = Path().apply {
        moveTo(w * 0.14f, h * 0.76f)
        cubicTo(w * 0.28f, h * 0.50f, w * 0.42f, h * 0.88f, w * 0.60f, h * 0.66f)
    }
    drawPath(swirl, color = FreshTeal, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
    // Cute tilted crayon
    rotate(34f, Offset(w * 0.54f, h * 0.44f)) {
        drawRoundRect(
            color = MagicLavender,
            topLeft = Offset(w * 0.42f, h * 0.12f),
            size = Size(w * 0.22f, h * 0.52f),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawRoundRect(
            color = SunnyYellow,
            topLeft = Offset(w * 0.42f, h * 0.24f),
            size = Size(w * 0.22f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.02f)
        )
        val tip = Path().apply {
            moveTo(w * 0.42f, h * 0.62f)
            lineTo(w * 0.64f, h * 0.62f)
            lineTo(w * 0.53f, h * 0.80f)
            close()
        }
        drawPath(tip, color = BubblePink)
    }
    drawStarIcon(Offset(w * 0.22f, h * 0.26f), w * 0.12f, SunnyYellow)
    drawStarIcon(Offset(w * 0.80f, h * 0.72f), w * 0.10f, CandyCoral)
}

private fun DrawScope.drawStarIcon(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val pts = 5
    val inner = radius * 0.46f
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
