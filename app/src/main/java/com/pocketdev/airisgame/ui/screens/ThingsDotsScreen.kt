package com.pocketdev.airisgame.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.R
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

data class CartoonThingInfo(
    val id: String,
    val enName: String,
    val bmName: String,
    val emoji: String,
    val imageRes: Int,
    val strokes: List<List<Offset>>,
    val strokeColor: Color,
    val playSound: () -> Unit
)

@Composable
fun ThingsDotsScreen(onBack: () -> Unit) {
    val confettiState = rememberConfettiState()
    val haptic = LocalHapticFeedback.current
    val config = LocalConfiguration.current
    val screenWidth = config.screenWidthDp
    val isTablet = screenWidth >= 600
    val isLandscape = screenWidth > config.screenHeightDp

    var selectedIndex by remember { mutableStateOf(0) }
    var currentStrokeIndex by remember { mutableStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }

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

    val things = remember { getCartoonThings() }
    val currentItem = things[selectedIndex.coerceIn(0, things.lastIndex)]
    val activeStrokes = remember(selectedIndex) { currentItem.strokes.map { densifyStroke(it, minStepsPerSeg = 3) } }

    // Spring bounce reveal transition when tracing completes
    val revealScale by animateFloatAsState(
        targetValue = if (isCompleted) 1.0f else 0.0f,
        animationSpec = spring(
            dampingRatio = 0.55f,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    LaunchedEffect(selectedIndex) {
        currentStrokeIndex = 0
        strokeProgressIdx = 0
        isCompleted = false

        val name = if (LanguageManager.isMalay()) currentItem.bmName else currentItem.enName
        SpeechEngine.speak(name)
    }

    // Gently auto-advance to next drawing 2.4s after completing (selector bar stays available!)
    LaunchedEffect(isCompleted, selectedIndex) {
        if (isCompleted) {
            kotlinx.coroutines.delay(2400L)
            selectedIndex = (selectedIndex + 1) % things.size
        }
    }

    HappyWorldBackdrop(theme = WorldTheme.CANDY_CRAFT) {
        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            // Header with unified responsive Row (Back, Title, Lang, Sound, Lock)
            ToddlerAppHeader(
                title = LanguageManager.thingsDotsTitle(),
                subtitle = LanguageManager.thingsDotsSubtitle(),
                onBack = onBack
            )

            val thingPill: @Composable (Int, CartoonThingInfo, Modifier) -> Unit = { index, item, mod ->
                val isSelected = index == selectedIndex
                val itemName = if (LanguageManager.isMalay()) item.bmName else item.enName
                Box(
                    modifier = mod
                        .height(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isSelected) currentItem.strokeColor else Color.White.copy(alpha = 0.94f))
                        .border(
                            1.5.dp,
                            if (isSelected) Color.White else Color(0xFFE2E8F0),
                            RoundedCornerShape(22.dp)
                        )
                        .clickable {
                            if (index != selectedIndex) {
                                SoundEngine.playPop()
                                selectedIndex = index
                            }
                        }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = item.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = itemName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.White else TextDark
                        )
                    }
                }
            }

            val tracingStage: @Composable (Modifier) -> Unit = { cardMod ->
            // CENTER: Square Tracing Card with Silky Smooth Cartoon Curves & Spring Bounce Reveal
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

                    // Centered SQUARE Canvas — ZERO stretching!
                    Canvas(
                        modifier = Modifier
                            .size(boardSide)
                            .aspectRatio(1f)
                            .pointerInput(selectedIndex, currentStrokeIndex, isCompleted) {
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
                                            val lookAhead = minOf(strokeProgressIdx + 12, targetStroke.lastIndex)
                                            for (idx in strokeProgressIdx..lookAhead) {
                                                val actualPt = Offset(targetStroke[idx].x * canvasW, targetStroke[idx].y * canvasH)
                                                if (hypot(pos.x - actualPt.x, pos.y - actualPt.y) < hitTolerancePx) {
                                                    if (idx > strokeProgressIdx) {
                                                        strokeProgressIdx = idx
                                                        if (idx % 5 == 0) {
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
                                                    RewardManager.awardStars(1)
                                                    currentItem.playSound()
                                                    confettiState.spawn(300f, 300f, 55)
                                                    val itemName = if (LanguageManager.isMalay()) currentItem.bmName else currentItem.enName
                                                    SpeechEngine.speak(
                                                        if (LanguageManager.isMalay())
                                                            "Hebat! Kamu melukis $itemName!"
                                                        else
                                                            "Awesome! You drew $itemName!"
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
                        val trackWidth = (w * 0.068f).coerceIn(14.dp.toPx(), 24.dp.toPx())

                        // 1. ALL UNTRACED STROKES: Soft chunky pill guide + neat dashed spine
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
                                    color = if (strokeIdx == currentStrokeIndex) currentItem.strokeColor.copy(alpha = 0.55f) else Color(0xFFCBD5E1),
                                    style = Stroke(
                                        width = 3.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f),
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        // 2. COMPLETED STROKES: Silky solid colorful strokes
                        activeStrokes.forEachIndexed { strokeIdx, strokePts ->
                            if (strokeIdx < currentStrokeIndex && strokePts.size > 1) {
                                val solidPath = buildSmoothStrokePath(strokePts, w, h)
                                drawPath(
                                    path = solidPath,
                                    color = currentItem.strokeColor,
                                    style = Stroke(width = trackWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }

                        // 3. ACTIVE STROKE PROGRESS FILL
                        if (!isCompleted && currentStrokeIndex < activeStrokes.size) {
                            val activePts = activeStrokes[currentStrokeIndex]
                            if (strokeProgressIdx >= 1) {
                                val partialPts = activePts.subList(0, (strokeProgressIdx + 1).coerceAtMost(activePts.size))
                                drawPath(
                                    path = buildSmoothStrokePath(partialPts, w, h),
                                    color = currentItem.strokeColor,
                                    style = Stroke(width = trackWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            // 4. DIRECTIONAL ARROW
                            val arrowFromIdx = strokeProgressIdx.coerceIn(0, activePts.lastIndex)
                            val arrowToIdx = (arrowFromIdx + 5).coerceAtMost(activePts.lastIndex)
                            if (arrowToIdx > arrowFromIdx) {
                                drawPath(
                                    path = buildArrowPath(
                                        Offset(activePts[arrowFromIdx].x * w, activePts[arrowFromIdx].y * h),
                                        Offset(activePts[arrowToIdx].x * w, activePts[arrowToIdx].y * h),
                                        9.dp.toPx()
                                    ),
                                    color = currentItem.strokeColor.copy(alpha = 0.85f),
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            // 5. PULSATING YELLOW GUIDE PUCK
                            val puckPt = Offset(activePts[arrowFromIdx].x * w, activePts[arrowFromIdx].y * h)
                            drawCircle(
                                color = SunnyYellow.copy(alpha = 0.45f),
                                radius = 22.dp.toPx() * pulseScale,
                                center = puckPt
                            )
                            drawCircle(
                                color = SunnyYellow,
                                radius = 14.dp.toPx(),
                                center = puckPt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 14.dp.toPx(),
                                center = puckPt,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }

                    // 6. SPRING BOUNCE REVEAL: FULLY COLORED CARTOON ILLUSTRATION ON COMPLETION
                    if (isCompleted && revealScale > 0.01f) {
                        Box(
                            modifier = Modifier
                                .size(if (isTablet) 300.dp else 230.dp)
                                .scale(revealScale)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Color.White.copy(alpha = 0.96f))
                                .border(3.dp, SunnyYellow, RoundedCornerShape(32.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = currentItem.imageRes),
                                contentDescription = currentItem.enName,
                                modifier = Modifier.fillMaxSize()
                            )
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
                                        val itemName = if (LanguageManager.isMalay()) currentItem.bmName else currentItem.enName
                                        Text(
                                            text = "$itemName!",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextDark
                                        )
                                        Text(
                                            text = if (LanguageManager.isMalay()) "Tahniah! Lukisan siap!" else "Awesome! Drawing complete!",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextDark.copy(alpha = 0.65f)
                                        )
                                    }
                                }

                                ToddlerButton(
                                    text = if (LanguageManager.isMalay()) "Seterusnya" else "Next",
                                    icon = "➡️",
                                    buttonColor = currentItem.strokeColor,
                                    shadowColor = CoralShadow,
                                    onClick = {
                                        SoundEngine.playBoing()
                                        selectedIndex = (selectedIndex + 1) % things.size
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
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.27f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.72f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(things) { index, item ->
                            thingPill(index, item, Modifier.fillMaxWidth())
                        }
                    }
                    tracingStage(Modifier.weight(0.73f).fillMaxSize())
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(things) { index, item ->
                        thingPill(index, item, Modifier)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                tracingStage(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        // Celebration Confetti
        ConfettiOverlay(state = confettiState)
    }
}

/**
 * 5 Distinct, recognizable cartoon line-art silhouettes:
 * 1. Flower: Center circle, 5 distinct rounded petals, stem, leaves
 * 2. Cute Car: Car body silhouette with wheels, headlights, windows
 * 3. Teddy Bear: Distinct head, circular ears, snout, body, arms
 * 4. Balloon: Oval balloon, knot, squiggly string
 * 5. Birthday Cake: Tiered cake silhouette, candles, flame
 */
private fun getCartoonThings(): List<CartoonThingInfo> {
    return listOf(
        // 1. PRETTY FLOWER: Smooth round center, 5 plump rounded petals, curved stem & teardrop leaves
        CartoonThingInfo(
            id = "flower",
            enName = "Pretty Flower",
            bmName = "Bunga Cantik",
            emoji = "🌸",
            imageRes = R.drawable.thing_flower,
            strokeColor = CandyCoral,
            playSound = { SoundEngine.playChime() },
            strokes = listOf(
                // Stroke 0: Smooth round center
                sampleEllipse(0.50f, 0.34f, 0.10f, 0.10f, startDeg = -90f, sweepDeg = 360f, steps = 20),
                // Stroke 1: Top petal
                sampleEllipse(0.50f, 0.18f, 0.085f, 0.095f, startDeg = 90f, sweepDeg = 360f, steps = 16),
                // Stroke 2: Right petal
                sampleEllipse(0.66f, 0.30f, 0.095f, 0.085f, startDeg = 180f, sweepDeg = 360f, steps = 16),
                // Stroke 3: Bottom-right petal
                sampleEllipse(0.60f, 0.48f, 0.088f, 0.090f, startDeg = 230f, sweepDeg = 360f, steps = 16),
                // Stroke 4: Bottom-left petal
                sampleEllipse(0.40f, 0.48f, 0.088f, 0.090f, startDeg = -50f, sweepDeg = 360f, steps = 16),
                // Stroke 5: Left petal
                sampleEllipse(0.34f, 0.30f, 0.095f, 0.085f, startDeg = 0f, sweepDeg = 360f, steps = 16),
                // Stroke 6: Gentle curved stem
                sampleCubic(Offset(0.50f, 0.46f), Offset(0.53f, 0.62f), Offset(0.47f, 0.76f), Offset(0.50f, 0.90f), steps = 12),
                // Stroke 7: Plump left leaf
                sampleCubic(Offset(0.50f, 0.70f), Offset(0.32f, 0.60f), Offset(0.28f, 0.76f), Offset(0.49f, 0.74f), steps = 14)
            )
        ),

        // 2. CUTE CAR: Smooth rounded beetle roof + curved body + two round wheels
        CartoonThingInfo(
            id = "car",
            enName = "Cute Car",
            bmName = "Kereta Comel",
            emoji = "🚗",
            imageRes = R.drawable.vehicle_car,
            strokeColor = SkyVibrant,
            playSound = { SoundEngine.playCarHonk() },
            strokes = listOf(
                // Stroke 0: Curved car body base
                sampleCubic(Offset(0.14f, 0.66f), Offset(0.14f, 0.50f), Offset(0.24f, 0.48f), Offset(0.30f, 0.48f), steps = 8) +
                    sampleCubic(Offset(0.30f, 0.48f), Offset(0.34f, 0.28f), Offset(0.66f, 0.28f), Offset(0.70f, 0.48f), steps = 14) +
                    sampleCubic(Offset(0.70f, 0.48f), Offset(0.84f, 0.48f), Offset(0.88f, 0.54f), Offset(0.86f, 0.66f), steps = 8),
                // Stroke 1: Bottom bumper line
                sampleSegment(Offset(0.14f, 0.66f), Offset(0.86f, 0.66f), steps = 10),
                // Stroke 2: Front round wheel
                sampleEllipse(0.30f, 0.68f, 0.105f, 0.105f, startDeg = -90f, sweepDeg = 360f, steps = 20),
                // Stroke 3: Rear round wheel
                sampleEllipse(0.70f, 0.68f, 0.105f, 0.105f, startDeg = -90f, sweepDeg = 360f, steps = 20)
            )
        ),

        // 3. TEDDY BEAR: Plump round head, cute circular ears, round tummy
        CartoonThingInfo(
            id = "teddy",
            enName = "Teddy Bear",
            bmName = "Beruang Mainan",
            emoji = "🧸",
            imageRes = R.drawable.thing_teddy,
            strokeColor = Color(0xFFD97706),
            playSound = { SoundEngine.playBoing() },
            strokes = listOf(
                // Stroke 0: Left round ear
                sampleEllipse(0.33f, 0.20f, 0.085f, 0.085f, startDeg = 90f, sweepDeg = 360f, steps = 16),
                // Stroke 1: Right round ear
                sampleEllipse(0.67f, 0.20f, 0.085f, 0.085f, startDeg = 90f, sweepDeg = 360f, steps = 16),
                // Stroke 2: Smooth round head
                sampleEllipse(0.50f, 0.34f, 0.20f, 0.18f, startDeg = -90f, sweepDeg = 360f, steps = 24),
                // Stroke 3: Round cuddly tummy
                sampleEllipse(0.50f, 0.70f, 0.22f, 0.21f, startDeg = -90f, sweepDeg = 360f, steps = 24)
            )
        ),

        // 4. FLOATING BALLOON: Smooth glossy egg oval + wavy string
        CartoonThingInfo(
            id = "balloon",
            enName = "Floating Balloon",
            bmName = "Belon Terapung",
            emoji = "🎈",
            imageRes = R.drawable.thing_balloon,
            strokeColor = Color(0xFFEF4444),
            playSound = { SoundEngine.playPop() },
            strokes = listOf(
                // Stroke 0: Smooth plump balloon oval
                sampleEllipse(0.50f, 0.36f, 0.24f, 0.27f, startDeg = -90f, sweepDeg = 360f, steps = 28),
                // Stroke 1: Curly string
                sampleCubic(Offset(0.50f, 0.64f), Offset(0.38f, 0.73f), Offset(0.62f, 0.81f), Offset(0.49f, 0.92f), steps = 16)
            )
        ),

        // 5. BIRTHDAY CAKE: Clean rounded cake tiers + candle + teardrop flame
        CartoonThingInfo(
            id = "cake",
            enName = "Birthday Cake",
            bmName = "Kek Hari Jadi",
            emoji = "🎂",
            imageRes = R.drawable.thing_cake,
            strokeColor = Color(0xFFEC4899),
            playSound = { SoundEngine.playCelebrationFanfare() },
            strokes = listOf(
                // Stroke 0: Bottom cake tier
                sampleSegment(Offset(0.20f, 0.82f), Offset(0.80f, 0.82f), steps = 8) +
                    sampleSegment(Offset(0.80f, 0.82f), Offset(0.80f, 0.60f), steps = 6) +
                    sampleSegment(Offset(0.80f, 0.60f), Offset(0.20f, 0.60f), steps = 8) +
                    sampleSegment(Offset(0.20f, 0.60f), Offset(0.20f, 0.82f), steps = 6),
                // Stroke 1: Top cake tier with rounded frosting top
                sampleSegment(Offset(0.30f, 0.60f), Offset(0.30f, 0.42f), steps = 6) +
                    sampleCubic(Offset(0.30f, 0.42f), Offset(0.40f, 0.38f), Offset(0.60f, 0.38f), Offset(0.70f, 0.42f), steps = 10) +
                    sampleSegment(Offset(0.70f, 0.42f), Offset(0.70f, 0.60f), steps = 6),
                // Stroke 2: Birthday Candle
                sampleSegment(Offset(0.50f, 0.39f), Offset(0.50f, 0.24f), steps = 8),
                // Stroke 3: Teardrop Candle Flame
                sampleEllipse(0.50f, 0.17f, 0.045f, 0.065f, startDeg = 90f, sweepDeg = 360f, steps = 14)
            )
        )
    )
}
