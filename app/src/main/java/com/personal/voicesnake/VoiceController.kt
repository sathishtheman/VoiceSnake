
package com.personal.voicesnake

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

class VoiceController(
    private val context: Context,
    private val onDirection: (String) -> Unit
) {

    private var recognizer: SpeechRecognizer? = null
    private var listening = false
    private var recognitionActive = false

    private val handler = Handler(Looper.getMainLooper())

    private val restartTask = Runnable {
        restartListening()
    }

    fun startListening() {
        if (listening) return

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            return
        }

        listening = true

        if (recognizer == null) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(context)

            recognizer?.setRecognitionListener(
                object : RecognitionListener {

                    override fun onResults(results: Bundle?) {
                        recognitionActive = false
                        processResults(results)
                        scheduleRestart()
                    }

                    override fun onPartialResults(
                        partialResults: Bundle?
                    ) {
                        processResults(partialResults)
                    }

                    override fun onError(error: Int) {
                        recognitionActive = false
                        scheduleRestart()
                    }

                    override fun onReadyForSpeech(params: Bundle?) {}

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {}

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {}

                    override fun onEvent(
                        eventType: Int,
                        params: Bundle?
                    ) {}
                }
            )
        }

        restartListening()
    }

    private fun processResults(results: Bundle?) {
        val words = results?.getStringArrayList(
            SpeechRecognizer.RESULTS_RECOGNITION
        ) ?: return

        words.forEach { command ->
            processCommand(command)
        }
    }

    private fun processCommand(text: String) {
        val command = text.lowercase().trim()

        when {
            Regex("\\bup\\b").containsMatchIn(command) ||
                    command.contains("மேலே") -> {
                onDirection("UP")
            }

            Regex("\\bdown\\b").containsMatchIn(command) ||
                    command.contains("கீழே") -> {
                onDirection("DOWN")
            }

            Regex("\\bleft\\b").containsMatchIn(command) ||
                    command.contains("இடது") -> {
                onDirection("LEFT")
            }

            Regex("\\bright\\b").containsMatchIn(command) ||
                    command.contains("வலது") -> {
                onDirection("RIGHT")
            }
        }
    }

    private fun scheduleRestart() {
        if (!listening) return

        handler.removeCallbacks(restartTask)
        handler.postDelayed(restartTask, 800)
    }

    private fun restartListening() {
        if (!listening || recognitionActive) return

        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )

                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "en-IN"
                )

                putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    true
                )
            }

            recognitionActive = true
            recognizer?.startListening(intent)

        } catch (e: Exception) {
            recognitionActive = false
            scheduleRestart()
        }
    }

    fun stopListening() {
        listening = false
        recognitionActive = false

        handler.removeCallbacks(restartTask)
        recognizer?.stopListening()
    }

    fun destroy() {
        stopListening()
        recognizer?.destroy()
        recognizer = null
    }
}
