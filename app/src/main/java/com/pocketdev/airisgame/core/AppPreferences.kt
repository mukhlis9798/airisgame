package com.pocketdev.airisgame.core

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight local persistence using SharedPreferences so language, audio levels,
 * speech tuning, and Airis's earned stars/stickers survive app restarts.
 */
object AppPreferences {
    private const val PREFS_NAME = "airis_world_prefs"

    private const val KEY_LANGUAGE = "language_code"
    private const val KEY_VOICE_VOLUME = "voice_volume"
    private const val KEY_VOICE_MUTED = "voice_muted"
    private const val KEY_SFX_VOLUME = "sfx_volume_v2"
    private const val KEY_SFX_MUTED = "sfx_muted"
    private const val KEY_MUSIC_VOLUME = "music_volume"
    private const val KEY_MUSIC_MUTED = "music_muted"
    private const val KEY_SPEECH_RATE = "speech_rate"
    private const val KEY_SPEECH_PITCH = "speech_pitch"
    private const val KEY_STARS = "total_stars"
    private const val KEY_STICKERS = "unlocked_stickers"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getLanguageCode(): String = prefs?.getString(KEY_LANGUAGE, AppLanguage.EN.code) ?: AppLanguage.EN.code
    fun setLanguageCode(code: String) {
        prefs?.edit()?.putString(KEY_LANGUAGE, code)?.apply()
    }

    fun getVoiceVolume(): Float = prefs?.getFloat(KEY_VOICE_VOLUME, 1.0f) ?: 1.0f
    fun setVoiceVolume(v: Float) {
        prefs?.edit()?.putFloat(KEY_VOICE_VOLUME, v)?.apply()
    }

    fun isVoiceMuted(): Boolean = prefs?.getBoolean(KEY_VOICE_MUTED, false) ?: false
    fun setVoiceMuted(muted: Boolean) {
        prefs?.edit()?.putBoolean(KEY_VOICE_MUTED, muted)?.apply()
    }

    fun getSfxVolume(): Float = prefs?.getFloat(KEY_SFX_VOLUME, 0.35f) ?: 0.35f
    fun setSfxVolume(v: Float) {
        prefs?.edit()?.putFloat(KEY_SFX_VOLUME, v)?.apply()
    }

    fun isSfxMuted(): Boolean = prefs?.getBoolean(KEY_SFX_MUTED, false) ?: false
    fun setSfxMuted(muted: Boolean) {
        prefs?.edit()?.putBoolean(KEY_SFX_MUTED, muted)?.apply()
    }

    fun getMusicVolume(): Float = prefs?.getFloat(KEY_MUSIC_VOLUME, 0.35f) ?: 0.35f
    fun setMusicVolume(v: Float) {
        prefs?.edit()?.putFloat(KEY_MUSIC_VOLUME, v)?.apply()
    }

    fun isMusicMuted(): Boolean = prefs?.getBoolean(KEY_MUSIC_MUTED, false) ?: false
    fun setMusicMuted(muted: Boolean) {
        prefs?.edit()?.putBoolean(KEY_MUSIC_MUTED, muted)?.apply()
    }

    fun getSpeechRate(): Float = prefs?.getFloat(KEY_SPEECH_RATE, 0.92f) ?: 0.92f
    fun setSpeechRate(rate: Float) {
        prefs?.edit()?.putFloat(KEY_SPEECH_RATE, rate)?.apply()
    }

    fun getSpeechPitch(): Float = prefs?.getFloat(KEY_SPEECH_PITCH, 1.06f) ?: 1.06f
    fun setSpeechPitch(pitch: Float) {
        prefs?.edit()?.putFloat(KEY_SPEECH_PITCH, pitch)?.apply()
    }

    fun getTotalStars(): Int = prefs?.getInt(KEY_STARS, 0) ?: 0
    fun setTotalStars(stars: Int) {
        prefs?.edit()?.putInt(KEY_STARS, stars)?.apply()
    }

    fun getUnlockedStickers(): Set<String> =
        prefs?.getStringSet(KEY_STICKERS, emptySet())?.toSet() ?: emptySet()

    fun setUnlockedStickers(ids: Set<String>) {
        prefs?.edit()?.putStringSet(KEY_STICKERS, ids)?.apply()
    }
}
