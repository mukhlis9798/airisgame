package com.pocketdev.airisgame.ui.screens

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.ui.components.AppIconButton
import com.pocketdev.airisgame.ui.components.ConfettiOverlay
import com.pocketdev.airisgame.ui.components.HappyWorldBackdrop
import com.pocketdev.airisgame.ui.components.ToddlerAppHeader
import com.pocketdev.airisgame.ui.components.WorldTheme
import com.pocketdev.airisgame.ui.components.rememberConfettiState
import com.pocketdev.airisgame.ui.theme.BubblePink
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.FreshTeal
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.MintFresh
import com.pocketdev.airisgame.ui.theme.RainbowPalette
import com.pocketdev.airisgame.ui.theme.SkyVibrant
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import com.pocketdev.airisgame.ui.theme.WarmOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class DrawPaper(val labelEn: String, val labelBm: String, val color: Color) {
    PAPER("Paper", "Kertas", Color(0xFFFFFCF5)),
    CHALK("Chalk", "Papan", Color(0xFF2B4C65)),
    NIGHT("Neon", "Neon", Color(0xFF1E2242))
}

@Composable
fun DrawingScreen(onBack: () -> Unit) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val confettiState = rememberConfettiState()
    val config = LocalConfiguration.current
    val isLandscape = config.screenWidthDp > config.screenHeightDp

    var selectedColor by remember { mutableStateOf(CandyCoral) }
    var isRainbowMode by remember { mutableStateOf(true) }
    var isGlowMode by remember { mutableStateOf(false) }
    var colorIndex by remember { mutableStateOf(0) }
    var brushRadius by remember { mutableStateOf(16f) }
    var activeTool by remember { mutableStateOf("brush") } // brush, eraser, star, heart, flower, smile
    var paperMode by remember { mutableStateOf(DrawPaper.PAPER) }

    // Off-screen cached bitmap & canvas for smooth 60/120fps painting
    var offscreenBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var offscreenCanvas by remember { mutableStateOf<android.graphics.Canvas?>(null) }
    var drawRevision by remember { mutableStateOf(0) }
    val undoStack = remember { mutableStateListOf<Bitmap>() }

    fun pushUndoSnapshot() {
        val current = offscreenBitmap ?: return
        if (current.isRecycled) return
        try {
            val copy = current.copy(Bitmap.Config.ARGB_8888, false)
            undoStack.add(copy)
            while (undoStack.size > 10) {
                val oldest = undoStack.removeAt(0)
                if (!oldest.isRecycled) oldest.recycle()
            }
        } catch (_: Exception) {}
    }

    fun performUndo() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeAt(undoStack.lastIndex)
        val cv = offscreenCanvas
        if (cv != null && !prev.isRecycled) {
            cv.drawColor(android.graphics.Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            cv.drawBitmap(prev, 0f, 0f, null)
            prev.recycle()
            drawRevision++
            SoundEngine.playPop()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            undoStack.forEach { if (!it.isRecycled) it.recycle() }
            undoStack.clear()
            offscreenBitmap?.recycle()
            offscreenBitmap = null
            offscreenCanvas = null
        }
    }

    val swatches = listOf(
        Pair("Rainbow", Color.Transparent),
        Pair("Red", CandyCoral),
        Pair("Orange", WarmOrange),
        Pair("Yellow", SunnyYellow),
        Pair("Green", MintFresh),
        Pair("Blue", SkyVibrant),
        Pair("Purple", MagicLavender),
        Pair("Pink", BubblePink)
    )

    HappyWorldBackdrop(theme = WorldTheme.CANDY_CRAFT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Crisp, ALWAYS-visible 2-row header sitting over the bright cheerful backdrop
            ToddlerAppHeader(
                title = LanguageManager.drawingTitle(),
                subtitle = LanguageManager.drawingSubtitle(),
                onBack = onBack,
                actionSlot = {
                    // Undo Button
                    AppIconButton(
                        icon = Icons.Rounded.ArrowBack,
                        contentDescription = "Undo",
                        size = 40.dp,
                        iconSize = 20.dp,
                        containerColor = if (undoStack.isNotEmpty()) Color.White else Color.White.copy(alpha = 0.55f),
                        iconColor = if (undoStack.isNotEmpty()) TextDark else TextDark.copy(alpha = 0.35f),
                        playSound = false,
                        onClick = { performUndo() }
                    )
                    // Clear Button
                    AppIconButton(
                        icon = Icons.Rounded.Delete,
                        contentDescription = LanguageManager.clear(),
                        size = 40.dp,
                        iconSize = 20.dp,
                        iconColor = CandyCoral,
                        playSound = false,
                        onClick = {
                            pushUndoSnapshot()
                            SoundEngine.playPop()
                            SpeechEngine.speak(
                                if (LanguageManager.isMalay()) "Kanvas bersih!" else "Clean canvas!"
                            )
                            offscreenBitmap?.eraseColor(android.graphics.Color.TRANSPARENT)
                            drawRevision++
                        }
                    )
                }
            )

            val tools = listOf(
                "brush" to (if (LanguageManager.isMalay()) "Berus" else "Brush"),
                "glow" to (if (LanguageManager.isMalay()) "Cahaya" else "Glow"),
                "eraser" to (if (LanguageManager.isMalay()) "Pemadam" else "Eraser"),
                "star" to (if (LanguageManager.isMalay()) "★ Bintang" else "★ Star"),
                "heart" to (if (LanguageManager.isMalay()) "♥ Hati" else "♥ Heart"),
                "flower" to (if (LanguageManager.isMalay()) "✿ Bunga" else "✿ Flower"),
                "smile" to (if (LanguageManager.isMalay()) "☺ Senyum" else "☺ Smile")
            )

            val toolChip: @Composable (Pair<String, String>, Boolean) -> Unit = { (id, label), fullW ->
                val isSelected = if (id == "glow") (activeTool == "brush" && isGlowMode)
                else if (id == "brush") (activeTool == "brush" && !isGlowMode)
                else activeTool == id
                val activeBg = when (id) {
                    "glow" -> MagicLavender
                    "eraser" -> FreshTeal
                    "brush" -> SkyVibrant
                    else -> BubblePink
                }
                Box(
                    modifier = (if (fullW) Modifier.fillMaxWidth() else Modifier)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSelected) activeBg else Color(0xFFF1F5F9))
                        .clickable {
                            SoundEngine.playPop()
                            when (id) {
                                "brush" -> {
                                    activeTool = "brush"
                                    isGlowMode = false
                                }
                                "glow" -> {
                                    activeTool = "brush"
                                    isGlowMode = true
                                }
                                else -> activeTool = id
                            }
                        }
                        .padding(horizontal = 11.dp, vertical = 6.dp),
                    contentAlignment = if (fullW) Alignment.CenterStart else Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else TextDark
                    )
                }
            }

            val sizeDotsRow: @Composable () -> Unit = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(9f to 9.dp, 16f to 15.dp, 26f to 21.dp).forEach { (r, dotDp) ->
                        val isSelected = brushRadius == r
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) SunnyYellow else Color(0xFFF1F5F9))
                                .clickable {
                                    SoundEngine.playSparkle()
                                    brushRadius = r
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(dotDp)
                                    .clip(CircleShape)
                                    .background(if (isRainbowMode) CandyCoral else selectedColor)
                            )
                        }
                    }
                }
            }

            val swatchCircle: @Composable (Pair<String, Color>) -> Unit = { (name, color) ->
                val isRainbow = name == "Rainbow"
                val isSelected = if (isRainbow) isRainbowMode else (!isRainbowMode && selectedColor == color)
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 36.dp else 30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRainbow) Brush.sweepGradient(RainbowPalette)
                            else SolidColor(color)
                        )
                        .border(
                            width = if (isSelected) 3.dp else 1.5.dp,
                            color = if (isSelected) TextDark else Color(0xFFE2E8F0),
                            shape = CircleShape
                        )
                        .clickable {
                            SoundEngine.playSparkle()
                            if (activeTool == "eraser") activeTool = "brush"
                            if (isRainbow) isRainbowMode = true
                            else {
                                isRainbowMode = false
                                selectedColor = color
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isRainbow) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f))
                        )
                    }
                }
            }

            val paperPill: @Composable (DrawPaper, Boolean) -> Unit = { paper, fullW ->
                val isSelected = paperMode == paper
                val label = if (LanguageManager.isMalay()) paper.labelBm else paper.labelEn
                Row(
                    modifier = (if (fullW) Modifier.fillMaxWidth() else Modifier)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) TextDark else Color.White.copy(alpha = 0.92f))
                        .border(1.5.dp, if (isSelected) Color.White else Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                        .clickable {
                            SoundEngine.playPop()
                            paperMode = paper
                            if (paper == DrawPaper.NIGHT) isGlowMode = true
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(paper.color)
                            .border(1.dp, Color(0xFF94A3B8), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else TextDark
                    )
                }
            }

            val artBoard: @Composable (Modifier) -> Unit = { boardMod ->
            // Framed Rounded Art-Board Canvas
            BoxWithConstraints(
                modifier = boardMod
                    .clip(RoundedCornerShape(28.dp))
                    .background(paperMode.color)
                    .border(3.dp, Color.White, RoundedCornerShape(28.dp))
            ) {
                val widthPx = with(density) { maxWidth.toPx() }.toInt().coerceAtLeast(1)
                val heightPx = with(density) { maxHeight.toPx() }.toInt().coerceAtLeast(1)

                if (offscreenBitmap == null || offscreenBitmap?.width != widthPx || offscreenBitmap?.height != heightPx) {
                    val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
                    val cv = android.graphics.Canvas(bmp)
                    offscreenBitmap?.let { old ->
                        if (!old.isRecycled) {
                            cv.drawBitmap(old, 0f, 0f, null)
                            old.recycle()
                        }
                    }
                    offscreenBitmap = bmp
                    offscreenCanvas = cv
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(isRainbowMode, selectedColor, brushRadius, activeTool, isGlowMode) {
                            awaitPointerEventScope {
                                while (true) {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val activePointerId = down.id
                                    var lastPoint = down.position

                                    pushUndoSnapshot()

                                    val colorToUse = if (isRainbowMode) {
                                        RainbowPalette[colorIndex % RainbowPalette.size].also { colorIndex++ }
                                    } else {
                                        selectedColor
                                    }

                                    // Stamps drop instantly with cute pop & confetti!
                                    if (activeTool != "brush" && activeTool != "eraser") {
                                        SoundEngine.playPop()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        offscreenCanvas?.let { cv ->
                                            drawStampOnCanvas(
                                                cv,
                                                activeTool,
                                                down.position.x,
                                                down.position.y,
                                                brushRadius * 2.5f,
                                                colorToUse.toArgb()
                                            )
                                        }
                                        confettiState.spawn(down.position.x + 24f, down.position.y + 180f, 10)
                                        drawRevision++
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val activeChange = event.changes.firstOrNull { it.id == activePointerId }
                                            if (activeChange == null || !activeChange.pressed) break
                                        }
                                        continue
                                    }

                                    val isEraser = activeTool == "eraser"
                                    if (!isEraser) SoundEngine.playSparkle()

                                    val drawPaint = Paint().apply {
                                        isAntiAlias = true
                                        strokeCap = Paint.Cap.ROUND
                                        strokeJoin = Paint.Join.ROUND
                                        if (isEraser) {
                                            xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
                                            color = android.graphics.Color.TRANSPARENT
                                        } else {
                                            color = colorToUse.toArgb()
                                            if (isGlowMode) {
                                                maskFilter = BlurMaskFilter(brushRadius * 0.9f, BlurMaskFilter.Blur.SOLID)
                                            }
                                        }
                                    }

                                    offscreenCanvas?.let { cv ->
                                        drawPaint.style = Paint.Style.FILL
                                        cv.drawCircle(down.position.x, down.position.y, brushRadius * (if (isEraser) 1.5f else 1f), drawPaint)
                                    }
                                    drawRevision++

                                    var strokePoints = 0
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val activeChange = event.changes.firstOrNull { it.id == activePointerId }
                                        if (activeChange == null || !activeChange.pressed) break
                                        if (activeChange.positionChanged()) {
                                            val currentPos = activeChange.position
                                            val strokeCol = if (!isEraser && isRainbowMode && strokePoints % 6 == 0) {
                                                RainbowPalette[colorIndex % RainbowPalette.size].also { colorIndex++ }
                                            } else {
                                                colorToUse
                                            }
                                            offscreenCanvas?.let { cv ->
                                                drawPaint.style = Paint.Style.STROKE
                                                drawPaint.strokeWidth = brushRadius * (if (isEraser) 3.0f else 2.0f)
                                                if (!isEraser) drawPaint.color = strokeCol.toArgb()
                                                cv.drawLine(lastPoint.x, lastPoint.y, currentPos.x, currentPos.y, drawPaint)
                                            }
                                            lastPoint = currentPos
                                            activeChange.consume()
                                            strokePoints++
                                            if (!isEraser && strokePoints % 14 == 0) {
                                                SoundEngine.playSparkle()
                                            }
                                            drawRevision++
                                        }
                                    }
                                }
                            }
                        }
                ) {
                    @Suppress("UNUSED_VARIABLE")
                    val rev = drawRevision
                    drawIntoCanvas { canvas ->
                        offscreenBitmap?.let { bmp ->
                            if (!bmp.isRecycled) {
                                canvas.nativeCanvas.drawBitmap(bmp, 0f, 0f, null)
                            }
                        }
                    }
                }
            }
            }

            if (isLandscape) {
                // 3-Column Procreate-Kids Art Studio in Landscape!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // LEFT RAIL: Tools, Size Dots, Paper Switcher
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.95f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            items(tools) { pair -> toolChip(pair, true) }
                            item {
                                Spacer(modifier = Modifier.height(4.dp))
                                sizeDotsRow()
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            items(DrawPaper.values().toList()) { paper -> paperPill(paper, true) }
                        }
                    }

                    // CENTER: HUGE Full-Height Art-Board Canvas
                    artBoard(Modifier.weight(1f).fillMaxSize())

                    // RIGHT RAIL: Vertical Color Palette
                    LazyColumn(
                        modifier = Modifier
                            .width(56.dp)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.95f))
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterVertically)
                    ) {
                        items(swatches) { pair -> swatchCircle(pair) }
                    }
                }
            } else {
                // Portrait layout: Paper strip + Art-Board + Bottom Art Dock
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DrawPaper.values().forEach { paper -> paperPill(paper, false) }
                }
                artBoard(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White.copy(alpha = 0.96f))
                        .border(2.dp, Color.White, RoundedCornerShape(28.dp))
                        .padding(vertical = 10.dp, horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(tools) { pair -> toolChip(pair, false) }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        sizeDotsRow()
                        Spacer(modifier = Modifier.width(6.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(swatches) { pair -> swatchCircle(pair) }
                        }
                    }
                }
            }
        }

        ConfettiOverlay(state = confettiState)
    }
}

