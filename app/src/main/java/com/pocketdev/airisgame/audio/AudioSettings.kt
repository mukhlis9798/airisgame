package com.pocketdev.airisgame.audio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketdev.airisgame.core.AppPreferences

/**
 * Global persisted audio state separating:
 * - Voice & Phonics (spoken words, letters, counting)
 * - Sound Effects & Fun (animals, vehicles, pops, xylophone, cheers)
 * - Background Music (gentle playful music box loop)
 */
object AudioSettings {
    private var _voiceVolume by mutableStateOf(1.0f)
    var voiceVolume: Float
        get() = _voiceVolume
        set(value) {
            val clamped = value.coerceIn(0.0f, 1.0f)
            _voiceVolume = clamped
            AppPreferences.setVoiceVolume(clamped)
        }

    private var _isVoiceMuted by mutableStateOf(false)
    var isVoiceMuted: Boolean
        get() = _isVoiceMuted
        set(value) {
            _isVoiceMuted = value
            AppPreferences.setVoiceMuted(value)
        }

    private var _sfxVolume by mutableStateOf(0.35f)
    var sfxVolume: Float
        get() = _sfxVolume
        set(value) {
            val clamped = value.coerceIn(0.0f, 1.0f)
            _sfxVolume = clamped
            AppPreferences.setSfxVolume(clamped)
        }

    private var _isSfxMuted by mutableStateOf(false)
    var isSfxMuted: Boolean
        get() = _isSfxMuted
        set(value) {
            _isSfxMuted = value
            AppPreferences.setSfxMuted(value)
        }

    private var _musicVolume by mutableStateOf(0.35f)
    var musicVolume: Float
        get() = _musicVolume
        set(value) {
            val clamped = value.coerceIn(0.0f, 1.0f)
            _musicVolume = clamped
            AppPreferences.setMusicVolume(clamped)
            SoundEngine.updateBackgroundMusicVolume()
        }

    private var _isMusicMuted by mutableStateOf(false)
    var isMusicMuted: Boolean
        get() = _isMusicMuted
        set(value) {
            _isMusicMuted = value
            AppPreferences.setMusicMuted(value)
            SoundEngine.updateBackgroundMusicVolume()
        }

    fun load() {
        _voiceVolume = AppPreferences.getVoiceVolume()
        _isVoiceMuted = AppPreferences.isVoiceMuted()
        _sfxVolume = AppPreferences.getSfxVolume()
        _isSfxMuted = AppPreferences.isSfxMuted()
        _musicVolume = AppPreferences.getMusicVolume()
        _isMusicMuted = AppPreferences.isMusicMuted()
    }

    val effectiveVoiceVolume: Float
        get() = if (isVoiceMuted) 0.0f else voiceVolume.coerceIn(0.0f, 1.0f)

    val effectiveSfxVolume: Float
        get() = if (isSfxMuted) 0.0f else sfxVolume.coerceIn(0.0f, 1.0f)

    val effectiveMusicVolume: Float
        get() = if (isMusicMuted) 0.0f else musicVolume.coerceIn(0.0f, 1.0f)

    fun toggleVoiceMute(): Boolean {
        isVoiceMuted = !isVoiceMuted
        return isVoiceMuted
    }

    fun toggleSfxMute(): Boolean {
        isSfxMuted = !isSfxMuted
        return isSfxMuted
    }

    fun toggleMusicMute(): Boolean {
        isMusicMuted = !isMusicMuted
        return isMusicMuted
    }

    val isAllMuted: Boolean
        get() = (isVoiceMuted || voiceVolume <= 0.01f) &&
                (isSfxMuted || sfxVolume <= 0.01f) &&
                (isMusicMuted || musicVolume <= 0.01f)
}
