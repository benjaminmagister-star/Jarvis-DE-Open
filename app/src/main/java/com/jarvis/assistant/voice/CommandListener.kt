package com.jarvis.assistant.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.jarvis.assistant.router.AlternativePicker
import com.jarvis.assistant.router.FastCommandRouter
import com.jarvis.assistant.router.MemoryIntentParser
import com.jarvis.assistant.tasks.TaskControl

/** One-shot transcription of what the user says after the wake word. Must be used on the main thread. */
class CommandListener(private val context: Context) {
    private var recognizer: SpeechRecognizer? = null

    fun isOfflineAvailable(): Boolean = Build.VERSION.SDK_INT >= 31 &&
        SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    fun listen(onResult: (String?) -> Unit) = listen(null, onResult = onResult)

    /**
     * [language] is a BCP-47 tag such as "hi-IN". Google's Hindi recognizer also understands Hinglish (English words
     * inside Hindi sentences) and may answer in Devanagari or Roman letters; the command router accepts both.
     */
    fun listen(language: String?, offlineOnly: Boolean = false, onResult: (String?) -> Unit) {
        cancel()
        val r = try {
            if (offlineOnly) {
                if (Build.VERSION.SDK_INT < 31 || !isOfflineAvailable()) { onResult(null); return }
                SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            } else {
                if (!SpeechRecognizer.isRecognitionAvailable(context)) { onResult(null); return }
                SpeechRecognizer.createSpeechRecognizer(context)
            }
        } catch (_: Exception) { onResult(null); return }
        recognizer = r
        var delivered = false
        fun deliver(text: String?) {
            if (delivered || recognizer !== r) return
            delivered = true
            r.destroy()
            if (recognizer === r) recognizer = null
            onResult(text)
        }
        r.setRecognitionListener(object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                // Google returns several guesses. Take the first one Jarvis can act on, not just the first one.
                val alternatives = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                deliver(
                    AlternativePicker.pick(alternatives) { text ->
                        FastCommandRouter.parse(text) != null || MemoryIntentParser.parse(text) != null || TaskControl.parse(text) != null
                    },
                )
            }
            override fun onError(error: Int) = deliver(null)
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            // The same pause as offline listening: a breath between the steps of one request doesn't end it.
            .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, VoiceInput.END_OF_SPEECH_MS)
            .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, VoiceInput.END_OF_SPEECH_MS)
        if (language != null) {
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language)
        }
        if (offlineOnly) intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        try { r.startListening(intent) } catch (_: Exception) { deliver(null) }
    }

    fun cancel() {
        recognizer?.destroy()
        recognizer = null
    }
}
