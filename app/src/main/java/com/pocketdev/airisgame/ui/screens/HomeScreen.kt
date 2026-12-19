package com.pocketdev.airisgame.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdev.airisgame.R
import com.pocketdev.airisgame.audio.SoundEngine
import com.pocketdev.airisgame.audio.SpeechEngine
import com.pocketdev.airisgame.core.LanguageManager
import com.pocketdev.airisgame.core.RewardManager
import com.pocketdev.airisgame.ui.components.ActivityVectorIcon
import com.pocketdev.airisgame.ui.components.AppIconButton
import com.pocketdev.airisgame.ui.components.ConfettiOverlay
import com.pocketdev.airisgame.ui.components.HappyWorldBackdrop
import com.pocketdev.airisgame.ui.components.ParentGateDialog
import com.pocketdev.airisgame.ui.components.ToddlerAppHeader
import com.pocketdev.airisgame.ui.components.WorldTheme
import com.pocketdev.airisgame.ui.components.rememberConfettiState
import com.pocketdev.airisgame.ui.theme.BubblePink
import com.pocketdev.airisgame.ui.theme.CandyCoral
import com.pocketdev.airisgame.ui.theme.CoralShadow
import com.pocketdev.airisgame.ui.theme.DeepIndigo
import com.pocketdev.airisgame.ui.theme.FreshTeal
import com.pocketdev.airisgame.ui.theme.IndigoShadow
import com.pocketdev.airisgame.ui.theme.LavenderShadow
import com.pocketdev.airisgame.ui.theme.MagicLavender
import com.pocketdev.airisgame.ui.theme.MintFresh
import com.pocketdev.airisgame.ui.theme.MintShadow
import com.pocketdev.airisgame.ui.theme.OrangeShadow
import com.pocketdev.airisgame.ui.theme.PinkShadow
import com.pocketdev.airisgame.ui.theme.SkyShadow
import com.pocketdev.airisgame.ui.theme.SkyVibrant
import com.pocketdev.airisgame.ui.theme.SunnyYellow
import com.pocketdev.airisgame.ui.theme.TealShadow
import com.pocketdev.airisgame.ui.theme.TextDark
import com.pocketdev.airisgame.ui.theme.TextLight
import com.pocketdev.airisgame.ui.theme.WarmOrange
import com.pocketdev.airisgame.ui.theme.YellowShadow
import kotlin.random.Random

enum class GameDestination {
    HOME,
    ABC,
    NUMBERS,
    HIJAIYAH,
    COLOR_MATCH,
    ANIMALS,
    TRANSPORTATION,
    ABC_DOTS,
    THINGS_DOTS,
    BALLOONS,
    SHAPES,
    XYLOPHONE,
    PEEKABOO,
    DRAWING,
    STICKERS,
    PARENT_SETTINGS
}

enum class HomeCategory {
    ALL,
    LEARN,
    WORLD,
    PLAY
}

data class ActivityCardItem(
    val titleSupplier: () -> String,
    val subtitleSupplier: () -> String,
    val badgeText: String?,
    val imageRes: Int?,
    val bgColor: Color,
    val shadowColor: Color,
    val useDarkText: Boolean = false,
    val category: HomeCategory,
    val destination: GameDestination
)

