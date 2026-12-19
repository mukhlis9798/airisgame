package com.pocketdev.airisgame.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.core.RewardManager
import com.pocketdev.airisgame.core.StickerItem
import com.pocketdev.airisgame.ui.components.ConfettiOverlay
import com.pocketdev.airisgame.ui.components.HappyWorldBackdrop
import com.pocketdev.airisgame.ui.components.ToddlerAppHeader
import com.pocketdev.airisgame.ui.components.WorldTheme
import com.pocketdev.airisgame.ui.components.rememberConfettiState
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import com.pocketdev.airisgame.ui.theme.YellowShadow

@Composable
fun StickersScreen(onBack: () -> Unit) {
    val confettiState = rememberConfettiState()
    val config = LocalConfiguration.current
    val gridColumns = when {
        config.screenWidthDp >= 840 -> 4
        config.screenWidthDp >= 600 -> 3
        else -> 2
    }
    val stars = RewardManager.totalStars
    val unlocked = RewardManager.unlockedStickerIds

    HappyWorldBackdrop(theme = WorldTheme.MAGIC_STAGE) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            ToddlerAppHeader(
                title = LanguageManager.stickersTitle(),
                subtitle = LanguageManager.stickersSubtitle(),
                onBack = onBack
            )

            // Star Jar Counter Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.94f))
                    .border(2.dp, SunnyYellow, RoundedCornerShape(24.dp))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SunnyYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (LanguageManager.isMalay()) "$stars Bintang Emas" else "$stars Golden Stars",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = if (LanguageManager.isMalay())
                                "${unlocked.size}/${RewardManager.catalog.size} pelekat dibuka!"
                            else
                                "${unlocked.size}/${RewardManager.catalog.size} stickers unlocked!",
                            fontSize = 13.sp,
                            color = TextDark.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(RewardManager.catalog) { sticker ->
                    val isUnlocked = unlocked.contains(sticker.id)
                    StickerCard(
                        sticker = sticker,
                        isUnlocked = isUnlocked,
                        onTap = {
                            if (isUnlocked) {
                                SoundEngine.playCelebrationFanfare()
                                val name = if (LanguageManager.isMalay()) sticker.bmTitle else sticker.enTitle
                                SpeechEngine.speak(name)
                                confettiState.spawn(400f, 500f, 25)
                            } else {
                                SoundEngine.playPop()
                                val msg = if (LanguageManager.isMalay())
                                    "Kumpul ${sticker.starsRequired} bintang untuk buka pelekat ini!"
                                else
                                    "Collect ${sticker.starsRequired} stars to unlock this sticker!"
                                SpeechEngine.speak(msg)
                            }
                        }
                    )
                }
            }
        }

        ConfettiOverlay(state = confettiState)
    }
}

@Composable
private fun StickerCard(
    sticker: StickerItem,
    isUnlocked: Boolean,
    onTap: () -> Unit
) {
    var popped by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (popped) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        finishedListener = { popped = false }
    )

    val title = if (LanguageManager.isMalay()) sticker.bmTitle else sticker.enTitle

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(if (isUnlocked) Color.White else Color.White.copy(alpha = 0.55f))
            .border(
                width = if (isUnlocked) 2.5.dp else 1.5.dp,
                color = if (isUnlocked) SunnyYellow else MagicLavender.copy(alpha = 0.35f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable {
                popped = true
                onTap()
            }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(if (isUnlocked) Color(0xFFFFF8DB) else Color(0xFFE2E8F0)),
            contentAlignment = Alignment.Center
        ) {
            if (isUnlocked) {
                Image(
                    painter = painterResource(id = sticker.imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = sticker.imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(CircleShape)
                        .alpha(0.18f)
                )
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = TextDark.copy(alpha = 0.6f),
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isUnlocked) TextDark else TextDark.copy(alpha = 0.55f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isUnlocked) SunnyYellow.copy(alpha = 0.35f) else Color(0xFFF1F5F9))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = if (isUnlocked) YellowShadow else Color.Gray,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = if (isUnlocked) (if (LanguageManager.isMalay()) "Dibuka!" else "Unlocked!") else "${sticker.starsRequired}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) TextDark else Color.Gray
            )
        }
    }
}
