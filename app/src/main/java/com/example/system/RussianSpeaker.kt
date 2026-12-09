package com.example.system

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class RussianSpeaker(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isReady = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val ruLocale = Locale("ru", "RU")
            val result = tts?.setLanguage(ruLocale)
            isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        if (!isReady || text.isBlank()) return
        tts?.setSpeechRate(if (slow) 0.72f else 0.96f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, text.hashCode().toString())
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
