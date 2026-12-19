package com.pocketdev.airisgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.pocketdev.airisgame.audio.AudioSettings
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.AppPreferences
import com.pocketdev.airisgame.core.BedtimeTimerManager
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.core.RewardManager
import com.pocketdev.airisgame.core.ScreenPinningManager
import com.pocketdev.airisgame.ui.components.BedtimeOverlay
import com.pocketdev.airisgame.ui.screens.AbcDotsScreen
import com.pocketdev.airisgame.ui.screens.AbcScreen
import com.pocketdev.airisgame.ui.screens.AnimalsScreen
import com.pocketdev.airisgame.ui.screens.BalloonsScreen
import com.pocketdev.airisgame.ui.screens.ColorMatchScreen
import com.pocketdev.airisgame.ui.screens.DrawingScreen
import com.pocketdev.airisgame.ui.screens.GameDestination
import com.pocketdev.airisgame.ui.screens.HijaiyahScreen
import com.pocketdev.airisgame.ui.screens.HomeScreen
import com.pocketdev.airisgame.ui.screens.NumbersScreen
import com.pocketdev.airisgame.ui.screens.ParentSettingsScreen
import com.pocketdev.airisgame.ui.screens.PeekabooScreen
import com.pocketdev.airisgame.ui.screens.ShapesScreen
import com.pocketdev.airisgame.ui.screens.StickersScreen
import com.pocketdev.airisgame.ui.screens.ThingsDotsScreen
import com.pocketdev.airisgame.ui.screens.TransportationScreen
import com.pocketdev.airisgame.ui.screens.XylophoneScreen
import com.pocketdev.airisgame.ui.theme.AirisGameTheme
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TextDark
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableImmersiveMode()

        // Load persisted preferences, language, audio levels & stickers before UI draws
        AppPreferences.init(this)
        LanguageManager.load()
        AudioSettings.load()
        RewardManager.load()

        ScreenPinningManager.onLockRequested = { enableScreenPinning() }
        ScreenPinningManager.onUnlockConfirmed = { disableScreenPinning() }

        // Initialize Speech and Sound Engines for clear toddler audio & gentle music loop
        SpeechEngine.init(this)
        SoundEngine.init(this)

        setContent {
            AirisGameTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AirisAppRoot()
                }
            }
        }
    }

    private fun enableImmersiveMode() {
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } catch (_: Exception) {}
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableImmersiveMode()
        }
    }

    fun enableScreenPinning() {
        try {
            startLockTask()
            ScreenPinningManager.isPinned = true
        } catch (_: Exception) {}
    }

    fun disableScreenPinning() {
        try {
            stopLockTask()
            ScreenPinningManager.isPinned = false
        } catch (_: Exception) {}
    }

    override fun onPause() {
        super.onPause()
        SoundEngine.pauseAll()
    }

    override fun onResume() {
        super.onResume()
        SoundEngine.resumeAll()
        enableImmersiveMode()
    }

    override fun onDestroy() {
        super.onDestroy()
        SpeechEngine.shutdown()
        SoundEngine.release()
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AirisAppRoot() {
    var currentScreen by remember { mutableStateOf(GameDestination.HOME) }
    val earnedSticker = RewardManager.lastEarnedSticker

    LaunchedEffect(earnedSticker) {
        if (earnedSticker != null) {
            SoundEngine.playCelebrationFanfare()
            delay(3800L)
            RewardManager.clearBanner()
        }
    }

    // Intercept back navigation when inside any sub-game
    BackHandler(enabled = currentScreen != GameDestination.HOME) {
        currentScreen = GameDestination.HOME
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                (fadeIn() + scaleIn(initialScale = 0.94f)) with
                        (fadeOut() + scaleOut(targetScale = 1.03f))
            }
        ) { destination ->
            when (destination) {
                GameDestination.HOME -> HomeScreen(onNavigate = { currentScreen = it })
                GameDestination.ABC -> AbcScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.NUMBERS -> NumbersScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.HIJAIYAH -> HijaiyahScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.COLOR_MATCH -> ColorMatchScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.ANIMALS -> AnimalsScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.TRANSPORTATION -> TransportationScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.ABC_DOTS -> AbcDotsScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.THINGS_DOTS -> ThingsDotsScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.BALLOONS -> BalloonsScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.SHAPES -> ShapesScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.XYLOPHONE -> XylophoneScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.PEEKABOO -> PeekabooScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.DRAWING -> DrawingScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.STICKERS -> StickersScreen(onBack = { currentScreen = GameDestination.HOME })
                GameDestination.PARENT_SETTINGS -> ParentSettingsScreen(onBack = { currentScreen = GameDestination.HOME })
            }
        }

        // Joyful Sticker Unlocked Toast Banner
        AnimatedVisibility(
            visible = earnedSticker != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            earnedSticker?.let { sticker ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(SunnyYellow)
                        .border(2.5.dp, Color.White, RoundedCornerShape(24.dp))
                        .clickable {
                            RewardManager.clearBanner()
                            currentScreen = GameDestination.STICKERS
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = sticker.imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (LanguageManager.isMalay()) "Pelekat Baharu!" else "New Sticker!",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                        Text(
                            text = if (LanguageManager.isMalay()) sticker.bmTitle else sticker.enTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Bedtime / Screen Time Limit Overlay
        if (BedtimeTimerManager.isBedtimeActive) {
            BedtimeOverlay()
        }
    }
}
