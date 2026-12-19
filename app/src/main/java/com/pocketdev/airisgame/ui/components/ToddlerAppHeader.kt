package com.pocketdev.airisgame.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.R
import com.pocketdev.airisgame.audio.AudioSettings
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.core.ScreenPinningManager
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.TextDark

/**
 * Universal toddler header available at the top of ALL screens.
 * Uses a clean 2-row layout on phones when actionSlot is present so screen titles
 * like "Animal Safari" and "Surprise Eggs" NEVER truncate to "Ani..."!
 */
@Composable
fun ToddlerAppHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    showTitleInHeader: Boolean = true,
    actionSlot: (@Composable RowScope.() -> Unit)? = null
) {
    var showAudioDialog by remember { mutableStateOf(false) }
    val config = LocalConfiguration.current
    val screenWidth = config.screenWidthDp
    val isTablet = screenWidth >= 600
    val isLandscape = screenWidth > config.screenHeightDp
    val isCompact = screenWidth < 400
    val gap = if (isCompact) 6.dp else 8.dp
    val btnSize = if (isTablet && !isLandscape) 46.dp else if (isCompact || isLandscape) 40.dp else 44.dp

    // Use spacious 2-row header in portrait on phones when there's an action button or long title.
    // In landscape, single-row saves vertical height and has plenty of width!
    val useTwoRows = !isLandscape && !isTablet && onBack != null && showTitleInHeader && (actionSlot != null || title.length > 12)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = if (isCompact) 12.dp else 16.dp, vertical = 6.dp)
    ) {
        if (useTwoRows) {
            // ROW 1: Back button on left, utility controls on right — tons of breathing room!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppBackButton(
                    onBack = {
                        SoundEngine.playBoing()
                        onBack?.invoke()
                    },
                    size = btnSize,
                    iconSize = 20.dp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    ModernLanguageToggle()

                    HeaderSoundButton(
                        isAllMuted = AudioSettings.isAllMuted,
                        buttonSize = btnSize,
                        onClick = {
                            SoundEngine.playPop()
                            showAudioDialog = true
                        }
                    )

                    ToddlerLockIndicator(
                        isPinned = ScreenPinningManager.isPinned,
                        onLockRequested = { ScreenPinningManager.lock() },
                        onUnlockConfirmed = { ScreenPinningManager.unlock() },
                        buttonSize = btnSize
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ROW 2: Full crisp Title + Subtitle on left, screen action button(s) on right!
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = if (isCompact) 20.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (actionSlot != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        actionSlot.invoke(this)
                    }
                }
            }
        } else {
            // Single-row layout (used on Home, tablets, or short-title screens without extra actions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    if (onBack != null) {
                        AppBackButton(
                            onBack = {
                                SoundEngine.playBoing()
                                onBack()
                            },
                            size = btnSize,
                            iconSize = if (isTablet) 24.dp else 20.dp
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(btnSize)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, Color(0xFFFFD43B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.airis_avatar),
                                contentDescription = "Airis Avatar",
                                modifier = Modifier
                                    .size(btnSize - 4.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }

                    if (showTitleInHeader) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = title,
                                fontSize = if (isTablet) 22.sp else if (isCompact) 17.sp else 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitle != null && !isCompact) {
                                Text(
                                    text = subtitle,
                                    fontSize = if (isTablet) 12.sp else 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextDark.copy(alpha = 0.65f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(gap))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(gap)
                ) {
                    actionSlot?.invoke(this)

                    ModernLanguageToggle()

                    HeaderSoundButton(
                        isAllMuted = AudioSettings.isAllMuted,
                        buttonSize = btnSize,
                        onClick = {
                            SoundEngine.playPop()
                            showAudioDialog = true
                        }
                    )

                    ToddlerLockIndicator(
                        isPinned = ScreenPinningManager.isPinned,
                        onLockRequested = { ScreenPinningManager.lock() },
                        onUnlockConfirmed = { ScreenPinningManager.unlock() },
                        buttonSize = btnSize
                    )
                }
            }
        }
    }

    if (showAudioDialog) {
        AudioControlDialog(
            onDismiss = { showAudioDialog = false }
        )
    }
}

@Composable
private fun HeaderSoundButton(
    isAllMuted: Boolean,
    buttonSize: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f)
    )

    Box(
        modifier = Modifier
            .size(buttonSize)
            .scale(scale)
            .clip(CircleShape)
            .background(if (isAllMuted) Color(0xFFFFF0F0) else Color.White.copy(alpha = 0.96f))
            .border(1.5.dp, if (isAllMuted) CandyCoral.copy(alpha = 0.5f) else Color(0xFFE2E8F0), CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick()
            }
            .semantics { contentDescription = "Sound and Music Settings" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(21.dp)) {
            val w = size.width
            val h = size.height
            val speakerPath = Path().apply {
                moveTo(w * 0.14f, h * 0.36f)
                lineTo(w * 0.34f, h * 0.36f)
                lineTo(w * 0.56f, h * 0.16f)
                lineTo(w * 0.56f, h * 0.84f)
                lineTo(w * 0.34f, h * 0.64f)
                lineTo(w * 0.14f, h * 0.64f)
                close()
            }
            val iconColor = if (isAllMuted) CandyCoral else TextDark
            drawPath(speakerPath, color = iconColor)

            if (isAllMuted) {
                drawLine(
                    color = CandyCoral,
                    start = Offset(w * 0.70f, h * 0.32f),
                    end = Offset(w * 0.95f, h * 0.68f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = CandyCoral,
                    start = Offset(w * 0.95f, h * 0.32f),
                    end = Offset(w * 0.70f, h * 0.68f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            } else {
                val waveStroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = iconColor,
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(w * 0.42f, h * 0.30f),
                    size = Size(w * 0.30f, h * 0.40f),
                    style = waveStroke
                )
                drawArc(
                    color = iconColor,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(w * 0.47f, h * 0.14f),
                    size = Size(w * 0.46f, h * 0.72f),
                    style = waveStroke
                )
            }
        }
    }
}
