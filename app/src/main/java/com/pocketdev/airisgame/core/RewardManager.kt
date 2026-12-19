package com.pocketdev.airisgame.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketdev.airisgame.R

data class StickerItem(
    val id: String,
    val enTitle: String,
    val bmTitle: String,
    val imageRes: Int,
    val starsRequired: Int
)

/**
 * Simple toddler reward loop: playing and finishing mini-goals earns golden stars
 * that automatically unlock adorable stickers inside the Sticker Book.
 */
object RewardManager {
    var totalStars by mutableStateOf(0)
        private set

    var unlockedStickerIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var lastEarnedSticker by mutableStateOf<StickerItem?>(null)

    val catalog: List<StickerItem> = listOf(
        StickerItem("cat", "Happy Kitty", "Kucing Ceria", R.drawable.animal_cat, 1),
        StickerItem("apple", "Sweet Apple", "Epal Manis", R.drawable.thing_apple, 3),
        StickerItem("car", "Zoom Car", "Kereta Laju", R.drawable.vehicle_car, 5),
        StickerItem("cake", "Party Cake", "Kek Hari Jadi", R.drawable.thing_cake, 8),
        StickerItem("lion", "Brave Lion", "Singa Berani", R.drawable.animal_lion, 12),
        StickerItem("rocket", "Star Rocket", "Roket Bintang", R.drawable.vehicle_rocket, 16),
        StickerItem("icecream", "Yummy Scoop", "Aiskrim Sedap", R.drawable.thing_icecream, 20),
        StickerItem("elephant", "Big Friend", "Gajah Baik", R.drawable.animal_elephant, 25),
        StickerItem("balloon", "Sky Balloon", "Belon Terbang", R.drawable.thing_balloon, 30),
        StickerItem("penguin", "Waddle Pal", "Penguin Comel", R.drawable.animal_penguin, 36),
        StickerItem("teddy", "Cuddle Bear", "Beruang Comel", R.drawable.thing_teddy, 42),
        StickerItem("flower", "Sunny Bloom", "Bunga Ceria", R.drawable.thing_flower, 50)
    )

    fun load() {
        totalStars = AppPreferences.getTotalStars()
        unlockedStickerIds = AppPreferences.getUnlockedStickers()
    }

    fun awardStars(amount: Int = 1) {
        if (amount <= 0) return
        totalStars += amount
        AppPreferences.setTotalStars(totalStars)

        val currentUnlocked = unlockedStickerIds.toMutableSet()
        var newlyUnlocked: StickerItem? = null
        for (sticker in catalog) {
            if (totalStars >= sticker.starsRequired && !currentUnlocked.contains(sticker.id)) {
                currentUnlocked.add(sticker.id)
                newlyUnlocked = sticker
            }
        }
        if (newlyUnlocked != null) {
            unlockedStickerIds = currentUnlocked
            AppPreferences.setUnlockedStickers(currentUnlocked)
            lastEarnedSticker = newlyUnlocked
        }
    }

    fun clearBanner() {
        lastEarnedSticker = null
    }

    fun resetProgress() {
        totalStars = 0
        unlockedStickerIds = emptySet()
        lastEarnedSticker = null
        AppPreferences.setTotalStars(0)
        AppPreferences.setUnlockedStickers(emptySet())
    }
}
