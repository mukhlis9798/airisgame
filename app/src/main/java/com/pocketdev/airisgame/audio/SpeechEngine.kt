package com.pocketdev.airisgame.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketdev.airisgame.core.AppPreferences
import com.pocketdev.airisgame.core.LanguageManager
import org.json.JSONObject
import java.util.Locale

object SpeechEngine {
    private var appContext: Context? = null
    private var tts: TextToSpeech? = null
    private var voicePlayer: MediaPlayer? = null

    private val enVoiceMap = HashMap<String, String>()
    private val bmVoiceMap = HashMap<String, String>()

    var isInitialized by mutableStateOf(false)
        private set

    var isNeuralPackReady by mutableStateOf(false)
        private set

    var isMalayTtsAvailable by mutableStateOf(false)
        private set

    var isArabicTtsAvailable by mutableStateOf(false)
        private set

    var pitch: Float = 1.06f
        set(value) {
            field = value
            AppPreferences.setSpeechPitch(value)
            tts?.setPitch(value)
        }

    var speechRate: Float = 0.92f
        set(value) {
            field = value
            AppPreferences.setSpeechRate(value)
            tts?.setSpeechRate(value)
        }

    fun init(context: Context) {
        appContext = context.applicationContext
        pitch = AppPreferences.getSpeechPitch()
        speechRate = AppPreferences.getSpeechRate()
        loadNeuralManifest(context.applicationContext)

        if (tts != null) return
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                tts?.let { engine ->
                    verifyLocales(engine)
                    applyLanguage(engine)
                    engine.setPitch(pitch)
                    engine.setSpeechRate(speechRate)
                }
            }
        }
    }

    private fun loadNeuralManifest(context: Context) {
        if (enVoiceMap.isNotEmpty() || bmVoiceMap.isNotEmpty()) return
        try {
            val jsonText = context.assets.open("voices/manifest.json").bufferedReader().use { it.readText() }
            val root = JSONObject(jsonText)
            root.optJSONObject("en")?.let { enObj ->
                val keys = enObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    enVoiceMap[k] = enObj.getString(k)
                }
            }
            root.optJSONObject("bm")?.let { bmObj ->
                val keys = bmObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    bmVoiceMap[k] = bmObj.getString(k)
                }
            }
            isNeuralPackReady = enVoiceMap.isNotEmpty() || bmVoiceMap.isNotEmpty()
        } catch (_: Exception) {
            isNeuralPackReady = false
        }
    }

    private fun verifyLocales(engine: TextToSpeech) {
        try {
            val msLocale = Locale("ms", "MY")
            val msStatus = engine.isLanguageAvailable(msLocale)
            isMalayTtsAvailable = (msStatus >= TextToSpeech.LANG_AVAILABLE)

            val arLocale = Locale("ar")
            val arStatus = engine.isLanguageAvailable(arLocale)
            isArabicTtsAvailable = (arStatus >= TextToSpeech.LANG_AVAILABLE)
        } catch (_: Exception) {
            isMalayTtsAvailable = false
            isArabicTtsAvailable = false
        }
    }

    fun openInstallTtsDataIntent(context: Context) {
        try {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        } catch (_: Exception) {}
    }

    private fun applyLanguage(engine: TextToSpeech) {
        val targetLocale = if (LanguageManager.isMalay()) {
            val msLocale = Locale("ms", "MY")
            val avail = engine.isLanguageAvailable(msLocale)
            if (avail >= TextToSpeech.LANG_AVAILABLE) {
                msLocale
            } else {
                val idLocale = Locale("id", "ID")
                if (engine.isLanguageAvailable(idLocale) >= TextToSpeech.LANG_AVAILABLE) idLocale else Locale.getDefault()
            }
        } else {
            Locale.US
        }
        try {
            engine.setLanguage(targetLocale)
            val voices = engine.voices
            if (!voices.isNullOrEmpty()) {
                val matching = voices.filter {
                    it.locale.language == targetLocale.language &&
                        !it.features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
                }
                val best = matching
                    .sortedWith(
                        compareByDescending<android.speech.tts.Voice> { it.locale.country == targetLocale.country }
                            .thenByDescending { it.quality }
                            .thenBy { it.latency }
                    )
                    .firstOrNull()
                if (best != null) {
                    engine.voice = best
                }
            }
        } catch (_: Exception) {}
    }

    private fun cleanForSpeech(raw: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < raw.length) {
            val cp = raw.codePointAt(i)
            val charCount = Character.charCount(cp)
            val isEmoji = (cp in 0x1F300..0x1FAFF) || (cp in 0x2600..0x27BF) || (cp == 0xFE0F)
            if (!isEmoji) {
                sb.appendCodePoint(cp)
            }
            i += charCount
        }
        return sb.toString().replace(Regex("\\s+"), " ").trim()
    }

    private fun normKey(raw: String): String {
        return cleanForSpeech(raw)
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun tryPlayNeuralAsset(text: String, volume: Float): Boolean {
        val ctx = appContext ?: return false
        val key = normKey(text)
        if (key.isEmpty()) return false

        val primaryMap = if (LanguageManager.isMalay()) bmVoiceMap else enVoiceMap
        val assetPath = primaryMap[key] ?: return false

        return try {
            stopNeuralPlayer()
            tts?.stop()
            val afd = ctx.assets.openFd(assetPath)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(volume, volume)
                setOnCompletionListener { player ->
                    try {
                        player.release()
                    } catch (_: Exception) {}
                    if (voicePlayer === player) voicePlayer = null
                }
                prepare()
                start()
            }
            voicePlayer = mp
            SoundEngine.duckBackgroundMusicBriefly(2600L)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun stopNeuralPlayer() {
        try {
            voicePlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {}
        voicePlayer = null
    }

    fun setMuted(muted: Boolean) {
        AudioSettings.isVoiceMuted = muted
        if (muted) {
            stop()
        }
    }

    fun isMuted(): Boolean = AudioSettings.isVoiceMuted

    fun speak(text: String, flush: Boolean = true) {
        val volume = AudioSettings.effectiveVoiceVolume
        if (volume <= 0.01f) return

        // Prefer bundled warm neural human voice MP3 (en-US-AnaNeural / ms-MY-YasminNeural)
        if (tryPlayNeuralAsset(text, volume)) return

        // Fallback to tuned Android TTS for dynamic phrases
        if (!isInitialized) return
        try {
            if (flush) stopNeuralPlayer()
            tts?.let { engine ->
                applyLanguage(engine)
                val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
                }
                val cleanText = cleanForSpeech(text)
                if (cleanText.isEmpty()) return
                engine.speak(cleanText, queueMode, params, "AIRIS_TTS_${System.currentTimeMillis()}")
                SoundEngine.duckBackgroundMusicBriefly()
            }
        } catch (_: Exception) {}
    }

    fun speakArabic(arabicText: String, fallbackPhonetic: String = arabicText) {
        val volume = AudioSettings.effectiveVoiceVolume
        if (volume <= 0.01f || !isInitialized) return
        try {
            stopNeuralPlayer()
            tts?.let { engine ->
                val arLocale = Locale("ar")
                val hasAr = engine.isLanguageAvailable(arLocale) >= TextToSpeech.LANG_AVAILABLE
                val toSpeak = if (hasAr) {
                    engine.setLanguage(arLocale)
                    arabicText
                } else {
                    applyLanguage(engine)
                    fallbackPhonetic
                }
                val params = Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
                }
                engine.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, params, "AIRIS_AR_${System.currentTimeMillis()}")
                SoundEngine.duckBackgroundMusicBriefly()
            }
        } catch (_: Exception) {}
    }

    fun stop() {
        stopNeuralPlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun shutdown() {
        stopNeuralPlayer()
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isInitialized = false
        } catch (_: Exception) {}
    }
}
