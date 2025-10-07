import androidx.lifecycle.ViewModel
import co.edu.unal.tictactoe.TicTacToeGame

class GameViewModel : ViewModel() {
    // El estado del juego ahora vive aquí
    val game = TicTacToeGame()

    var isGameOver = false
    var humanWins = 0
    var computerWins = 0
    var ties = 0

    // Más adelante añadiremos SharedPreferences aquí
}