package com.jorge.runcoach.mobile

import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import java.util.Locale

/**
 * Recebe os conselhos do relógio e fala via TTS,
 * abaixando a música (audio ducking) enquanto fala.
 */
class CoachListenerService : WearableListenerService(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private lateinit var audioManager: AudioManager
    private var focusRequest: AudioFocusRequest? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale("pt", "BR")
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) = releaseFocus()
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = releaseFocus()
            })
            ttsReady = true
        }
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path != "/runcoach/advice" || !ttsReady) return

        val phrase = when (String(event.data)) {
            "SPEED_UP" -> "Acelera o ritmo"
            "SLOW_DOWN" -> "Diminui o ritmo"
            "ON_PACE" -> "Bom ritmo, mantém assim"
            else -> return
        }

        requestFocusWithDucking()
        tts.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "coach")
    }

    private fun requestFocusWithDucking() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .build()
            .also { audioManager.requestAudioFocus(it) }
    }

    private fun releaseFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    override fun onDestroy() {
        tts.shutdown()
        super.onDestroy()
    }
}
