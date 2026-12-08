package com.example.gamefindr

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView
import kotlin.math.abs

// activity 2 swipe left or right
class SwipeActivity : AppCompatActivity() {


    private lateinit var games: List<Game>  // gry do pokazania
    private var currentIndex = 0          // która gra jest teraz pokazywana
    private var isAnimating = false       // żeby nie dało się przesunąć dwóch kart naraz

    private val history = mutableListOf<Boolean>()

    private lateinit var card: MaterialCardView
    private lateinit var tvTitle: TextView
    private lateinit var tvEmoji: TextView
    private lateinit var tvName: TextView
    private lateinit var tvGenre: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnNope: Button
    private lateinit var btnUndo: Button
    private lateinit var btnLike: Button
    private lateinit var btnLikedList: Button

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_swipe)

        // połączenie zmiennych z elementami z xml
        card = findViewById(R.id.card)
        tvTitle = findViewById(R.id.tvTitle)
        tvEmoji = findViewById(R.id.tvEmoji)
        tvName = findViewById(R.id.tvName)
        tvGenre = findViewById(R.id.tvGenre)
        tvDescription = findViewById(R.id.tvDescription)
        btnNope = findViewById(R.id.btnNope)
        btnUndo = findViewById(R.id.btnUndo)
        btnLike = findViewById(R.id.btnLike)
        btnLikedList = findViewById(R.id.btnLikedList)

        // odczytanie gatunku
        val genre = intent.getStringExtra(MainActivity.EXTRA_GENRE) ?: MainActivity.ALL_GENRES
        games = if (genre == MainActivity.ALL_GENRES) {
            GameRepository.games
        } else {
            GameRepository.filterByGenre(genre)
        }
        tvTitle.text = if (genre == MainActivity.ALL_GENRES) "gamefindr" else "$genre"

        btnNope.setOnClickListener { swipe(liked = false) }
        btnLike.setOnClickListener { swipe(liked = true) }
        btnUndo.setOnClickListener { undo() }
        btnLikedList.setOnClickListener {
            startActivity(Intent(this, LikedActivity::class.java))
        }

        // przesuwanie palcem left/right
        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true

            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (abs(velocityX) > abs(velocityY)) {
                    swipe(liked = velocityX > 0)   // w prawo = lubię, w lewo = nie
                    return true
                }
                return false
            }
        })
        card.setOnTouchListener { _, event -> gestureDetector.onTouchEvent(event) }

        showGame()
    }

    // refresh countera
    override fun onResume() {
        super.onResume()
        updateLikedCounter()
    }

    // display teraz gry
    private fun showGame() {

        if (currentIndex >= games.size) {
            // Skończyły się gry
            tvName.text = "koniec gier"
            tvGenre.text = ""
            tvDescription.text = "zobacz, co polubiłeś, klikając przycisk na dole"
            card.setCardBackgroundColor(Color.parseColor("#2A2A3A"))
            btnNope.isEnabled = false
            btnLike.isEnabled = false
            return
        }

        val game = games[currentIndex]
        tvEmoji.text = game.emoji
        tvName.text = game.name
        tvGenre.text = game.genre
        tvDescription.text = game.description
        card.setCardBackgroundColor(Color.parseColor(game.color))
        setButtonEnabled(btnNope, true)
        setButtonEnabled(btnLike, true)
    }

    // animacja przesowania gry
    private fun swipe(liked: Boolean) {
        if (isAnimating || currentIndex >= games.size) return

        val game = games[currentIndex]

        // Dodajemy do polubionych tylko jeśli jeszcze jej tam nie ma
        val addedToLiked = liked && game !in GameRepository.likedGames
        if (addedToLiked) {
            GameRepository.likedGames.add(game)
            updateLikedCounter()
        }
        history.add(addedToLiked)   // dodanie do historii

        isAnimating = true
        val direction = if (liked) 1 else -1

        card.animate()
            .translationX(direction * card.width * 1.5f)
            .rotation(direction * 20f)
            .setDuration(250)
            .withEndAction {
                // back
                currentIndex++
                card.translationX = 0f
                card.rotation = 0f
                isAnimating = false
                showGame()
            }
            .start()
    }

    // cofanie gry
    private fun undo() {
        if (isAnimating || currentIndex == 0) return

        currentIndex--
        val wasAddedToLiked = history.removeAt(history.lastIndex)

        // usun gre z liked
        if (wasAddedToLiked) {
            GameRepository.likedGames.remove(games[currentIndex])
            updateLikedCounter()
        }

        showGame()
    }

    // wylaczanie przycisku i zmiana transparency
    private fun setButtonEnabled(button: Button, enabled: Boolean) {
        button.isEnabled = enabled
        button.alpha = if (enabled) 1f else 0.4f
    }

    private fun updateLikedCounter() {
        btnLikedList.text = "Polubione (${GameRepository.likedGames.size})"
    }
}
