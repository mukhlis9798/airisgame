# Airis World — Toddler & Preschool Early Learning App

[![Version](https://img.shields.io/badge/Version-1.3.5-ff5c6c.svg)](CHANGELOG.md)
[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0+-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20(Material%203)-blue.svg)](https://developer.android.com/jetpack/compose)

**Airis World** is a joyful, bilingual (**English & Bahasa Melayu**) early-learning app designed for toddlers and preschoolers (ages 1–5). Built with **Jetpack Compose (Material 3)** and **Kotlin**, it features rounded kid-friendly **Fredoka** typography, animated themed worlds, **724 offline warm Mommy neural voice clips**, real animal & vehicle audio, a Star Sticker Book, full portrait/landscape adaptive layouts, and native toddler safety pinning.

See [CHANGELOG.md](CHANGELOG.md) for the complete version history.

---

## Key Features & Activities (14 Screens)

### 1. Redesigned Joyful Home Hub
- **Hero Welcome Banner**: Airis's smiling photo with gentle bounce animation, **Golden Star counter** (opens Sticker Book), and **Quick Play**.
- **Category Filter Pills**: *All*, *Learn*, *Sounds*, and *Play*.
- **13 Custom Cartoon Vector Icons**: Cohesive, colorful, unmistakable toy-block tiles with tactile squish press feedback.
- **7 Animated World Backdrops**: Drifting clouds, twinkling sparkles, sun halo, and soft rolling hills across every screen.

### 2. Built-In Warm Mommy Neural Voices (724 Offline Clips!)
- **English**: `en-US-JennyNeural` (374 warm, gentle Mommy voice clips).
- **Bahasa Melayu**: `ms-MY-YasminNeural` (350 friendly Malaysian Mommy voice clips).
- Packaged uncompressed in `app/src/main/assets/voices/` with seamless Android TTS fallback for dynamic phrases.
- **3 Independent Audio Channels** (persisted via `SharedPreferences`):
  - **Voice & Learning**: Spoken words, phonics, **animals & vehicles**.
  - **Sound Effects**: **Pops, clicks & cheers** (soft default `35%`).
  - **Happy Music**: Gentle looping C-major music box melody with auto-ducking during speech.

### 3. Core Learning Games
- **ABC Phonics (`AbcScreen`)**: Full A–Z bilingual flashcards, real photos, Find Me quiz, and wiggle hint.
- **1 2 3 Numbers (`NumbersScreen`)**: Tap-to-count real photos with numbered badges (`1..10`), star rewards, and gentle **2.2s auto-advance**. Landscape uses a **2-pane split** (left `1–10` picker grid, right full-height counting stage).
- **Hijaiyah (`HijaiyahScreen`)**: Arabic letters with Fathah, Kasrah, and Dammah harakat vowels.
- **Trace ABC (`AbcDotsScreen`)**: Capital & lowercase A–Z on a square workbook board with **smooth mathematical Bezier/ellipse curves**, directional arrows, glowing numbered pucks, palm rejection, and **2.2s auto-advance**. Landscape uses a **2-pane split** with a 4-column A–Z grid.
- **Trace Things (`ThingsDotsScreen`)**: Flower, Cute Car, Teddy Bear, Floating Balloon, and Birthday Cake with smooth curves, spring-bounce reveal, matching sounds, and **2.4s auto-advance**.
- **Animal Safari (`AnimalsScreen`)**: 20 animals with crisp real-style photos (including upgraded duck, sheep, cow & tiger!) and preloaded low-latency `SoundPool` cries.
- **Vehicles (`TransportationScreen`)**: 13 vehicles with real photos and authentic sound effects.
- **Color Snap (`ColorMatchScreen`)**: 3 progressive rounds (3 primary, 4 secondary, 7 rainbow colors), **shuffled non-matching bottom row**, high-contrast white circle medallions, tap/drag magnetic snapping, and non-clipping horizontal pill cards in landscape.
- **Shapes Match (`ShapesScreen`)**: Star, Heart, Circle, Triangle, Square, and Diamond with adaptive landscape 2-pane layout.
- **Baby Xylophone (`XylophoneScreen`)**: 8-key polyphonic xylophone with Song Guide mode.
- **Pop Balloons (`BalloonsScreen`)**: Endless bilingual EN/BM floating balloons with bursts, haptics, and star rewards every 5 pops.
- **Surprise Eggs (`PeekabooScreen`)**: Tap 3 times to crack open 8 cute surprise friends.
- **Magic Draw Art Studio (`DrawingScreen`)**: Bitmap-cached 60/120fps canvas with **3 paper modes** (Paper, Chalk, Neon), **Undo (10 steps)**, Clear, **Glow brush**, Eraser, **Star/Heart/Flower/Smile stamps**, visual brush-size dot previews, and a **3-column Procreate-Kids layout in landscape**.
- **My Stickers (`StickersScreen`)**: Star Jar & 12 unlockable photo stickers with `"New Sticker!"` celebration banners.

---

## Safety, Persistence & Responsive UX
- **Adaptive Layouts**: 2-row readable headers on narrow portrait phones (no more truncated titles), 1-row sleek headers in landscape, `navigationBarsPadding()`, and sticky immersive mode.
- **Native Screen Pinning**: `startLockTask()` / `stopLockTask()` with a 3-second hold circular progress ring and Math Parent Gate.
- **Bedtime Timer**: Gentle night sky lullaby screen (Off, 15m, 30m, 45m, 60m) with a **Preview Bedtime Screen** button in Parent Settings.
- **Persistent Settings**: Language, Voice/SFX/Music volumes & mutes, TTS speed/pitch, and earned stars/stickers are saved automatically across restarts.

---

## Tech Stack
- **Language**: Kotlin 2.0+
- **UI**: Jetpack Compose (Material 3), bundled **Fredoka** static TTF font
- **Audio**: `SoundPool` (sub-15ms polyphony), bundled **edge-tts neural MP3 pack** (`en-US-JennyNeural` / `ms-MY-YasminNeural`), `MediaPlayer` music box loop with ducking, `TextToSpeech` fallback
- **Persistence**: `SharedPreferences` (`AppPreferences.kt`, `RewardManager.kt`)
- **Build Target**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 28`, `versionCode = 9`, `versionName = "1.3.5"`

## Building
```bash
./gradlew assembleDebug

# Output APK:
# app/build/outputs/apk/debug/app-debug.apk
# app/build/outputs/apk/debug/airisworld-v1.3.5.apk
```

---

## Dedicated to Airis
*Crafted with love to make early learning joyful, warm, and playful.*
