
package com.personal.voicesnake

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.setPadding
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var scoreText: TextView
    private lateinit var gameView: SnakeGameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(20)
            setBackgroundColor(0xFF101820.toInt())
        }

        val title = TextView(this).apply {
            text = "🐍 VOICE SNAKE"
            textSize = 28f
            setTextColor(0xFF00E676.toInt())
            gravity = Gravity.CENTER
        }

        scoreText = TextView(this).apply {
            text = "Score: 0"
            textSize = 20f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }

        gameView = SnakeGameView(this) {
            runOnUiThread {
                scoreText.text = "Score: $it"
            }
        }

        root.addView(title)
        root.addView(scoreText)
        root.addView(gameView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
        }

        val directions = listOf("⬅️", "⬆️", "⬇️", "➡️")
        val moves = listOf("LEFT", "UP", "DOWN", "RIGHT")

        directions.forEachIndexed { index, direction ->
            val button = Button(this).apply {
                text = direction
                textSize = 20f
                setOnClickListener {
                    gameView.changeDirection(moves[index])
                }
            }
            controls.addView(button)
        }

        root.addView(controls)
        setContentView(root)
    }
}
