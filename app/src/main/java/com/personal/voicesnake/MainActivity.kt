
package com.personal.voicesnake

import android.app.AlertDialog
import android.widget.EditText

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.setPadding

class MainActivity : ComponentActivity() {
private val prefs by lazy {
    getSharedPreferences("VoiceSnakeData", MODE_PRIVATE)
}

private var playerName = "Player"
private var highScore = 0
    private lateinit var scoreText: TextView
    private lateinit var statusText: TextView
    private lateinit var playerText: TextView
private lateinit var highScoreText: TextView
    private lateinit var gameView: SnakeGameView
    private var voiceController: VoiceController? = null

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                startVoiceControl()
            } else {
                statusText.text = "Voice permission denied. Use touch controls."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
playerName = prefs.getString("player_name", "Player") ?: "Player"
highScore = prefs.getInt("high_score", 0)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(16)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "🐍 VOICE SNAKE"
            textSize = 28f
            setTextColor(0xFF00E676.toInt())
            gravity = Gravity.CENTER
        }
playerText = TextView(this).apply {
    text = "Player: $playerName"
    textSize = 18f
    setTextColor(0xFFFFFFFF.toInt())
    gravity = Gravity.CENTER
}

highScoreText = TextView(this).apply {
    text = "🏆 Best Score: $highScore"
    textSize = 18f
    setTextColor(0xFFFFD700.toInt())
    gravity = Gravity.CENTER
}
        scoreText = TextView(this).apply {
            text = "Score: 0"
            textSize = 22f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Starting voice control..."
            textSize = 14f
            setTextColor(0xFF80CBC4.toInt())
            gravity = Gravity.CENTER
        }

        
gameView = SnakeGameView(this) {
    runOnUiThread {
        scoreText.text = "Score: $it"

        if (it > highScore) {
            highScore = it

            prefs.edit()
                .putInt("high_score", highScore)
                .apply()

            highScoreText.text = "🏆 Best Score: $highScore"
        }
    }
}

        root.addView(title)
root.addView(playerText)
root.addView(scoreText)
root.addView(highScoreText)
        root.addView(statusText)

        root.addView(
            gameView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        
val controls = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
}

fun createArrowButton(
    symbol: String,
    direction: String
): Button {
    return Button(this).apply {
        text = symbol
        textSize = 24f
        setOnClickListener {
            gameView.changeDirection(direction)
        }
    }
}

val topRow = LinearLayout(this).apply {
    gravity = Gravity.CENTER
}
topRow.addView(createArrowButton("⬆️", "UP"))

val middleRow = LinearLayout(this).apply {
    gravity = Gravity.CENTER
}
middleRow.addView(createArrowButton("⬅️", "LEFT"))
middleRow.addView(createArrowButton("➡️", "RIGHT"))

val bottomRow = LinearLayout(this).apply {
    gravity = Gravity.CENTER
}
bottomRow.addView(createArrowButton("⬇️", "DOWN"))

controls.addView(topRow)
controls.addView(middleRow)
controls.addView(bottomRow)

        root.addView(controls)
val playerButton = Button(this).apply {
    text = "👤 CHANGE PLAYER NAME"
    setOnClickListener {
        showPlayerNameDialog()
    }
}

root.addView(playerButton)
        val restartButton = Button(this).apply {
            text = "🔄 RESTART GAME"
            setOnClickListener {
                recreate()
            }
        }

        root.addView(restartButton)

        setContentView(root)

        checkMicrophonePermission()
    }

private fun showPlayerNameDialog() {
    val input = EditText(this).apply {
        setText(playerName)
        hint = "Enter your name"
    }

    AlertDialog.Builder(this)
        .setTitle("🐍 Player Name")
        .setMessage("Enter your player name")
        .setView(input)
        .setPositiveButton("Save") { _, _ ->
            val name = input.text.toString().trim()

            if (name.isNotEmpty()) {
                playerName = name

                prefs.edit()
                    .putString("player_name", playerName)
                    .apply()

                playerText.text = "Player: $playerName"
            }
        }
        .setNegativeButton("Cancel", null)
        .show()
}

    private fun checkMicrophonePermission() {
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startVoiceControl()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startVoiceControl() {
        voiceController = VoiceController(this) { direction ->
            runOnUiThread {
                gameView.changeDirection(direction)
                statusText.text = "🎤 Voice: $direction"
            }
        }

        voiceController?.startListening()
        statusText.text = "🎤 Listening... Say Up, Down, Left or Right"
    }

    override fun onDestroy() {
        voiceController?.destroy()
        voiceController = null
        super.onDestroy()
    }
}
