
package com.personal.voicesnake

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.os.Handler
import android.os.Looper
import kotlin.random.Random

class SnakeGameView(
    context: Context,
    private val onScoreChanged: (Int) -> Unit
) : View(context) {

    private data class Point(val x: Int, val y: Int)

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handler = Handler(Looper.getMainLooper())

    private val cell = 32f
    private var columns = 0
    private var rows = 0

    private val snake = mutableListOf<Point>()
    private var food = Point(5, 5)
private var boostFood = Point(8, 8)
private var boostActive = false
private var normalSpeed = 150L
private var boostSpeed = 75L
    private var direction = "RIGHT"
    private var nextDirection = "RIGHT"
    private var score = 0
    private var gameOver = false
    private var started = false

    private var lastX = 0f
    private var lastY = 0f

    private val gameLoop = object : Runnable {
        override fun run() {
            if (started && !gameOver) {
                updateGame()
                invalidate()
                handler.postDelayed(
    this,
    if (boostActive) boostSpeed else normalSpeed
)
            }
        }
    }
private val boostEndTask = Runnable {
    boostActive = false
    invalidate()
}
    init {
        setBackgroundColor(Color.rgb(15, 25, 20))
        startGame()
    }

    private fun startGame() {
        handler.removeCallbacks(gameLoop)

        columns = (width / cell).toInt().coerceAtLeast(10)
        rows = (height / cell).toInt().coerceAtLeast(10)

        snake.clear()

        val centerX = columns / 2
        val centerY = rows / 2

        snake.add(Point(centerX, centerY))
        snake.add(Point(centerX - 1, centerY))
        snake.add(Point(centerX - 2, centerY))

        direction = "RIGHT"
        nextDirection = "RIGHT"
        score = 0
        gameOver = false
        started = true

        onScoreChanged(score)
boostActive = false
handler.removeCallbacks(boostEndTask)
placeFood()
placeBoostFood()
invalidate()

        handler.postDelayed(gameLoop, 150)
    }

    private fun placeFood() {
        do {
            food = Point(
                Random.nextInt(columns),
                Random.nextInt(rows)
            )
        } while (snake.contains(food))
    }
private fun placeBoostFood() {
    do {
        boostFood = Point(
            Random.nextInt(columns),
            Random.nextInt(rows)
        )
    } while (
        snake.contains(boostFood) ||
        boostFood == food
    )
}
    fun changeDirection(newDirection: String) {
        val opposite = mapOf(
            "UP" to "DOWN",
            "DOWN" to "UP",
            "LEFT" to "RIGHT",
            "RIGHT" to "LEFT"
        )

        if (opposite[direction] != newDirection) {
            nextDirection = newDirection
        }
    }

    

private fun updateGame() {
    direction = nextDirection

    val head = snake.first()

    val rawHead = when (direction) {
        "UP" -> Point(head.x, head.y - 1)
        "DOWN" -> Point(head.x, head.y + 1)
        "LEFT" -> Point(head.x - 1, head.y)
        else -> Point(head.x + 1, head.y)
    }

    val newHead = Point(
        (rawHead.x + columns) % columns,
        (rawHead.y + rows) % rows
    )

    val eating = newHead == food
    val boostEating = newHead == boostFood

    val collisionBody = if (eating || boostEating) {
        snake
    } else {
        snake.dropLast(1)
    }

    if (collisionBody.contains(newHead)) {
        gameOver = true
        invalidate()
        return
    }

    snake.add(0, newHead)

    if (eating) {
        score += 10
        onScoreChanged(score)
        placeFood()
    }

    if (boostEating) {
        boostActive = true
        handler.removeCallbacks(boostEndTask)
        handler.postDelayed(boostEndTask, 5000)
        placeBoostFood()
    }

    if (!eating && !boostEating) {
        snake.removeAt(snake.lastIndex)
    }
}



    override fun onSizeChanged(
        w: Int, h: Int, oldw: Int, oldh: Int
    ) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w > 0 && h > 0) {
            startGame()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        columns = (width / cell).toInt().coerceAtLeast(1)
        rows = (height / cell).toInt().coerceAtLeast(1)

        paint.color = Color.rgb(30, 45, 35)
        paint.strokeWidth = 1f

        for (x in 0..columns) {
            canvas.drawLine(
                x * cell, 0f, x * cell, height.toFloat(), paint
            )
        }

        for (y in 0..rows) {
            canvas.drawLine(
                0f, y * cell, width.toFloat(), y * cell, paint
            )
        }

        paint.color = Color.RED
        canvas.drawCircle(
            food.x * cell + cell / 2,
            food.y * cell + cell / 2,
            cell * 0.38f,
            paint
        )
// Golden speed boost item
paint.color = Color.YELLOW
canvas.drawCircle(
    boostFood.x * cell + cell / 2,
    boostFood.y * cell + cell / 2,
    cell * 0.38f,
    paint
)
        snake.forEachIndexed { index, point ->
            paint.color = if (index == 0) {
                Color.rgb(0, 255, 100)
            } else {
                Color.rgb(0, 190, 80)
            }

            canvas.drawRoundRect(
                point.x * cell + 2,
                point.y * cell + 2,
                (point.x + 1) * cell - 2,
                (point.y + 1) * cell - 2,
                8f, 8f, paint
            )
        }

        if (gameOver) {
            paint.color = Color.WHITE
            paint.textSize = 42f
            paint.textAlign = Paint.Align.CENTER

            canvas.drawText(
                "GAME OVER",
                width / 2f,
                height / 2f,
                paint
            )

            paint.textSize = 20f
            canvas.drawText(
                "Tap to restart",
                width / 2f,
                height / 2f + 40f,
                paint
            )
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
                return true
            }

            MotionEvent.ACTION_UP -> {
                val dx = event.x - lastX
                val dy = event.y - lastY

                if (gameOver) {
                    startGame()
                } else if (kotlin.math.abs(dx) > 30 ||
                    kotlin.math.abs(dy) > 30) {

                    if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                        changeDirection(if (dx > 0) "RIGHT" else "LEFT")
                    } else {
                        changeDirection(if (dy > 0) "DOWN" else "UP")
                    }
                }

                return true
            }
        }

        return true
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(gameLoop)
        super.onDetachedFromWindow()
    }
}
