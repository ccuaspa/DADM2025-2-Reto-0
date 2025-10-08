package co.edu.unal.tictactoe

import GameViewModel
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import co.edu.unal.tictactoe.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val gameViewModel: GameViewModel by viewModels()
    private lateinit var mBoardView: BoardView
    private var mHumanMediaPlayer: MediaPlayer? = null

    // --- Variables para Firebase ---
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private var gameId: String? = null
    private var currentPlayerId: String? = null
    private var playerRole = ' ' // Será 'X' para el jugador 1, 'O' para el jugador 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gameId = intent.getStringExtra("GAME_ID")
        if (gameId == null) {
            Toast.makeText(this, "Error: No se encontró el ID del juego.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        auth = FirebaseAuth.getInstance()
        currentPlayerId = auth.currentUser?.uid
        database = FirebaseDatabase.getInstance().getReference("games").child(gameId!!)

        mBoardView = binding.board
        mBoardView.setGame(gameViewModel.game)
        mBoardView.setOnTouchListener(mTouchListener)

        listenForGameUpdates()
    }

    private fun listenForGameUpdates() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val game = snapshot.getValue(Game::class.java)
                if (game == null) {
                    Toast.makeText(this@MainActivity, "El juego ya no existe.", Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }

                if (playerRole == ' ') {
                    if (game.player1Id == currentPlayerId) playerRole = 'X'
                    if (game.player2Id == currentPlayerId) playerRole = 'O'
                }

                // Actualizar el estado local desde el String de Firebase
                gameViewModel.game.setBoardState(game.board.toCharArray())
                mBoardView.invalidate()
                updateUI(game)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MainActivity, "Error de base de datos.", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateUI(game: Game) {
        if (game.status == "finished") {
            gameViewModel.isGameOver = true
            when {
                game.winner == "tie" -> binding.informationTextview.text = getString(R.string.result_tie)
                game.winner == currentPlayerId -> binding.informationTextview.text = getString(R.string.result_human_wins)
                else -> binding.informationTextview.text = "¡Perdiste!"
            }
        } else if (game.status == "inprogress") {
            gameViewModel.isGameOver = false
            binding.informationTextview.text = if (game.turn == currentPlayerId) {
                getString(R.string.turn_human)
            } else {
                "Turno del oponente..."
            }
        } else if (game.status == "waiting") {
            binding.informationTextview.text = "Esperando a que se una otro jugador..."
        }
    }

    private val mTouchListener = View.OnTouchListener { _, motionEvent ->
        if (motionEvent.action == android.view.MotionEvent.ACTION_DOWN) {
            val col = (motionEvent.x / mBoardView.getBoardCellWidth()).toInt()
            val row = (motionEvent.y / mBoardView.getBoardCellHeight()).toInt()
            val pos = row * 3 + col

            if (!gameViewModel.isGameOver && gameViewModel.game.getBoardOccupant(pos) == ' ') {
                database.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val game = snapshot.getValue(Game::class.java)
                        if (game != null && game.turn == currentPlayerId && game.status == "inprogress") {
                            mHumanMediaPlayer?.start()

                            // Modificar el tablero como String
                            val boardArray = game.board.toMutableList()
                            boardArray[pos] = playerRole
                            val newBoardString = boardArray.joinToString("")
                            database.child("board").setValue(newBoardString)

                            // Verificar si hay ganador localmente para determinar el resultado
                            val tempGame = TicTacToeGame()
                            tempGame.setBoardState(newBoardString.toCharArray())
                            val winnerCheck = tempGame.checkForWinner()

                            if (winnerCheck != 0) {
                                database.child("status").setValue("finished")
                                val winnerId = when (winnerCheck) {
                                    1 -> "tie"
                                    2 -> game.player1Id // Gana 'X' (player1)
                                    3 -> game.player2Id // Gana 'O' (player2)
                                    else -> ""
                                }
                                database.child("winner").setValue(winnerId)
                            } else {
                                // Pasar el turno al otro jugador
                                val nextTurn = if (game.player1Id == currentPlayerId) game.player2Id else game.player1Id
                                database.child("turn").setValue(nextTurn)
                            }
                        }
                    }
                    override fun onCancelled(error: DatabaseError) { /* No hacer nada */ }
                })
            }
        }
        true // Indica que el evento fue consumido
    }

    // --- MÉTODOS DE CICLO DE VIDA Y MENÚS ---

    override fun onResume() {
        super.onResume()
        mHumanMediaPlayer = MediaPlayer.create(applicationContext, R.raw.human_move)
    }

    override fun onPause() {
        super.onPause()
        mHumanMediaPlayer?.release()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.new_game, R.id.ai_difficulty -> {
                Toast.makeText(this, "Opción no disponible en modo online.", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.quit -> {
                showQuitDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showQuitDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.app_name))
            .setMessage(getString(R.string.quit_question))
            .setPositiveButton(getString(R.string.yes)) { _, _ ->
                finish()
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}