@Composable
fun HomeScreen(
    onNavigate: (GameDestination) -> Unit
) {
    val confettiState = rememberConfettiState()
    var showParentGate by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(HomeCategory.ALL) }

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isCompact = screenWidth < 400
    val gridColumns = when {
        screenWidth >= 840 -> 4
        screenWidth >= 600 -> 3
        else -> 2
    }

    val activities = remember {
        listOf(
            ActivityCardItem(
                titleSupplier = { LanguageManager.abcTitle() },
                subtitleSupplier = { LanguageManager.abcSubtitle() },
                badgeText = "ABC",
                imageRes = R.drawable.thing_apple,
                bgColor = SkyVibrant,
                shadowColor = SkyShadow,
                category = HomeCategory.LEARN,
                destination = GameDestination.ABC
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.numbersTitle() },
                subtitleSupplier = { LanguageManager.numbersSubtitle() },
                badgeText = "123",
                imageRes = R.drawable.thing_ball,
                bgColor = FreshTeal,
                shadowColor = TealShadow,
                category = HomeCategory.LEARN,
                destination = GameDestination.NUMBERS
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.hijaiyahTitle() },
                subtitleSupplier = { LanguageManager.hijaiyahSubtitle() },
                badgeText = "ا ب ت",
                imageRes = null,
                bgColor = CandyCoral,
                shadowColor = CoralShadow,
                category = HomeCategory.LEARN,
                destination = GameDestination.HIJAIYAH
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.abcDotsTitle() },
                subtitleSupplier = { LanguageManager.abcDotsSubtitle() },
                badgeText = "A·a",
                imageRes = null,
                bgColor = DeepIndigo,
                shadowColor = IndigoShadow,
                category = HomeCategory.LEARN,
                destination = GameDestination.ABC_DOTS
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.thingsDotsTitle() },
                subtitleSupplier = { LanguageManager.thingsDotsSubtitle() },
                badgeText = null,
                imageRes = R.drawable.thing_cake,
                bgColor = BubblePink,
                shadowColor = PinkShadow,
                category = HomeCategory.LEARN,
                destination = GameDestination.THINGS_DOTS
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.animalsTitle() },
                subtitleSupplier = { LanguageManager.animalsSubtitle() },
                badgeText = null,
                imageRes = R.drawable.animal_cat,
                bgColor = WarmOrange,
                shadowColor = OrangeShadow,
                category = HomeCategory.WORLD,
                destination = GameDestination.ANIMALS
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.transportationTitle() },
                subtitleSupplier = { LanguageManager.transportationSubtitle() },
                badgeText = null,
                imageRes = R.drawable.vehicle_car,
                bgColor = SkyVibrant,
                shadowColor = SkyShadow,
                category = HomeCategory.WORLD,
                destination = GameDestination.TRANSPORTATION
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.xylophoneTitle() },
                subtitleSupplier = { LanguageManager.xylophoneSubtitle() },
                badgeText = "Do Re",
                imageRes = null,
                bgColor = MagicLavender,
                shadowColor = LavenderShadow,
                category = HomeCategory.WORLD,
                destination = GameDestination.XYLOPHONE
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.colorMatchTitle() },
                subtitleSupplier = { LanguageManager.colorMatchSubtitle() },
                badgeText = null,
                imageRes = R.drawable.thing_balloon,
                bgColor = SunnyYellow,
                shadowColor = YellowShadow,
                useDarkText = true,
                category = HomeCategory.PLAY,
                destination = GameDestination.COLOR_MATCH
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.shapesTitle() },
                subtitleSupplier = { LanguageManager.shapesSubtitle() },
                badgeText = "★ ● ▲",
                imageRes = null,
                bgColor = MintFresh,
                shadowColor = MintShadow,
                useDarkText = true,
                category = HomeCategory.PLAY,
                destination = GameDestination.SHAPES
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.balloonsTitle() },
                subtitleSupplier = { LanguageManager.balloonsSubtitle() },
                badgeText = null,
                imageRes = R.drawable.thing_icecream,
                bgColor = CandyCoral,
                shadowColor = CoralShadow,
                category = HomeCategory.PLAY,
                destination = GameDestination.BALLOONS
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.peekabooTitle() },
                subtitleSupplier = { LanguageManager.peekabooSubtitle() },
                badgeText = null,
                imageRes = R.drawable.animal_chicken,
                bgColor = SunnyYellow,
                shadowColor = YellowShadow,
                useDarkText = true,
                category = HomeCategory.PLAY,
                destination = GameDestination.PEEKABOO
            ),
            ActivityCardItem(
                titleSupplier = { LanguageManager.drawingTitle() },
                subtitleSupplier = { LanguageManager.drawingSubtitle() },
                badgeText = null,
                imageRes = R.drawable.thing_flower,
                bgColor = BubblePink,
                shadowColor = PinkShadow,
                category = HomeCategory.PLAY,
                destination = GameDestination.DRAWING
            )
        )
    }

    val filteredActivities = remember(selectedCategory, activities) {
        if (selectedCategory == HomeCategory.ALL) activities
        else activities.filter { it.category == selectedCategory }
    }

    HappyWorldBackdrop(theme = WorldTheme.SUNNY_PARK) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Clean, non-crowded utility header (title moves into the joyful hero card below on compact phones)
            ToddlerAppHeader(
                title = LanguageManager.appTitle(),
                subtitle = LanguageManager.appSubtitle(),
                onBack = null,
                showTitleInHeader = !isCompact,
                actionSlot = {
                    AppIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Parent Settings",
                        size = if (isCompact) 40.dp else 44.dp,
                        iconSize = if (isCompact) 20.dp else 22.dp,
                        onClick = {
                            SoundEngine.playSparkle()
                            showParentGate = true
                        }
                    )
                }
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Greeting Banner featuring Airis's big joyful photo + Star Jar + Surprise Play
                item(span = { GridItemSpan(gridColumns) }) {
                    HeroWelcomeBanner(
                        totalStars = RewardManager.totalStars,
                        onOpenStickers = {
                            SoundEngine.playSparkle()
                            onNavigate(GameDestination.STICKERS)
                        },
                        onQuickPlay = {
                            SoundEngine.playCelebrationFanfare()
                            val randomGame = activities[Random.nextInt(activities.size)]
                            SpeechEngine.speak(randomGame.titleSupplier())
                            onNavigate(randomGame.destination)
                        }
                    )
                }

                // Gentle Malay TTS missing hint (only shown in BM mode if voice pack missing)
                if (LanguageManager.isMalay() && SpeechEngine.isInitialized && !SpeechEngine.isMalayTtsAvailable) {
                    item(span = { GridItemSpan(gridColumns) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.88f))
                                .border(1.5.dp, WarmOrange.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Tip: Buka Tetapan Ibu Bapa untuk muat turun suara Bahasa Melayu.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Colorful Category Filter Pills
                item(span = { GridItemSpan(gridColumns) }) {
                    CategoryFilterBar(
                        selected = selectedCategory,
                        onSelect = {
                            SoundEngine.playPop()
                            selectedCategory = it
                        }
                    )
                }

                // Toy-Block Activity Tiles
                items(filteredActivities) { item ->
                    val title = item.titleSupplier()
                    val subtitle = item.subtitleSupplier()

                    ActivityTile(
                        title = title,
                        subtitle = subtitle,
                        destination = item.destination,
                        bgColor = item.bgColor,
                        shadowColor = item.shadowColor,
                        useDarkText = item.useDarkText,
                        onClick = {
                            SoundEngine.playBoing()
                            SpeechEngine.speak(title)
                            onNavigate(item.destination)
                        }
                    )
                }
            }
        }

        ConfettiOverlay(state = confettiState)

        if (showParentGate) {
            ParentGateDialog(
                onDismiss = { showParentGate = false },
                onSuccess = {
                    showParentGate = false
                    onNavigate(GameDestination.PARENT_SETTINGS)
                }
            )
        }
    }
}

