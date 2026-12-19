package com.pocketdev.airisgame.ui.screens

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.core.RewardManager
import com.pocketdev.airisgame.ui.components.ConfettiOverlay
import com.pocketdev.airisgame.ui.components.HappyWorldBackdrop
import com.pocketdev.airisgame.ui.components.ToddlerAppHeader
import com.pocketdev.airisgame.ui.components.ToddlerButton
import com.pocketdev.airisgame.ui.components.WorldTheme
import com.pocketdev.airisgame.ui.components.buildArrowPath
import com.pocketdev.airisgame.ui.components.buildSmoothStrokePath
import com.pocketdev.airisgame.ui.components.densifyStroke
import com.pocketdev.airisgame.ui.components.rememberConfettiState
import com.pocketdev.airisgame.ui.components.sampleCubic
import com.pocketdev.airisgame.ui.components.sampleEllipse
import com.pocketdev.airisgame.ui.components.sampleSegment
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.CoralShadow
import com.pocketdev.airisgame.ui.theme.SkyGradient
import com.pocketdev.airisgame.ui.theme.SkyVibrant
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import kotlin.math.hypot

data class LetterStrokeData(
    val letter: Char,
    val enWord: String,
    val bmWord: String,
    val emoji: String,
    val capitalStrokes: List<List<Offset>>,
    val smallStrokes: List<List<Offset>>
)

