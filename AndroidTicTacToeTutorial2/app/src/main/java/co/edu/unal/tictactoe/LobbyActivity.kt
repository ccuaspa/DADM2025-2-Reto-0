package co.edu.unal.tictactoe

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import co.edu.unal.tictactoe.databinding.ActivityLobbyBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class LobbyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLobbyBinding
    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private lateinit var gamesAdapter: GameAdapter
    private val availableGames = mutableListOf<Game>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLobbyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("games")

        setupRecyclerView()
        signInAnonymously()

        binding.createGameButton.setOnClickListener { createNewGame() }
    }

    private fun setupRecyclerView() {
        gamesAdapter = GameAdapter(availableGames) { game ->
            joinGame(game)
        }
        binding.gamesRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.gamesRecyclerView.adapter = gamesAdapter
    }

    private fun signInAnonymously() {
        if (auth.currentUser == null) {
            auth.signInAnonymously().addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    binding.playerIdTextview.text = "Tu ID: ${userId?.take(6)}..."
                    listenForAvailableGames()
                } else {
                    binding.playerIdTextview.text = "Error al iniciar sesión."
                    Toast.makeText(baseContext, "Authentication failed.", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            val userId = auth.currentUser?.uid
            binding.playerIdTextview.text = "Tu ID: ${userId?.take(6)}..."
            listenForAvailableGames()
        }
    }

    private fun listenForAvailableGames() {
        database.orderByChild("status").equalTo("waiting")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    availableGames.clear()
                    snapshot.children.forEach { gameSnapshot ->
                        val game = gameSnapshot.getValue(Game::class.java)
                        if (game != null && game.player1Id != auth.currentUser?.uid) {
                            availableGames.add(game)
                        }
                    }
                    gamesAdapter.notifyDataSetChanged()
                    binding.noGamesTextview.visibility = if (availableGames.isEmpty()) View.VISIBLE else View.GONE
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(baseContext, "Failed to read games.", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun createNewGame() {
        val userId = auth.currentUser?.uid ?: return

        val gameId = database.push().key ?: return
        // Dentro de createNewGame()
        val newGame = Game(
            gameId = gameId,
            player1Id = userId,
            status = "waiting",
            turn = userId
        )

        database.child(gameId).setValue(newGame).addOnSuccessListener {
            startGameActivity(gameId)
        }
    }

    private fun joinGame(game: Game) {
        val userId = auth.currentUser?.uid ?: return

        val gameRef = database.child(game.gameId)

        gameRef.child("player2Id").setValue(userId)
        gameRef.child("status").setValue("inprogress").addOnSuccessListener {
            startGameActivity(game.gameId)
        }
    }

    private fun startGameActivity(gameId: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("GAME_ID", gameId)
        startActivity(intent)
    }
}