@Composable
private fun HeroWelcomeBanner(
    totalStars: Int,
    onOpenStickers: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()
    val avatarBounce by infiniteTransition.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val bannerBrush = Brush.horizontalGradient(
        listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFF8DB)
        )
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Soft shadow base
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 5.dp)
                .background(Color(0xFF90CDF4).copy(alpha = 0.45f), RoundedCornerShape(28.dp))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(bannerBrush)
                .border(2.5.dp, Color.White, RoundedCornerShape(28.dp))
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Big smiling Airis photo
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .offset(y = avatarBounce.dp)
                    .clip(CircleShape)
                    .background(SunnyYellow)
                    .border(3.5.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.airis_avatar),
                    contentDescription = "Airis",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = LanguageManager.greeting(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    lineHeight = 22.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Stars / Sticker Book Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(SunnyYellow)
                            .border(1.5.dp, YellowShadow.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .clickable { onOpenStickers() }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$totalStars",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }

                    // Surprise Play Button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(CandyCoral)
                            .clickable { onQuickPlay() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = LanguageManager.heroBadge(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterBar(
    selected: HomeCategory,
    onSelect: (HomeCategory) -> Unit
) {
    val chips = listOf(
        Triple(HomeCategory.ALL, LanguageManager.sectionAll(), SkyVibrant),
        Triple(HomeCategory.LEARN, LanguageManager.sectionLearn(), CandyCoral),
        Triple(HomeCategory.WORLD, LanguageManager.sectionWorld(), WarmOrange),
        Triple(HomeCategory.PLAY, LanguageManager.sectionPlay(), FreshTeal)
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(chips) { (category, label, accent) ->
            val isSelected = selected == category
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) accent else Color.White.copy(alpha = 0.90f))
                    .border(
                        width = if (isSelected) 2.dp else 1.5.dp,
                        color = if (isSelected) Color.White else Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else TextDark
                )
            }
        }
    }
}

@Composable
private fun ActivityTile(
    title: String,
    subtitle: String,
    destination: GameDestination,
    bgColor: Color,
    shadowColor: Color,
    useDarkText: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 460f)
    )
    val shadowOffset = if (isPressed) 2.dp else 6.dp
    val contentColor = if (useDarkText) TextDark else TextLight

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                onClick()
            }
            .semantics { contentDescription = "$title game" },
        contentAlignment = Alignment.Center
    ) {
        // 3D Toy-block bottom bevel shadow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = shadowOffset)
                .background(shadowColor, RoundedCornerShape(26.dp))
        )

        // Main glossy toy surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .background(bgColor)
                .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
        ) {
            // Subtle decorative bubbles + glossy sheen
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = size.width * 0.30f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = size.width * 0.22f,
                    center = Offset(size.width * 0.08f, size.height * 0.88f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Cohesive custom cartoon vector icon inside crisp white medallion
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.96f))
                        .border(2.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ActivityVectorIcon(
                        destination = destination,
                        iconSize = 58.dp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
