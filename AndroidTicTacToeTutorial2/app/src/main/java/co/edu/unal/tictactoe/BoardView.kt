package co.edu.unal.tictactoe

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

class BoardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gridPaint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var game: TicTacToeGame? = null
    private var humanDrawable = ContextCompat.getDrawable(context, R.drawable.ic_x)
    private var computerDrawable = ContextCompat.getDrawable(context, R.drawable.ic_o)

    init {
        gridPaint.color = Color.LTGRAY
        gridPaint.strokeWidth = 6f // Ancho de las líneas del tablero [cite: 266]
    }

    fun setGame(game: TicTacToeGame) {
        this.game = game
    }

    fun getBoardCellWidth(): Int {
        return width / 3
    }

    fun getBoardCellHeight(): Int {
        return height / 3
    }
    override fun performClick(): Boolean {
        super.performClick()
        return true
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Determina las dimensiones del tablero [cite: 323, 324]
        val boardWidth = width
        val boardHeight = height

        // Dibuja las líneas del tablero [cite: 326]
        val cellWidth = getBoardCellWidth()
        val cellHeight = getBoardCellHeight()

        // Líneas verticales
        canvas.drawLine(cellWidth.toFloat(), 0f, cellWidth.toFloat(), boardHeight.toFloat(), gridPaint)
        canvas.drawLine((cellWidth * 2).toFloat(), 0f, (cellWidth * 2).toFloat(), boardHeight.toFloat(), gridPaint)
        // Líneas horizontales (el reto del PDF)
        canvas.drawLine(0f, cellHeight.toFloat(), boardWidth.toFloat(), cellHeight.toFloat(), gridPaint)
        canvas.drawLine(0f, (cellHeight * 2).toFloat(), boardWidth.toFloat(), (cellHeight * 2).toFloat(), gridPaint)

        // Dibuja todas las 'X' y 'O' en el tablero [cite: 366]
        for (i in 0 until TicTacToeGame.BOARD_SIZE) {
            val col = i % 3
            val row = i / 3

            // Define los límites de la celda actual para dibujar la imagen [cite: 370]
            val left = col * cellWidth
            val top = row * cellHeight
            val right = (col + 1) * cellWidth
            val bottom = (row + 1) * cellHeight

            game?.let {
                val occupant = it.getBoardOccupant(i) // Necesitarás añadir esta función a TicTacToeGame
                if (occupant == TicTacToeGame.HUMAN_PLAYER) {
                    humanDrawable?.bounds = Rect(left, top, right, bottom)
                    humanDrawable?.draw(canvas)
                } else if (occupant == TicTacToeGame.COMPUTER_PLAYER) {
                    computerDrawable?.bounds = Rect(left, top, right, bottom)
                    computerDrawable?.draw(canvas)
                }
            }
        }
    }
}