private fun drawStampOnCanvas(
    canvas: android.graphics.Canvas,
    tool: String,
    cx: Float,
    cy: Float,
    radius: Float,
    colorArgb: Int
) {
    val paint = Paint().apply {
        isAntiAlias = true
        color = colorArgb
        style = Paint.Style.FILL
    }
    when (tool) {
        "star" -> {
            val path = android.graphics.Path()
            val pts = 5
            val inner = radius * 0.45f
            val step = PI / pts
            var angle = -PI / 2.0
            path.moveTo((cx + radius * cos(angle)).toFloat(), (cy + radius * sin(angle)).toFloat())
            for (i in 0 until pts) {
                angle += step
                path.lineTo((cx + inner * cos(angle)).toFloat(), (cy + inner * sin(angle)).toFloat())
                angle += step
                path.lineTo((cx + radius * cos(angle)).toFloat(), (cy + radius * sin(angle)).toFloat())
            }
            path.close()
            canvas.drawPath(path, paint)
        }
        "heart" -> {
            val path = android.graphics.Path().apply {
                moveTo(cx, cy + radius * 0.72f)
                cubicTo(cx - radius * 1.3f, cy - radius * 0.1f, cx - radius * 0.7f, cy - radius * 1.05f, cx, cy - radius * 0.3f)
                cubicTo(cx + radius * 0.7f, cy - radius * 1.05f, cx + radius * 1.3f, cy - radius * 0.1f, cx, cy + radius * 0.72f)
                close()
            }
            canvas.drawPath(path, paint)
        }
        "flower" -> {
            val petalR = radius * 0.42f
            val dist = radius * 0.56f
            for (i in 0 until 5) {
                val a = Math.toRadians((i * 72 - 90).toDouble())
                canvas.drawCircle(
                    (cx + cos(a) * dist).toFloat(),
                    (cy + sin(a) * dist).toFloat(),
                    petalR,
                    paint
                )
            }
            paint.color = android.graphics.Color.rgb(255, 212, 59)
            canvas.drawCircle(cx, cy, radius * 0.32f, paint)
        }
        "smile" -> {
            paint.color = android.graphics.Color.rgb(255, 212, 59)
            canvas.drawCircle(cx, cy, radius * 0.92f, paint)
            val dark = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.rgb(31, 45, 61)
                style = Paint.Style.FILL
            }
            canvas.drawCircle(cx - radius * 0.32f, cy - radius * 0.22f, radius * 0.12f, dark)
            canvas.drawCircle(cx + radius * 0.32f, cy - radius * 0.22f, radius * 0.12f, dark)
            val smilePath = android.graphics.Path().apply {
                moveTo(cx - radius * 0.42f, cy + radius * 0.15f)
                quadTo(cx, cy + radius * 0.62f, cx + radius * 0.42f, cy + radius * 0.15f)
            }
            dark.style = Paint.Style.STROKE
            dark.strokeWidth = radius * 0.12f
            dark.strokeCap = Paint.Cap.ROUND
            canvas.drawPath(smilePath, dark)
        }
    }
}
