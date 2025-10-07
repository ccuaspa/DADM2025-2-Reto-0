package co.edu.unal.tictactoe

import androidx.annotation.Keep

@Keep
data class Game(
    var gameId: String = "",
    val board: MutableMap<String, String> = mutableMapOf(),
    var player1Id: String = "",
    var player2Id: String = "",
    var status: String = "waiting", // Estados: waiting, inprogress, finished
    var turn: String = "",
    var winner: String = ""
)