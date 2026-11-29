package com.leximemo.dict.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.leximemo.dict.model.VoiceAccent
import java.util.Locale

class OfflineSpeechManager(context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    var isReady: Boolean = false
        private set

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true
            tts?.language = Locale.US
        }
    }

    fun speak(text: String, accent: VoiceAccent = VoiceAccent.US, slow: Boolean = false) {
        val engine = tts ?: return
        if (!isReady || text.isBlank()) return
        val locale = if (accent == VoiceAccent.UK) Locale.UK else Locale.US
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        engine.setSpeechRate(if (slow) 0.72f else 1.0f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "leximemo_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
