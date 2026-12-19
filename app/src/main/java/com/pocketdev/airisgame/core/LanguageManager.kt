package com.pocketdev.airisgame.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class AppLanguage(val code: String, val label: String, val shortCode: String) {
    EN("en", "English", "EN"),
    BM("ms", "B. Melayu", "BM")
}

object LanguageManager {
    private var _currentLanguage by mutableStateOf(AppLanguage.EN)
    var currentLanguage: AppLanguage
        get() = _currentLanguage
        set(value) {
            _currentLanguage = value
            AppPreferences.setLanguageCode(value.code)
        }

    fun load() {
        val code = AppPreferences.getLanguageCode()
        _currentLanguage = if (code == AppLanguage.BM.code) AppLanguage.BM else AppLanguage.EN
    }

    fun toggleLanguage(): AppLanguage {
        currentLanguage = if (currentLanguage == AppLanguage.EN) AppLanguage.BM else AppLanguage.EN
        return currentLanguage
    }

    fun isMalay(): Boolean = currentLanguage == AppLanguage.BM

    // Home UI Strings
    fun appTitle(): String = "Airis World"
    fun appSubtitle(): String = if (isMalay()) "Bermain & Belajar" else "Toddler Play & Learn"
    fun greeting(): String = if (isMalay()) "Hai Airis! Jom main & belajar!" else "Hi Airis! Let's play & learn!"
    fun heroBadge(): String = if (isMalay()) "Seronok!" else "Play Time!"
    fun stickersTitle(): String = if (isMalay()) "Buku Pelekat" else "My Stickers"
    fun stickersSubtitle(): String = if (isMalay()) "Bintang & Hadiah!" else "Stars & Rewards!"

    // Home Sections
    fun sectionAll(): String = if (isMalay()) "Semua" else "All"
    fun sectionLearn(): String = if (isMalay()) "Belajar" else "Learn"
    fun sectionWorld(): String = if (isMalay()) "Bunyi & Dunia" else "Sounds"
    fun sectionPlay(): String = if (isMalay()) "Main & Cipta" else "Play"

    // Activity Titles & Subtitles
    fun abcTitle(): String = if (isMalay()) "Huruf ABC" else "ABC Phonics"
    fun abcSubtitle(): String = if (isMalay()) "Kenal Huruf & Bunyi!" else "Phonics & Words!"

    fun numbersTitle(): String = if (isMalay()) "1 2 3 Nombor" else "1 2 3 Numbers"
    fun numbersSubtitle(): String = if (isMalay()) "Kira & Sentuh!" else "Count & Learn!"

    fun hijaiyahTitle(): String = "ا ب ت Hijaiyah"
    fun hijaiyahSubtitle(): String = if (isMalay()) "Belajar Baris!" else "Arabic & Harakat!"

    fun colorMatchTitle(): String = if (isMalay()) "Padanan Warna" else "Color Snap"
    fun colorMatchSubtitle(): String = if (isMalay()) "Tarik & Padan!" else "Drag & Snap!"

    fun animalsTitle(): String = if (isMalay()) "Haiwan Comel" else "Animal Safari"
    fun animalsSubtitle(): String = if (isMalay()) "Dengar & Sentuh!" else "Hear & Tap!"

    fun transportationTitle(): String = if (isMalay()) "Kenderaan" else "Vehicles"
    fun transportationSubtitle(): String = if (isMalay()) "Bunyi & Roda!" else "Sounds & Wheels!"

    fun abcDotsTitle(): String = if (isMalay()) "Titik ABC" else "Trace ABC"
    fun abcDotsSubtitle(): String = if (isMalay()) "Huruf Besar & Kecil" else "A–Z & a–z!"

    fun thingsDotsTitle(): String = if (isMalay()) "Titik Comel" else "Trace Things"
    fun thingsDotsSubtitle(): String = if (isMalay()) "Kek, Kereta & Bunga!" else "Cake, Car & Fun!"

    fun balloonsTitle(): String = if (isMalay()) "Belon Ceria" else "Pop Balloons"
    fun balloonsSubtitle(): String = if (isMalay()) "1, 2, 3 Letup!" else "1, 2, 3 Pop!"

    fun shapesTitle(): String = if (isMalay()) "Bentuk & Warna" else "Shapes Match"
    fun shapesSubtitle(): String = if (isMalay()) "Padan Bentuk!" else "Find the Shape!"

    fun xylophoneTitle(): String = if (isMalay()) "Xilofon Ceria" else "Xylophone"
    fun xylophoneSubtitle(): String = if (isMalay()) "Main Muzik!" else "Make Music!"

    fun peekabooTitle(): String = if (isMalay()) "Telur Kejutan" else "Surprise Eggs"
    fun peekabooSubtitle(): String = if (isMalay()) "Cak-Cak!" else "Tap & Hatch!"

    fun drawingTitle(): String = if (isMalay()) "Lukisan Ajaib" else "Magic Draw"
    fun drawingSubtitle(): String = if (isMalay()) "Warna & Cop!" else "Paint & Stamps!"

    // Button & Audio Dialog Labels
    fun goBack(): String = if (isMalay()) "Kembali" else "Go back"
    fun findMe(): String = if (isMalay()) "Cari Saya" else "Find Me"
    fun finding(): String = if (isMalay()) "Mencari..." else "Finding!"
    fun songGuide(): String = if (isMalay()) "Panduan Lagu" else "Song Guide"
    fun again(): String = if (isMalay()) "Semula" else "Again"
    fun clear(): String = if (isMalay()) "Padam" else "Clear"

    // Sound Controls Dialog
    fun audioDialogTitle(): String = if (isMalay()) "Kawalan Audio" else "Sound & Music"
    fun voiceVolumeLabel(): String = if (isMalay()) "Suara & Haiwan" else "Voice & Learning"
    fun voiceVolumeSub(): String = if (isMalay()) "Huruf, nombor, haiwan & kenderaan" else "Words, phonics, animals & vehicles"
    fun sfxVolumeLabel(): String = if (isMalay()) "Kesan Bunyi" else "Sound Effects"
    fun sfxVolumeSub(): String = if (isMalay()) "Letupan, klik & sorakan ceria" else "Pops, clicks & cheers only"
    fun musicVolumeLabel(): String = if (isMalay()) "Muzik Latar Ceria" else "Happy Music"
    fun musicVolumeSub(): String = if (isMalay()) "Melodi kotak muzik yang lembut" else "Gentle looping music box melody"
    fun testVoiceBtn(): String = if (isMalay()) "Uji Suara" else "Test Voice"
    fun testSfxBtn(): String = if (isMalay()) "Uji Bunyi" else "Test Sound"
    fun doneBtn(): String = if (isMalay()) "Selesai" else "Done"

    // Connect-the-Dots Options
    fun capitalLetters(): String = if (isMalay()) "Huruf Besar" else "Capital (A-Z)"
    fun smallLetters(): String = if (isMalay()) "Huruf Kecil" else "Small (a-z)"
}
