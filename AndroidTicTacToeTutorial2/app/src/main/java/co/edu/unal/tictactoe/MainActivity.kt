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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val gameViewModel: GameViewModel by viewModels()
    private lateinit var mBoardView: BoardView

    // Solo necesitamos un sonido, para cuando el jugador local hace un movimiento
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
            finish() // Si no hay ID de juego, no se puede jugar.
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
                    // El juego fue eliminado o no existe
                    Toast.makeText(this@MainActivity, "El juego ya no existe.", Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }

                // Determinar el rol del jugador (X o O) la primera vez
                if (playerRole == ' ') {
                    if (game.player1Id == currentPlayerId) playerRole = 'X'
                    if (game.player2Id == currentPlayerId) playerRole = 'O'
                }

                // Actualizar el estado local del tablero desde Firebase
                gameViewModel.game.clearBoard()
                game.board.forEach { (pos, playerChar) ->
                    gameViewModel.game.setMove(playerChar[0], pos.toInt())
                }
                mBoardView.invalidate() // Redibujar el tablero

                // Actualizar los textos de la UI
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
                else -> {
                    // Deberías añadir "result_opponent_wins" a strings.xml
                    binding.informationTextview.text = "¡Perdiste!"
                }
            }
        } else if (game.status == "inprogress") {
            gameViewModel.isGameOver = false
            if (game.turn == currentPlayerId) {
                binding.informationTextview.text = getString(R.string.turn_human)
            } else {
                // Deberías añadir "turn_opponent" a strings.xml
                binding.informationTextview.text = "Turno del oponente..."
            }
        } else if (game.status == "waiting") {
            binding.informationTextview.text = "Esperando a que se una otro jugador..."
        }
    }

    private val mTouchListener = View.OnTouchListener { view, motionEvent ->
        // Solo reaccionar al presionar la pantalla
        if (motionEvent.action == android.view.MotionEvent.ACTION_DOWN) {
            val col = (motionEvent.x / mBoardView.getBoardCellWidth()).toInt()
            val row = (motionEvent.y / mBoardView.getBoardCellHeight()).toInt()
            val pos = row * 3 + col

            // Verificar si la casilla está libre antes de consultar la DB
            if (!gameViewModel.isGameOver && gameViewModel.game.getBoardOccupant(pos) == ' ') {
                // Leer el estado del juego UNA SOLA VEZ para evitar condiciones de carrera
                database.addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val game = snapshot.getValue(Game::class.java)
                        // Doble chequeo: Es mi turno, el juego está en progreso y la casilla está libre
                        if (game != null && game.turn == currentPlayerId && game.status == "inprogress") {

                            mHumanMediaPlayer?.start()
                            // Escribir mi movimiento en la base de datos
                            database.child("board").child(pos.toString()).setValue(playerRole.toString())

                            // -- Lógica para verificar ganador y cambiar turno --
                            // Se ejecuta localmente para determinar el resultado y luego se escribe en Firebase
                            // -- Lógica para verificar ganador y cambiar turno --
                            val tempGame = gameViewModel.game
                            tempGame.setMove(playerRole, pos)
                            val winnerCheck = tempGame.checkForWinner() // <-- LÍNEA CORREGIDA (sin parámetros)

                            if (winnerCheck != 0) { // Hay un ganador o empate
                                database.child("status").setValue("finished")
                                val winnerId = when (winnerCheck) {
                                    1 -> "tie" // Empate
                                    2 -> game.player1Id // El ganador es 'X', que es player1
                                    3 -> game.player2Id // El ganador es 'O', que es player2
                                    else -> ""
                                }
                                database.child("winner").setValue(winnerId)
                            } else {
                                // Si no hay ganador, pasar el turno al otro jugador
                                val nextTurnId = if (game.player1Id == currentPlayerId) game.player2Id else game.player1Id
                                database.child("turn").setValue(nextTurnId)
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

    // El menú de los retos anteriores se mantiene, aunque algunas opciones ya no aplican al modo online
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        super.onCreateOptionsMenu(menu)
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.new_game -> {
                // En un juego online, "Nuevo Juego" podría significar "Rendirse" o "Pedir revancha".
                // Por ahora, lo dejaremos sin una acción compleja.
                Toast.makeText(this, "Esta opción no está implementada para el modo online.", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.ai_difficulty -> {
                // La dificultad ya no aplica, el oponente es humano.
                Toast.makeText(this, "La dificultad no aplica en el modo online.", Toast.LENGTH_SHORT).show()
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
                finish() // Cierra la pantalla de juego y vuelve al lobby
            }
            .setNegativeButton(getString(R.string.no), null)
            .show()
    }
}