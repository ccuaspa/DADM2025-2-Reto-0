package co.edu.unal.tictactoe
import java.util.Random

class TicTacToeGame {
    private var mBoard = charArrayOf('1', '2', '3', '4', '5', '6', '7', '8', '9')
    private val mRand: Random = Random()

    companion object {
        const val HUMAN_PLAYER = 'X'
        const val COMPUTER_PLAYER = 'O'
        const val OPEN_SPOT = ' '
        const val BOARD_SIZE = 9
    }

    init {
        // El constructor está vacío, como se sugiere en el documento [cite: 52, 53]
    }

    /** Limpia el tablero. [cite: 58] */
    fun clearBoard() {
        for (i in 0 until BOARD_SIZE) {
            mBoard[i] = OPEN_SPOT
        }
    }
    fun getBoardOccupant(i: Int): Char {
        return mBoard[i]
    }

    /** Asigna un movimiento en el tablero. [cite: 59, 64] */
    fun setMove(player: Char, location: Int): Boolean {
        if (location in 0 until BOARD_SIZE && mBoard[location] == OPEN_SPOT) {
            mBoard[location] = player
            return true
        }
        return false
    }

    /** Obtiene el movimiento del computador. [cite: 32, 65, 68] */
    fun getComputerMove(): Int {
        var move = -1

        when (difficultyLevel) {
            DifficultyLevel.Easy -> {
                // Fácil: solo movimientos al azar
                move = getRandomMove()
            }
            DifficultyLevel.Harder -> {
                // Difícil: intenta ganar, si no, al azar
                move = getWinningMove()
                if (move == -1) {
                    move = getRandomMove()
                }
            }
            DifficultyLevel.Expert -> {
                // Experto: intenta ganar, si no, bloquea, y si no, al azar
                move = getWinningMove()
                if (move == -1) {
                    move = getBlockingMove()
                }
                if (move == -1) {
                    move = getRandomMove()
                }
            }
        }
        return move
    }

    // Mueve la lógica que ya tenías a estas funciones privadas
    private fun getRandomMove(): Int {
        var move: Int
        do {
            move = mRand.nextInt(BOARD_SIZE)
        } while (mBoard[move] != OPEN_SPOT)
        return move
    }

    private fun getWinningMove(): Int {
        // Lógica para encontrar un movimiento ganador
        for (i in 0 until BOARD_SIZE) {
            if (mBoard[i] == OPEN_SPOT) {
                mBoard[i] = COMPUTER_PLAYER
                if (checkForWinner() == 3) {
                    mBoard[i] = OPEN_SPOT // Restaura el tablero
                    return i
                }
                mBoard[i] = OPEN_SPOT // Restaura el tablero
            }
        }
        return -1
    }

    private fun getBlockingMove(): Int {
        // Lógica para bloquear al oponente
        for (i in 0 until BOARD_SIZE) {
            if (mBoard[i] == OPEN_SPOT) {
                mBoard[i] = HUMAN_PLAYER
                if (checkForWinner() == 2) {
                    mBoard[i] = OPEN_SPOT // Restaura el tablero
                    return i
                }
                mBoard[i] = OPEN_SPOT // Restaura el tablero
            }
        }
        return -1
    }
    fun setBoardState(board: CharArray) {
        mBoard = board.clone()
    }

    /** Verifica quién ha ganado. [cite: 71, 73] */
    fun checkForWinner(): Int {
        // Revisa horizontales
        for (i in 0..6 step 3) {
            if (mBoard[i] == HUMAN_PLAYER && mBoard[i + 1] == HUMAN_PLAYER && mBoard[i + 2] == HUMAN_PLAYER) return 2 // Gana humano
            if (mBoard[i] == COMPUTER_PLAYER && mBoard[i + 1] == COMPUTER_PLAYER && mBoard[i + 2] == COMPUTER_PLAYER) return 3 // Gana computador
        }
        // Revisa verticales
        for (i in 0..2) {
            if (mBoard[i] == HUMAN_PLAYER && mBoard[i + 3] == HUMAN_PLAYER && mBoard[i + 6] == HUMAN_PLAYER) return 2
            if (mBoard[i] == COMPUTER_PLAYER && mBoard[i + 3] == COMPUTER_PLAYER && mBoard[i + 6] == COMPUTER_PLAYER) return 3
        }
        // Revisa diagonales
        if ((mBoard[0] == HUMAN_PLAYER && mBoard[4] == HUMAN_PLAYER && mBoard[8] == HUMAN_PLAYER) ||
            (mBoard[2] == HUMAN_PLAYER && mBoard[4] == HUMAN_PLAYER && mBoard[6] == HUMAN_PLAYER)) return 2
        if ((mBoard[0] == COMPUTER_PLAYER && mBoard[4] == COMPUTER_PLAYER && mBoard[8] == COMPUTER_PLAYER) ||
            (mBoard[2] == COMPUTER_PLAYER && mBoard[4] == COMPUTER_PLAYER && mBoard[6] == COMPUTER_PLAYER)) return 3
        // Revisa si hay empate
        for (i in 0 until BOARD_SIZE) {
            if (mBoard[i] != HUMAN_PLAYER && mBoard[i] != COMPUTER_PLAYER) return 0 // No ha terminado
        }

        return 1 // Es un empate
    }

    enum class DifficultyLevel { Easy, Harder, Expert }

    // Nivel de dificultad actual, por defecto en Expert
    var difficultyLevel = DifficultyLevel.Expert
}