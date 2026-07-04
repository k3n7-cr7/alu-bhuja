package com.example.qbuv4p.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.preference.PreferenceManager
import java.util.Locale
import android.os.Bundle

class TTSManager(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private val prefs = PreferenceManager.getDefaultSharedPreferences(context)

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            updateSettings()
        }
    }

    fun updateSettings() {
        if (!isInitialized) return

        val languageCode = prefs.getString("pref_language", "en") ?: "en"
        val locale = if (languageCode == "hi") Locale("hi", "IN") else Locale.US
        
        tts?.language = locale
        
        val speed = prefs.getInt("pref_speech_speed", 10) / 10f
        tts?.setSpeechRate(speed)
    }

    fun speak(text: String) {
        if (!isInitialized) return

        updateSettings()
        
        val volume = prefs.getInt("pref_speech_volume", 10) / 10f
        val params = Bundle()
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
        
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "AwajSewaUtterance")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        isInitialized = false
    }
}
