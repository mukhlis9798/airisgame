package com.pocketdev.airisgame.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.R
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.BedtimeTimerManager
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.SunnyYellow

@Composable
fun BedtimeOverlay() {
    var showParentUnlockGate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        SoundEngine.playLullabyMelody()
        val prompt = if (LanguageManager.isMalay())
            "Masa bermain sudah tamat. Jom rehat dan tidur, Airis!"
        else
            "Playtime is finished. Time to rest and sleep, Airis!"
        SpeechEngine.speak(prompt)
    }

    val infiniteTransition = rememberInfiniteTransition()
    val moonScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400),
            repeatMode = RepeatMode.Reverse
        )
    )

    HappyWorldBackdrop(theme = WorldTheme.NIGHT_SKY) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .scale(moonScale)
                    .clip(CircleShape)
                    .background(SunnyYellow.copy(alpha = 0.18f))
                    .border(3.dp, SunnyYellow.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.thing_teddy),
                    contentDescription = "Sleepy Bear",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(106.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (LanguageManager.isMalay()) "Masa Untuk Tidur & Rehat" else "Bedtime & Sweet Dreams",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = SunnyYellow,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (LanguageManager.isMalay())
                    "Tahniah Airis! Hari ini hebat sangat bermain & belajar. Sekarang masa untuk rehat. Selamat malam!"
                else
                    "Great job today, Airis! You learned and played so well. Now it's time to rest your eyes. Good night!",
                fontSize = 16.sp,
                color = Color(0xFFE9ECEF),
                textAlign = TextAlign.Center,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(34.dp))

            ToddlerButton(
                text = if (LanguageManager.isMalay()) "Ibu Bapa: Buka Kunci" else "Parent: Unlock Timer",
                buttonColor = MagicLavender,
                shadowColor = Color(0xFF4C1D95),
                height = 50.dp,
                onClick = {
                    showParentUnlockGate = true
                }
            )
        }
    }

    if (showParentUnlockGate) {
        ParentMathGateDialog(
            title = if (LanguageManager.isMalay()) "Buka Kunci Masa Tidur" else "Unlock Bedtime Timer",
            onDismiss = { showParentUnlockGate = false },
            onSuccess = {
                showParentUnlockGate = false
                BedtimeTimerManager.turnOff()
            }
        )
    }
}
