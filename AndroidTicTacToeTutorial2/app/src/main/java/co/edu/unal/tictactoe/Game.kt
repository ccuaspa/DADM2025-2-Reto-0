package co.edu.unal.tictactoe

import androidx.annotation.Keep

@Keep
data class Game(
    var gameId: String = "",
    var board: String = "         ", // <--- CAMBIO CLAVE: Ahora es un String de 9 espacios
    var player1Id: String = "",
    var player2Id: String = "",
    var status: String = "waiting",
    var turn: String = "",
    var winner: String = ""
)