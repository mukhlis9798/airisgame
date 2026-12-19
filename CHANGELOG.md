# Changelog

All notable changes to **Airis World** are documented in this file.

## [v1.3.5] - 2026-12-19

### Added
- **Warm Bilingual Mommy Neural Voice Pack (724 offline MP3 clips)**
  - English (`en-US-JennyNeural`, 374 clips) and Bahasa Melayu (`ms-MY-YasminNeural`, 350 clips) bundled uncompressed in `assets/voices/` with automatic Android TTS fallback.
  - Covers A–Z phonics & quizzes, 1–10 counting & cheers, all 20 animals, 13 vehicles, 7 colors & Color Snap prompts, 6 shapes, 5 Trace Things, 8 Surprise Eggs, 18 Balloon labels, 12 Stickers, greetings, and Bedtime.
- **Joyful Kids Design Overhaul**
  - Bundled static **Fredoka** rounded display font (`Medium`, `SemiBold`, `Bold`).
  - Added **7 animated themed world backdrops** (`HappyWorldBackdrop`) with drifting clouds, twinkling sparkles, sun halo, and soft rolling hills.
  - Redesigned **Home Hub** with Airis's bouncing hero banner, Golden Star counter, Quick Play button, category filter pills (*All*, *Learn*, *Sounds*, *Play*), and **13 custom cartoon vector icons**.
  - Added **Star Jar & Sticker Book** (`StickersScreen`) with 12 unlockable stickers and floating `"New Sticker!"` celebration toast.
  - Added gentle looping **C-major music box background track** with auto-ducking during speech and its own volume slider.
  - Added **SharedPreferences persistence** (`AppPreferences`) for language, Voice/SFX/Music volumes & mutes, TTS tuning, and stars/stickers.
- **Magic Draw Art Studio Overhaul**
  - Added 3 paper modes (**Paper**, **Chalk**, **Neon**), **Undo (10 steps)**, **Clear**, **Magic Glow brush**, **Eraser**, **Star / Heart / Flower / Smile stamps**, and visual brush-size dot previews.
- **Auto-Advance Learning Flow**
  - Numbers (1–10), Trace ABC, and Trace Things gently auto-advance **2.2–2.4s** after completion while keeping selectors always tappable.
- **4 Upgraded Real-Style Animal Photos**
  - Replaced broken/mismatched `duck`, `sheep`, `cow`, and `tiger` images with bright, accurate 400×400 flashcard photos.

### Changed & Fixed
- **Proper App Versioning**: Bumped `versionCode = 9`, `versionName = "1.3.5"` and displayed live version info in Parent Settings (previously stuck at `1.0`).
- **Audio Channel Separation**: Animal & vehicle sounds now follow **Voice & Learning** volume; pops, clicks & cheers stay on **Sound Effects** with a gentler default (`35%`).
- **Smooth Curved Tracing Engine**:
  - Locked **Trace ABC** & **Trace Things** onto centered square boards (`aspectRatio(1f)`) with smooth mathematical curves (`sampleEllipse`, `sampleCubic`, `sampleSegment`), pill guide lanes, directional arrows, and glowing numbered pucks.
  - Fixed mixed-language `"A untuk Apple!"` banner in English mode.
- **Color Snap Polish**: Guaranteed derangement shuffle so draggable cards never start directly below their matching basket, added crisp white circle medallions, dark text on yellow, and fixed **landscape card text clipping** (`Kuning`, `Merah`, `Biru`) using horizontal pill layout in landscape.
- **Full Responsive Landscape & Tablet Layouts**:
  - **2-pane split layouts** in landscape for Numbers (`1–10` grid + full-height counting stage), Trace ABC (`A–Z` 4-col grid + huge canvas), Trace Things (vertical list + huge canvas), and Shapes Match (target left + 3 full-height choices right).
  - **3-column art studio** layout in landscape for Magic Draw.
  - **Adaptive Header**: 2-row header in portrait on phones (no more `Ani...` truncation!), sleek 1-row header in landscape to maximize play space.
  - Added `navigationBarsPadding()` bottom safe insets across all screens.
- **Bilingual Balloons**: Balloon pop voiceovers now speak both EN and BM names.

---

## [v1.2.0] - Previous Release
- Unified non-overlapping header layout and notch/status bar insets with sticky immersive mode.
- Native App Pinning (`startLockTask` / `stopLockTask`) with 3-second hold circular progress ring and Math Parent Gate.
- Initial overhaul of ABC & Things tracing and SoundPool preloading.

## [v1.1.0]
- Added Numbers (1–10), Bedtime Timer, Palm Rejection, Bitmap-cached Drawing Slate, and SoundPool audio engine.

## [v1.0.0]
- Initial release with 7-color Rainbow Snap, ABC Phonics, Hijaiyah, Animal Safari, Vehicles, Pop Balloons, Shapes Match, Xylophone, Surprise Eggs, and Magic Draw.
