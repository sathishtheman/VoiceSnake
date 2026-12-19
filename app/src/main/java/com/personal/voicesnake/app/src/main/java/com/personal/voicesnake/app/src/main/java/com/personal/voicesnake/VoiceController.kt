
package com.personal.voicesnake

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceController(
    private val context: Context,
    private val onDirection: (String) -> Unit
) {

    private var recognizer: SpeechRecognizer? = null
    private var listening = false

    fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return

        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)

            recognizer?.setRecognitionListener(object : RecognitionListener {

                override fun onResults(results: Bundle?) {
                    val words = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )

                    words?.forEach { command ->
                        processCommand(command)
                    }

                    restartListening()
                }

                override fun onError(error: Int) {
                    restartListening()
                }

                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        listening = true
        restartListening()
    }

    private fun processCommand(text: String) {
        val command = text.lowercase()

        when {
            command.contains("up") || command.contains("மேலே") ->
                onDirection("UP")

            command.contains("down") || command.contains("கீழே") ->
                onDirection("DOWN")

            command.contains("left") || command.contains("இடது") ->
                onDirection("LEFT")

            command.contains("right") || command.contains("வலது") ->
                onDirection("RIGHT")
        }
    }

    private fun restartListening() {
        if (!listening) return

        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            }

            recognizer?.startListening(intent)
        } catch (_: Exception) {
        }
    }

    fun stopListening() {
        listening = false
        recognizer?.stopListening()
    }

    fun destroy() {
        listening = false
        recognizer?.destroy()
        recognizer = null
    }
}
