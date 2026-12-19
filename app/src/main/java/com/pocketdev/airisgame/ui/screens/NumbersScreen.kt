package com.pocketdev.airisgame.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.R
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.core.RewardManager
import com.pocketdev.airisgame.ui.components.AppIconButton
import com.pocketdev.airisgame.ui.components.ConfettiOverlay
import com.pocketdev.airisgame.ui.components.HappyWorldBackdrop
import com.pocketdev.airisgame.ui.components.RealImageOrEmoji
import com.pocketdev.airisgame.ui.components.ToddlerAppHeader
import com.pocketdev.airisgame.ui.components.WorldTheme
import com.pocketdev.airisgame.ui.components.rememberConfettiState
import com.pocketdev.airisgame.ui.theme.BubblePink
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.CoralShadow
import com.pocketdev.airisgame.ui.theme.FreshTeal
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.MintFresh
import com.pocketdev.airisgame.ui.theme.MintShadow
import com.pocketdev.airisgame.ui.theme.PinkShadow
import com.pocketdev.airisgame.ui.theme.SkyGradient
import com.pocketdev.airisgame.ui.theme.SkyShadow
import com.pocketdev.airisgame.ui.theme.SkyVibrant
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import com.pocketdev.airisgame.ui.theme.WarmOrange
import com.pocketdev.airisgame.ui.theme.YellowShadow

data class NumberItem(
    val number: Int,
    val wordEn: String,
    val wordBm: String,
    val emoji: String,
    val imageRes: Int?,
    val itemNameEn: String,
    val itemNameBm: String,
    val color: Color,
    val shadowColor: Color
)