@Composable
fun AbcDotsScreen(onBack: () -> Unit) {
    val confettiState = rememberConfettiState()
    val haptic = LocalHapticFeedback.current
    val config = LocalConfiguration.current
    val screenWidth = config.screenWidthDp
    val isTablet = screenWidth >= 600
    val isLandscape = screenWidth > config.screenHeightDp

    var isCapital by remember { mutableStateOf(true) }
    var selectedLetterIndex by remember { mutableStateOf(0) }
    var currentStrokeIndex by remember { mutableStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }

    // Sequential smooth fill progress along active stroke
    var strokeProgressIdx by remember { mutableStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val letters = remember { getEducationalLetters() }
    val currentItem = letters[selectedLetterIndex.coerceIn(0, letters.lastIndex)]
    val rawStrokes = if (isCapital) currentItem.capitalStrokes else currentItem.smallStrokes
    val activeStrokes = remember(selectedLetterIndex, isCapital) {
        rawStrokes.map { densifyStroke(it, minStepsPerSeg = 6) }
    }

    // Reset tracing state when letter or case changes
    LaunchedEffect(selectedLetterIndex, isCapital) {
        currentStrokeIndex = 0
        strokeProgressIdx = 0
        isCompleted = false

        val charShow = if (isCapital) currentItem.letter.uppercaseChar() else currentItem.letter.lowercaseChar()
        val word = if (LanguageManager.isMalay()) currentItem.bmWord else currentItem.enWord
        SpeechEngine.speak("$charShow. $word")
    }

    // Gently auto-advance to next letter 2.2s after tracing completes (A-Z strip stays available!)
    LaunchedEffect(isCompleted, selectedLetterIndex, isCapital) {
        if (isCompleted) {
            kotlinx.coroutines.delay(2200L)
            selectedLetterIndex = (selectedLetterIndex + 1) % letters.size
        }
    }

    HappyWorldBackdrop(theme = WorldTheme.CANDY_CRAFT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Header with non-overlapping Row (Back, Title, Lang, Sound, Lock)
            ToddlerAppHeader(
                title = LanguageManager.abcDotsTitle(),
                subtitle = LanguageManager.abcDotsSubtitle(),
                onBack = onBack
            )

            val caseToggleRow: @Composable () -> Unit = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isLandscape) 4.dp else 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LetterCasePill(
                        text = if (isLandscape) "A–Z" else LanguageManager.capitalLetters(),
                        isActive = isCapital,
                        activeColor = SkyVibrant,
                        onClick = {
                            if (!isCapital) {
                                SoundEngine.playPop()
                                isCapital = true
                            }
                        }
                    )
                    LetterCasePill(
                        text = if (isLandscape) "a–z" else LanguageManager.smallLetters(),
                        isActive = !isCapital,
                        activeColor = CandyCoral,
                        onClick = {
                            if (isCapital) {
                                SoundEngine.playPop()
                                isCapital = false
                            }
                        }
                    )
                }
            }

            val letterCircle: @Composable (Int, LetterStrokeData) -> Unit = { index, item ->
                val isSelected = index == selectedLetterIndex
                val charShow = if (isCapital) item.letter.uppercaseChar() else item.letter.lowercaseChar()
                Box(
                    modifier = Modifier
                        .size(if (isTablet) 44.dp else 38.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) (if (isCapital) SkyVibrant else CandyCoral)
                            else Color.White.copy(alpha = 0.92f)
                        )
                        .border(
                            1.5.dp,
                            if (isSelected) Color.White else Color(0xFFE2E8F0),
                            CircleShape
                        )
                        .clickable {
                            if (index != selectedLetterIndex) {
                                SoundEngine.playPop()
                                selectedLetterIndex = index
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = charShow.toString(),
                        fontSize = if (isTablet) 19.sp else 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) Color.White else TextDark
                    )
                }
            }

            val tracingStage: @Composable (Modifier) -> Unit = { cardMod ->
            // CENTER: Square Tracing Card with Workbook Guides & Smooth Snapped Fill
            Card(
                modifier = cardMod,
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val boardSide = minOf(maxWidth, maxHeight) * 0.92f
                    val traceColor = if (isCapital) SkyVibrant else CandyCoral

                    // Faint horizontal writing-guide lines behind letter (like a real kids workbook!)
                    Canvas(modifier = Modifier.size(boardSide)) {
                        val w = size.width
                        val h = size.height
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                        drawLine(Color(0xFFE2E8F0), Offset(w * 0.06f, h * 0.16f), Offset(w * 0.94f, h * 0.16f), 3f, pathEffect = dash)
                        drawLine(Color(0xFFBAE6FD), Offset(w * 0.06f, h * 0.50f), Offset(w * 0.94f, h * 0.50f), 3f, pathEffect = dash)
                        drawLine(Color(0xFFE2E8F0), Offset(w * 0.06f, h * 0.84f), Offset(w * 0.94f, h * 0.84f), 3f)
                    }

                    // Centered SQUARE Tracing Canvas — ZERO vertical stretching!
                    Canvas(
                        modifier = Modifier
                            .size(boardSide)
                            .aspectRatio(1f)
                            .pointerInput(selectedLetterIndex, isCapital, currentStrokeIndex, isCompleted) {
                                if (isCompleted) return@pointerInput

                                awaitPointerEventScope {
                                    while (true) {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val activePointerId = down.id
                                        val canvasW = size.width
                                        val canvasH = size.height

                                        if (currentStrokeIndex >= activeStrokes.size) break
                                        val targetStroke = activeStrokes[currentStrokeIndex]
                                        val hitTolerancePx = 44.dp.toPx()

                                        fun processTouch(pos: Offset) {
                                            val lookAhead = minOf(strokeProgressIdx + 10, targetStroke.lastIndex)
                                            for (idx in strokeProgressIdx..lookAhead) {
                                                val actualPt = Offset(targetStroke[idx].x * canvasW, targetStroke[idx].y * canvasH)
                                                if (hypot(pos.x - actualPt.x, pos.y - actualPt.y) < hitTolerancePx) {
                                                    if (idx > strokeProgressIdx) {
                                                        strokeProgressIdx = idx
                                                        if (idx % 4 == 0) {
                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
                                                    }
                                                }
                                            }

                                            val isStrokeComplete = strokeProgressIdx >= (targetStroke.lastIndex * 0.86f).toInt().coerceAtLeast(1)

                                            if (isStrokeComplete) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                SoundEngine.playSparkle()
                                                strokeProgressIdx = 0
                                                currentStrokeIndex++

                                                if (currentStrokeIndex >= activeStrokes.size) {
                                                    isCompleted = true
                                                    SoundEngine.playCelebrationFanfare()
                                                    RewardManager.awardStars(1)
                                                    confettiState.spawn(300f, 300f, 55)
                                                    val letterChar = if (isCapital) currentItem.letter.uppercaseChar() else currentItem.letter.lowercaseChar()
                                                    val word = if (LanguageManager.isMalay()) currentItem.bmWord else currentItem.enWord
                                                    SpeechEngine.speak(
                                                        if (LanguageManager.isMalay())
                                                            "Hebat! Huruf $letterChar untuk $word!"
                                                        else
                                                            "Awesome! $letterChar is for $word!"
                                                    )
                                                }
                                            }
                                        }

                                        processTouch(down.position)

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val change = event.changes.firstOrNull { it.id == activePointerId }
                                            if (change == null || !change.pressed) break
                                            if (change.positionChanged()) {
                                                processTouch(change.position)
                                                change.consume()
                                            }
                                            if (isCompleted || currentStrokeIndex >= activeStrokes.size) break
                                        }
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val trackWidth = (w * 0.13f).coerceIn(22.dp.toPx(), 42.dp.toPx())

                        // 1. ALL UNTRACED STROKES: Soft chunky rounded letter track + neat dashed center spine
                        activeStrokes.forEachIndexed { strokeIdx, strokePts ->
                            if (strokeIdx >= currentStrokeIndex && strokePts.size > 1) {
                                val path = buildSmoothStrokePath(strokePts, w, h)
                                drawPath(
                                    path = path,
                                    color = if (strokeIdx == currentStrokeIndex) Color(0xFFE2E8F0) else Color(0xFFF1F5F9),
                                    style = Stroke(width = trackWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = path,
                                    color = if (strokeIdx == currentStrokeIndex) traceColor.copy(alpha = 0.55f) else Color(0xFFCBD5E1),
                                    style = Stroke(
                                        width = 3.5.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f), 0f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        // 2. COMPLETED STROKES: Silky solid colorful strokes with subtle glossy highlight
                        activeStrokes.forEachIndexed { strokeIdx, strokePts ->
                            if (strokeIdx < currentStrokeIndex && strokePts.size > 1) {
                                val solidPath = buildSmoothStrokePath(strokePts, w, h)
                                drawPath(
                                    path = solidPath,
                                    color = traceColor,
                                    style = Stroke(width = trackWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = solidPath,
                                    color = Color.White.copy(alpha = 0.28f),
                                    style = Stroke(width = trackWidth * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }

                        // 3. ACTIVE STROKE PROGRESS FILL: Fills smoothly along the exact ideal curve!
                        if (!isCompleted && currentStrokeIndex < activeStrokes.size) {
                            val activePts = activeStrokes[currentStrokeIndex]
                            if (strokeProgressIdx >= 1) {
                                val partialPts = activePts.subList(0, (strokeProgressIdx + 1).coerceAtMost(activePts.size))
                                val partialPath = buildSmoothStrokePath(partialPts, w, h)
                                drawPath(
                                    path = partialPath,
                                    color = traceColor,
                                    style = Stroke(width = trackWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = partialPath,
                                    color = Color.White.copy(alpha = 0.30f),
                                    style = Stroke(width = trackWidth * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            // 4. DIRECTIONAL GUIDE ARROW just ahead of current puck
                            val arrowFromIdx = strokeProgressIdx.coerceIn(0, activePts.lastIndex)
                            val arrowToIdx = (arrowFromIdx + 5).coerceAtMost(activePts.lastIndex)
                            if (arrowToIdx > arrowFromIdx) {
                                val fromPt = Offset(activePts[arrowFromIdx].x * w, activePts[arrowFromIdx].y * h)
                                val toPt = Offset(activePts[arrowToIdx].x * w, activePts[arrowToIdx].y * h)
                                drawPath(
                                    path = buildArrowPath(fromPt, toPt, 10.dp.toPx()),
                                    color = traceColor.copy(alpha = 0.85f),
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            // 5. PULSATING TRACING PUCK / NUMBER BADGE
                            val puckPt = Offset(activePts[arrowFromIdx].x * w, activePts[arrowFromIdx].y * h)
                            drawCircle(
                                color = SunnyYellow.copy(alpha = 0.45f),
                                radius = 24.dp.toPx() * pulseScale,
                                center = puckPt
                            )
                            drawCircle(
                                color = SunnyYellow,
                                radius = 16.dp.toPx(),
                                center = puckPt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 16.dp.toPx(),
                                center = puckPt,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                            drawIntoCanvas { canvas ->
                                val numPaint = Paint().apply {
                                    color = android.graphics.Color.rgb(31, 45, 61)
                                    textSize = 14.sp.toPx()
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                    textAlign = Paint.Align.CENTER
                                    isAntiAlias = true
                                }
                                val numBounds = Rect()
                                val numStr = (currentStrokeIndex + 1).toString()
                                numPaint.getTextBounds(numStr, 0, numStr.length, numBounds)
                                val numY = puckPt.y + (numBounds.height() / 2f) - numBounds.bottom
                                canvas.nativeCanvas.drawText(numStr, puckPt.x, numY, numPaint)
                            }
                        }
                    }

                    // Bottom Floating Banner when Completed
                    if (isCompleted) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.96f))
                                .border(2.dp, SunnyYellow, RoundedCornerShape(22.dp))
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = currentItem.emoji, fontSize = 34.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        val charShow = if (isCapital) currentItem.letter.uppercaseChar() else currentItem.letter.lowercaseChar()
                                        val word = if (LanguageManager.isMalay()) currentItem.bmWord else currentItem.enWord
                                        Text(
                                            text = if (LanguageManager.isMalay()) "$charShow untuk $word!" else "$charShow is for $word!",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextDark
                                        )
                                        Text(
                                            text = if (LanguageManager.isMalay()) "Tahniah! Hebat sekali!" else "Great job! Keep tracing!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextDark.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                ToddlerButton(
                                    text = if (LanguageManager.isMalay()) "Seterusnya" else "Next",
                                    icon = "➡️",
                                    buttonColor = SkyVibrant,
                                    shadowColor = CoralShadow,
                                    onClick = {
                                        SoundEngine.playBoing()
                                        selectedLetterIndex = (selectedLetterIndex + 1) % letters.size
                                    }
                                )
                            }
                        }
                    }
                }
            }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // LEFT SIDEBAR (~29%): Case Toggle + 4-col A-Z Picker Grid
                    Column(
                        modifier = Modifier
                            .weight(0.29f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.72f))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        caseToggleRow()
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(letters) { idx, item ->
                                letterCircle(idx, item)
                            }
                        }
                    }
                    // RIGHT STAGE (~71%): Huge Full-Height Square Tracing Canvas!
                    tracingStage(Modifier.weight(0.71f).fillMaxSize())
                }
            } else {
                caseToggleRow()
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(letters) { idx, item ->
                        letterCircle(idx, item)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                tracingStage(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Celebration Confetti Overlay
        ConfettiOverlay(state = confettiState)
    }
}

@Composable
private fun LetterCasePill(
    text: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .height(38.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(if (isActive) activeColor else Color.White.copy(alpha = 0.92f))
            .border(
                1.5.dp,
                if (isActive) Color.White else Color(0xFFE2E8F0),
                RoundedCornerShape(19.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) { onClick() }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (isActive) Color.White else TextDark
        )
    }
}

/**
 * Generates educational handwriting stroke paths for standard sans-serif letterforms.
 */
private fun getEducationalLetters(): List<LetterStrokeData> {
    return listOf(
        // A
        LetterStrokeData('A', "Apple", "Ayam", "🍎",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.24f, 0.82f), Offset(0.50f, 0.16f), 14),
                sampleSegment(Offset(0.50f, 0.16f), Offset(0.76f, 0.82f), 14),
                sampleSegment(Offset(0.35f, 0.56f), Offset(0.65f, 0.56f), 10)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.47f, 0.62f, 0.17f, 0.20f, startDeg = -35f, sweepDeg = 350f, steps = 28),
                sampleSegment(Offset(0.64f, 0.42f), Offset(0.64f, 0.82f), 12)
            )
        ),
        // B
        LetterStrokeData('B', "Ball", "Bola", "⚽",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.28f, 0.16f), Offset(0.28f, 0.82f), 16),
                sampleCubic(Offset(0.28f, 0.16f), Offset(0.74f, 0.16f), Offset(0.74f, 0.49f), Offset(0.28f, 0.49f), 20),
                sampleCubic(Offset(0.28f, 0.49f), Offset(0.80f, 0.49f), Offset(0.80f, 0.82f), Offset(0.28f, 0.82f), 20)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.16f), Offset(0.32f, 0.82f), 16),
                sampleEllipse(0.50f, 0.62f, 0.18f, 0.20f, startDeg = 180f, sweepDeg = 360f, steps = 28)
            )
        ),
        // C
        LetterStrokeData('C', "Cat", "Cawan", "🐱",
            capitalStrokes = listOf(
                sampleEllipse(0.53f, 0.49f, 0.26f, 0.33f, startDeg = -45f, sweepDeg = -270f, steps = 28)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.52f, 0.62f, 0.19f, 0.20f, startDeg = -40f, sweepDeg = -280f, steps = 24)
            )
        ),
        // D
        LetterStrokeData('D', "Duck", "Daun", "🦆",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.28f, 0.16f), Offset(0.28f, 0.82f), 16),
                sampleCubic(Offset(0.28f, 0.16f), Offset(0.86f, 0.16f), Offset(0.86f, 0.82f), Offset(0.28f, 0.82f), 26)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.49f, 0.62f, 0.18f, 0.20f, startDeg = 0f, sweepDeg = 360f, steps = 28),
                sampleSegment(Offset(0.67f, 0.16f), Offset(0.67f, 0.82f), 16)
            )
        ),
        // E
        LetterStrokeData('E', "Elephant", "Epal", "🐘",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.30f, 0.16f), Offset(0.30f, 0.82f), 14),
                sampleSegment(Offset(0.30f, 0.16f), Offset(0.72f, 0.16f), 10),
                sampleSegment(Offset(0.30f, 0.49f), Offset(0.64f, 0.49f), 10),
                sampleSegment(Offset(0.30f, 0.82f), Offset(0.72f, 0.82f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.31f, 0.61f), Offset(0.70f, 0.61f), 10) +
                    sampleEllipse(0.50f, 0.61f, 0.20f, 0.21f, startDeg = 0f, sweepDeg = -315f, steps = 26)
            )
        ),
        // F
        LetterStrokeData('F', "Fish", "Feri", "🐟",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.30f, 0.16f), Offset(0.30f, 0.82f), 14),
                sampleSegment(Offset(0.30f, 0.16f), Offset(0.72f, 0.16f), 10),
                sampleSegment(Offset(0.30f, 0.49f), Offset(0.64f, 0.49f), 10)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.55f, 0.28f, 0.12f, 0.12f, startDeg = -25f, sweepDeg = -155f, steps = 14) +
                    sampleSegment(Offset(0.43f, 0.28f), Offset(0.43f, 0.82f), 14),
                sampleSegment(Offset(0.30f, 0.46f), Offset(0.60f, 0.46f), 8)
            )
        ),
        // G
        LetterStrokeData('G', "Giraffe", "Gajah", "🦒",
            capitalStrokes = listOf(
                sampleEllipse(0.52f, 0.49f, 0.26f, 0.33f, startDeg = -42f, sweepDeg = -305f, steps = 30),
                sampleSegment(Offset(0.76f, 0.54f), Offset(0.52f, 0.54f), 8) +
                    sampleSegment(Offset(0.76f, 0.54f), Offset(0.76f, 0.72f), 6)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.48f, 0.60f, 0.17f, 0.19f, startDeg = 0f, sweepDeg = 360f, steps = 26),
                sampleSegment(Offset(0.65f, 0.42f), Offset(0.65f, 0.78f), 10) +
                    sampleEllipse(0.49f, 0.78f, 0.16f, 0.15f, startDeg = 0f, sweepDeg = 165f, steps = 16)
            )
        ),
        // H
        LetterStrokeData('H', "Horse", "Harimau", "🐴",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.28f, 0.16f), Offset(0.28f, 0.82f), 14),
                sampleSegment(Offset(0.72f, 0.16f), Offset(0.72f, 0.82f), 14),
                sampleSegment(Offset(0.28f, 0.49f), Offset(0.72f, 0.49f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.16f), Offset(0.32f, 0.82f), 14),
                sampleEllipse(0.50f, 0.58f, 0.18f, 0.16f, startDeg = 180f, sweepDeg = 180f, steps = 18) +
                    sampleSegment(Offset(0.68f, 0.58f), Offset(0.68f, 0.82f), 8)
            )
        ),
        // I
        LetterStrokeData('I', "Ice Cream", "Ikan", "🍦",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.34f, 0.16f), Offset(0.66f, 0.16f), 8),
                sampleSegment(Offset(0.50f, 0.16f), Offset(0.50f, 0.82f), 14),
                sampleSegment(Offset(0.34f, 0.82f), Offset(0.66f, 0.82f), 8)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.50f, 0.42f), Offset(0.50f, 0.82f), 12),
                sampleEllipse(0.50f, 0.25f, 0.025f, 0.025f, startDeg = 0f, sweepDeg = 360f, steps = 10)
            )
        ),
        // J
        LetterStrokeData('J', "Juice", "Jagung", "🧃",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.64f, 0.16f), Offset(0.64f, 0.62f), 12) +
                    sampleEllipse(0.46f, 0.62f, 0.18f, 0.20f, startDeg = 0f, sweepDeg = 165f, steps = 18)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.58f, 0.42f), Offset(0.58f, 0.74f), 10) +
                    sampleEllipse(0.43f, 0.74f, 0.15f, 0.16f, startDeg = 0f, sweepDeg = 165f, steps = 16),
                sampleEllipse(0.58f, 0.25f, 0.025f, 0.025f, startDeg = 0f, sweepDeg = 360f, steps = 10)
            )
        ),
        // K
        LetterStrokeData('K', "Kite", "Kucing", "🪁",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.30f, 0.16f), Offset(0.30f, 0.82f), 14),
                sampleSegment(Offset(0.72f, 0.18f), Offset(0.32f, 0.50f), 10),
                sampleSegment(Offset(0.36f, 0.47f), Offset(0.74f, 0.82f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.16f), Offset(0.32f, 0.82f), 14),
                sampleSegment(Offset(0.66f, 0.44f), Offset(0.34f, 0.63f), 9),
                sampleSegment(Offset(0.38f, 0.60f), Offset(0.68f, 0.82f), 9)
            )
        ),
        // L
        LetterStrokeData('L', "Lion", "Lembu", "🦁",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.16f), Offset(0.32f, 0.82f), 14),
                sampleSegment(Offset(0.32f, 0.82f), Offset(0.72f, 0.82f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.50f, 0.16f), Offset(0.50f, 0.82f), 14)
            )
        ),
        // M
        LetterStrokeData('M', "Monkey", "Monyet", "🐒",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.22f, 0.82f), Offset(0.22f, 0.16f), 12),
                sampleSegment(Offset(0.22f, 0.16f), Offset(0.50f, 0.60f), 10),
                sampleSegment(Offset(0.50f, 0.60f), Offset(0.78f, 0.16f), 10),
                sampleSegment(Offset(0.78f, 0.16f), Offset(0.78f, 0.82f), 12)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.22f, 0.42f), Offset(0.22f, 0.82f), 10),
                sampleEllipse(0.36f, 0.56f, 0.14f, 0.14f, startDeg = 180f, sweepDeg = 180f, steps = 16) +
                    sampleSegment(Offset(0.50f, 0.56f), Offset(0.50f, 0.82f), 8),
                sampleEllipse(0.64f, 0.56f, 0.14f, 0.14f, startDeg = 180f, sweepDeg = 180f, steps = 16) +
                    sampleSegment(Offset(0.78f, 0.56f), Offset(0.78f, 0.82f), 8)
            )
        ),
        // N
        LetterStrokeData('N', "Nest", "Nanas", "🪺",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.26f, 0.82f), Offset(0.26f, 0.16f), 12),
                sampleSegment(Offset(0.26f, 0.16f), Offset(0.74f, 0.82f), 14),
                sampleSegment(Offset(0.74f, 0.82f), Offset(0.74f, 0.16f), 12)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.31f, 0.42f), Offset(0.31f, 0.82f), 10),
                sampleEllipse(0.50f, 0.58f, 0.19f, 0.16f, startDeg = 180f, sweepDeg = 180f, steps = 18) +
                    sampleSegment(Offset(0.69f, 0.58f), Offset(0.69f, 0.82f), 8)
            )
        ),
        // O
        LetterStrokeData('O', "Owl", "Oren", "🦉",
            capitalStrokes = listOf(
                sampleEllipse(0.50f, 0.49f, 0.27f, 0.33f, startDeg = -90f, sweepDeg = 360f, steps = 32)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.50f, 0.62f, 0.20f, 0.20f, startDeg = -90f, sweepDeg = 360f, steps = 28)
            )
        ),
        // P
        LetterStrokeData('P', "Penguin", "Pisang", "🐧",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.29f, 0.16f), Offset(0.29f, 0.82f), 14),
                sampleCubic(Offset(0.29f, 0.16f), Offset(0.80f, 0.16f), Offset(0.80f, 0.52f), Offset(0.29f, 0.52f), 22)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.32f, 0.94f), 14),
                sampleEllipse(0.50f, 0.59f, 0.18f, 0.18f, startDeg = 180f, sweepDeg = 360f, steps = 26)
            )
        ),
        // Q
        LetterStrokeData('Q', "Queen", "Quran", "👑",
            capitalStrokes = listOf(
                sampleEllipse(0.50f, 0.49f, 0.27f, 0.33f, startDeg = -90f, sweepDeg = 360f, steps = 32),
                sampleSegment(Offset(0.56f, 0.66f), Offset(0.78f, 0.86f), 8)
            ),
            smallStrokes = listOf(
                sampleEllipse(0.48f, 0.60f, 0.18f, 0.19f, startDeg = 0f, sweepDeg = 360f, steps = 28),
                sampleSegment(Offset(0.66f, 0.42f), Offset(0.66f, 0.94f), 14)
            )
        ),
        // R
        LetterStrokeData('R', "Rabbit", "Roti", "🐰",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.29f, 0.16f), Offset(0.29f, 0.82f), 14),
                sampleCubic(Offset(0.29f, 0.16f), Offset(0.78f, 0.16f), Offset(0.78f, 0.50f), Offset(0.29f, 0.50f), 22),
                sampleSegment(Offset(0.48f, 0.50f), Offset(0.74f, 0.82f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.36f, 0.42f), Offset(0.36f, 0.82f), 10),
                sampleEllipse(0.52f, 0.58f, 0.16f, 0.16f, startDeg = 180f, sweepDeg = 145f, steps = 16)
            )
        ),
        // S
        LetterStrokeData('S', "Star", "Susu", "⭐",
            capitalStrokes = listOf(
                sampleCubic(Offset(0.72f, 0.27f), Offset(0.54f, 0.08f), Offset(0.22f, 0.22f), Offset(0.34f, 0.42f), 16) +
                    sampleCubic(Offset(0.34f, 0.42f), Offset(0.48f, 0.54f), Offset(0.80f, 0.58f), Offset(0.68f, 0.76f), 16) +
                    sampleCubic(Offset(0.68f, 0.76f), Offset(0.56f, 0.88f), Offset(0.34f, 0.84f), Offset(0.26f, 0.71f), 12)
            ),
            smallStrokes = listOf(
                sampleCubic(Offset(0.66f, 0.48f), Offset(0.54f, 0.34f), Offset(0.30f, 0.44f), Offset(0.40f, 0.58f), 14) +
                    sampleCubic(Offset(0.40f, 0.58f), Offset(0.52f, 0.65f), Offset(0.74f, 0.66f), Offset(0.64f, 0.78f), 14) +
                    sampleCubic(Offset(0.64f, 0.78f), Offset(0.54f, 0.86f), Offset(0.38f, 0.84f), Offset(0.32f, 0.74f), 10)
            )
        ),
        // T
        LetterStrokeData('T', "Tiger", "Topi", "🐯",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.22f, 0.16f), Offset(0.78f, 0.16f), 12),
                sampleSegment(Offset(0.50f, 0.16f), Offset(0.50f, 0.82f), 14)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.48f, 0.22f), Offset(0.48f, 0.70f), 12) +
                    sampleEllipse(0.58f, 0.70f, 0.10f, 0.12f, startDeg = 180f, sweepDeg = -135f, steps = 12),
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.66f, 0.42f), 8)
            )
        ),
        // U
        LetterStrokeData('U', "Umbrella", "Ubat", "☂️",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.27f, 0.16f), Offset(0.27f, 0.58f), 10) +
                    sampleEllipse(0.50f, 0.58f, 0.23f, 0.24f, startDeg = 180f, sweepDeg = -180f, steps = 20) +
                    sampleSegment(Offset(0.73f, 0.58f), Offset(0.73f, 0.16f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.32f, 0.65f), 8) +
                    sampleEllipse(0.50f, 0.65f, 0.18f, 0.17f, startDeg = 180f, sweepDeg = -180f, steps = 18) +
                    sampleSegment(Offset(0.68f, 0.65f), Offset(0.68f, 0.42f), 8),
                sampleSegment(Offset(0.68f, 0.42f), Offset(0.68f, 0.82f), 10)
            )
        ),
        // V
        LetterStrokeData('V', "Van", "Van", "🚐",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.24f, 0.16f), Offset(0.50f, 0.82f), 12),
                sampleSegment(Offset(0.50f, 0.82f), Offset(0.76f, 0.16f), 12)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.50f, 0.82f), 10),
                sampleSegment(Offset(0.50f, 0.82f), Offset(0.68f, 0.42f), 10)
            )
        ),
        // W
        LetterStrokeData('W', "Watermelon", "Wau", "🍉",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.18f, 0.16f), Offset(0.34f, 0.82f), 10),
                sampleSegment(Offset(0.34f, 0.82f), Offset(0.50f, 0.36f), 9),
                sampleSegment(Offset(0.50f, 0.36f), Offset(0.66f, 0.82f), 9),
                sampleSegment(Offset(0.66f, 0.82f), Offset(0.82f, 0.16f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.22f, 0.42f), Offset(0.35f, 0.82f), 9),
                sampleSegment(Offset(0.35f, 0.82f), Offset(0.50f, 0.52f), 8),
                sampleSegment(Offset(0.50f, 0.52f), Offset(0.65f, 0.82f), 8),
                sampleSegment(Offset(0.65f, 0.82f), Offset(0.78f, 0.42f), 9)
            )
        ),
        // X
        LetterStrokeData('X', "Xylophone", "Xilofon", "🎹",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.26f, 0.16f), Offset(0.74f, 0.82f), 12),
                sampleSegment(Offset(0.74f, 0.16f), Offset(0.26f, 0.82f), 12)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.68f, 0.82f), 10),
                sampleSegment(Offset(0.68f, 0.42f), Offset(0.32f, 0.82f), 10)
            )
        ),
        // Y
        LetterStrokeData('Y', "Yo-Yo", "Yis", "🪀",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.26f, 0.16f), Offset(0.50f, 0.50f), 9),
                sampleSegment(Offset(0.74f, 0.16f), Offset(0.50f, 0.50f), 9),
                sampleSegment(Offset(0.50f, 0.50f), Offset(0.50f, 0.82f), 9)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.50f, 0.68f), 9),
                sampleSegment(Offset(0.68f, 0.42f), Offset(0.42f, 0.90f), 12)
            )
        ),
        // Z
        LetterStrokeData('Z', "Zebra", "Zirafah", "🦓",
            capitalStrokes = listOf(
                sampleSegment(Offset(0.26f, 0.18f), Offset(0.74f, 0.18f), 10),
                sampleSegment(Offset(0.74f, 0.18f), Offset(0.26f, 0.82f), 14),
                sampleSegment(Offset(0.26f, 0.82f), Offset(0.74f, 0.82f), 10)
            ),
            smallStrokes = listOf(
                sampleSegment(Offset(0.32f, 0.42f), Offset(0.68f, 0.42f), 9),
                sampleSegment(Offset(0.68f, 0.42f), Offset(0.32f, 0.82f), 12),
                sampleSegment(Offset(0.32f, 0.82f), Offset(0.68f, 0.82f), 9)
            )
        )
    )
}