@Composable
fun NumbersScreen(onBack: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val confettiState = rememberConfettiState()

    val numbersList = remember {
        listOf(
            NumberItem(1, "One", "Satu", "☀️", R.drawable.thing_flower, "Flower", "Bunga", CandyCoral, CoralShadow),
            NumberItem(2, "Two", "Dua", "🐱", R.drawable.animal_cat, "Cats", "Kucing", WarmOrange, CoralShadow),
            NumberItem(3, "Three", "Tiga", "🍎", R.drawable.thing_apple, "Apples", "Epal", SunnyYellow, YellowShadow),
            NumberItem(4, "Four", "Empat", "🚗", R.drawable.vehicle_car, "Cars", "Kereta", MintFresh, MintShadow),
            NumberItem(5, "Five", "Lima", "⚽", R.drawable.thing_ball, "Balls", "Bola", SkyVibrant, SkyShadow),
            NumberItem(6, "Six", "Enam", "🐟", R.drawable.animal_fish, "Fish", "Ikan", FreshTeal, SkyShadow),
            NumberItem(7, "Seven", "Tujuh", "🎈", R.drawable.thing_balloon, "Balloons", "Belon", MagicLavender, Color(0xFF7C4DFF)),
            NumberItem(8, "Eight", "Lapan", "🦆", R.drawable.animal_duck, "Ducks", "Itik", BubblePink, PinkShadow),
            NumberItem(9, "Nine", "Sembilan", "🍌", R.drawable.thing_banana, "Bananas", "Pisang", SunnyYellow, YellowShadow),
            NumberItem(10, "Ten", "Sepuluh", "🐝", R.drawable.animal_bee, "Bees", "Lebah", CandyCoral, CoralShadow)
        )
    }

    val malayNumberWords = listOf(
        "Satu", "Dua", "Tiga", "Empat", "Lima",
        "Enam", "Tujuh", "Lapan", "Sembilan", "Sepuluh"
    )
    val englishNumberWords = listOf(
        "One", "Two", "Three", "Four", "Five",
        "Six", "Seven", "Eight", "Nine", "Ten"
    )

    var selectedIndex by remember { mutableStateOf(0) }
    val currentItem = numbersList[selectedIndex]
    val config = LocalConfiguration.current
    val isLandscape = config.screenWidthDp > config.screenHeightDp

    // Track which items have been counted/tapped (index -> counted order 1..N)
    val countedMap = remember(selectedIndex) { mutableStateMapOf<Int, Int>() }
    var celebrationPlayed by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, LanguageManager.currentLanguage) {
        celebrationPlayed = false
        val isMalay = LanguageManager.isMalay()
        val numWord = if (isMalay) currentItem.wordBm else currentItem.wordEn
        val itemWord = if (isMalay) currentItem.itemNameBm else currentItem.itemNameEn
        val speech = if (isMalay)
            "Nombor $numWord! Jom kita kira $itemWord!"
        else
            "Number $numWord! Let's count $itemWord!"
        SpeechEngine.speak(speech)
    }

    // Gently auto-advance to next number 2.2s after finishing (selector strip stays available!)
    LaunchedEffect(celebrationPlayed, selectedIndex) {
        if (celebrationPlayed) {
            kotlinx.coroutines.delay(2200L)
            selectedIndex = (selectedIndex + 1) % numbersList.size
        }
    }

    HappyWorldBackdrop(theme = WorldTheme.SUNNY_PARK) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            ToddlerAppHeader(
                title = LanguageManager.numbersTitle(),
                subtitle = LanguageManager.numbersSubtitle(),
                onBack = onBack,
                actionSlot = {
                    AppIconButton(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = LanguageManager.again(),
                        size = 44.dp,
                        iconSize = 22.dp,
                        onClick = {
                            SoundEngine.playSparkle()
                            countedMap.clear()
                            celebrationPlayed = false
                        }
                    )
                }
            )

            // Responsive body: 2-pane split in landscape (left ~30% number + picker, right ~70% countable grid!)
            val numberHeroCard: @Composable (Modifier) -> Unit = { mod ->
                Card(
                    modifier = mod,
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconButton(
                            icon = Icons.Rounded.ArrowBack,
                            contentDescription = "Previous Number",
                            size = if (isLandscape) 38.dp else 46.dp,
                            iconSize = if (isLandscape) 20.dp else 24.dp,
                            onClick = {
                                if (selectedIndex > 0) {
                                    SoundEngine.playBoing()
                                    selectedIndex--
                                }
                            }
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${currentItem.number}",
                                fontSize = if (isLandscape) 52.sp else 62.sp,
                                fontWeight = FontWeight.Black,
                                color = currentItem.color,
                                lineHeight = if (isLandscape) 52.sp else 62.sp
                            )
                            Text(
                                text = if (LanguageManager.isMalay()) currentItem.wordBm else currentItem.wordEn,
                                fontSize = if (isLandscape) 16.sp else 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )
                        }
                        AppIconButton(
                            icon = Icons.Rounded.ArrowForward,
                            contentDescription = "Next Number",
                            size = if (isLandscape) 38.dp else 46.dp,
                            iconSize = if (isLandscape) 20.dp else 24.dp,
                            onClick = {
                                if (selectedIndex < numbersList.size - 1) {
                                    SoundEngine.playBoing()
                                    selectedIndex++
                                }
                            }
                        )
                    }
                }
            }

            val instructionText = if (LanguageManager.isMalay())
                "Kira semua ${currentItem.itemNameBm}! (${countedMap.size} / ${currentItem.number})"
            else
                "Count all the ${currentItem.itemNameEn}! (${countedMap.size} / ${currentItem.number})"

            val countableStage: @Composable (Modifier) -> Unit = { mod ->
                Box(
                    modifier = mod
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color.White.copy(alpha = 0.68f))
                        .padding(if (isLandscape) 10.dp else 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val totalItems = currentItem.number
                    val itemsPerRow = when {
                        totalItems <= 3 -> totalItems
                        totalItems <= 6 -> 3
                        totalItems <= 8 -> 4
                        else -> 5
                    }
                    val rowCount = (totalItems + itemsPerRow - 1) / itemsPerRow
                    val badgeSize = if (isLandscape) {
                        when {
                            totalItems <= 3 -> 88.dp
                            totalItems <= 6 -> 74.dp
                            else -> 64.dp
                        }
                    } else {
                        if (totalItems <= 4) 84.dp else 64.dp
                    }

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isLandscape) {
                            Text(
                                text = instructionText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                textAlign = TextAlign.Center
                            )
                        }
                        for (r in 0 until rowCount) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val startIdx = r * itemsPerRow
                                val endIdx = minOf(startIdx + itemsPerRow, totalItems)
                                for (i in startIdx until endIdx) {
                                    val countedOrder = countedMap[i]
                                    val isCounted = countedOrder != null

                                    val itemScale by animateFloatAsState(
                                        targetValue = if (isCounted) 1.12f else 1.0f,
                                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 450f)
                                    )

                                    Box(
                                        modifier = Modifier
                                            .size(badgeSize)
                                            .scale(itemScale)
                                            .clickable {
                                                if (!isCounted) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    val currentCountedTotal = countedMap.size + 1
                                                    countedMap[i] = currentCountedTotal
                                                    SoundEngine.playPop()

                                                    val countWord = if (LanguageManager.isMalay()) {
                                                        malayNumberWords.getOrElse(currentCountedTotal - 1) { "$currentCountedTotal" }
                                                    } else {
                                                        englishNumberWords.getOrElse(currentCountedTotal - 1) { "$currentCountedTotal" }
                                                    }
                                                    SpeechEngine.speak(countWord)

                                                    if (currentCountedTotal == currentItem.number && !celebrationPlayed) {
                                                        celebrationPlayed = true
                                                        RewardManager.awardStars(1)
                                                        SoundEngine.playCelebrationFanfare()
                                                        confettiState.spawn(350f, 350f, 60)
                                                        val finalCheer = if (LanguageManager.isMalay())
                                                            "Hebat Airis! Ada ${currentItem.number} ${currentItem.itemNameBm}!"
                                                        else
                                                            "Awesome Airis! There are ${currentItem.number} ${currentItem.itemNameEn}!"
                                                        SpeechEngine.speak(finalCheer)
                                                    }
                                                } else {
                                                    SoundEngine.playSparkle()
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(if (isCounted) currentItem.color.copy(alpha = 0.28f) else Color.White)
                                                .border(
                                                    width = if (isCounted) 3.dp else 2.dp,
                                                    color = if (isCounted) currentItem.color else Color(0xFFCBD5E1),
                                                    shape = CircleShape
                                                )
                                                .padding(4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            RealImageOrEmoji(
                                                imageRes = currentItem.imageRes,
                                                emoji = currentItem.emoji,
                                                emojiSize = if (totalItems <= 4) 38.sp else 28.sp,
                                                cornerRadius = 999.dp,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        if (countedOrder != null) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(currentItem.color)
                                                    .border(2.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$countedOrder",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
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
                    // LEFT SIDEBAR (~30%): Hero Number + 2x5 Number Picker Grid
                    Column(
                        modifier = Modifier
                            .weight(0.30f)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        numberHeroCard(Modifier.fillMaxWidth().weight(0.54f))

                        // Compact 2x5 grid of numbers 1-10
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.46f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.72f))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf(0..4, 5..9).forEach { range ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    for (idx in range) {
                                        val item = numbersList[idx]
                                        val isSelected = idx == selectedIndex
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) item.color else Color.White)
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) item.shadowColor else Color(0xFFCBD5E1),
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    SoundEngine.playSparkle()
                                                    selectedIndex = idx
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${item.number}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else TextDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // RIGHT STAGE (~70%): Spacious un-squished countable items!
                    countableStage(Modifier.weight(0.70f).fillMaxSize())
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                numberHeroCard(
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(vertical = 8.dp, horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = instructionText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                countableStage(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    itemsIndexed(numbersList) { idx, item ->
                        val isSelected = idx == selectedIndex
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) item.color else Color.White.copy(alpha = 0.85f))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.5.dp,
                                    color = if (isSelected) item.shadowColor else Color(0xFFCBD5E1),
                                    shape = CircleShape
                                )
                                .clickable {
                                    SoundEngine.playSparkle()
                                    selectedIndex = idx
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${item.number}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else TextDark
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        ConfettiOverlay(state = confettiState)
    }
}
