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

// WIDOK 2: karty z grami – przesuń w prawo (❤) albo w lewo (✖), jak na Tinderze
class SwipeActivity : AppCompatActivity() {

    private var currentIndex = 0          // która gra jest teraz pokazywana
    private var isAnimating = false       // żeby nie dało się przesunąć dwóch kart naraz

    private lateinit var card: MaterialCardView
    private lateinit var tvEmoji: TextView
    private lateinit var tvName: TextView
    private lateinit var tvGenre: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnNope: Button
    private lateinit var btnLike: Button
    private lateinit var btnLikedList: Button

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_swipe)

        // Łączymy zmienne z elementami z XML-a
        card = findViewById(R.id.card)
        tvEmoji = findViewById(R.id.tvEmoji)
        tvName = findViewById(R.id.tvName)
        tvGenre = findViewById(R.id.tvGenre)
        tvDescription = findViewById(R.id.tvDescription)
        btnNope = findViewById(R.id.btnNope)
        btnLike = findViewById(R.id.btnLike)
        btnLikedList = findViewById(R.id.btnLikedList)

        btnNope.setOnClickListener { swipe(liked = false) }
        btnLike.setOnClickListener { swipe(liked = true) }
        btnLikedList.setOnClickListener {
            startActivity(Intent(this, LikedActivity::class.java))
        }

        // Przesuwanie karty palcem (szybki ruch w lewo/prawo)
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

    // Po powrocie z listy polubionych odświeżamy licznik
    override fun onResume() {
        super.onResume()
        updateLikedCounter()
    }

    // FUNKCJA: wyświetla aktualną grę na karcie
    private fun showGame() {
        val games = GameRepository.games

        if (currentIndex >= games.size) {
            // Skończyły się gry
            tvEmoji.text = "🏁"
            tvName.text = "Koniec gier!"
            tvGenre.text = ""
            tvDescription.text = "Zobacz, co polubiłeś, klikając przycisk na dole."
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
    }

    // FUNKCJA: przesuwa kartę w bok (animacja) i pokazuje następną grę
    private fun swipe(liked: Boolean) {
        if (isAnimating || currentIndex >= GameRepository.games.size) return

        if (liked) {
            val game = GameRepository.games[currentIndex]
            if (game !in GameRepository.likedGames) {
                GameRepository.likedGames.add(game)
            }
            updateLikedCounter()
        }

        isAnimating = true
        val direction = if (liked) 1 else -1

        card.animate()
            .translationX(direction * card.width * 1.5f)
            .rotation(direction * 20f)
            .setDuration(250)
            .withEndAction {
                // Karta wraca na środek z nową grą
                currentIndex++
                card.translationX = 0f
                card.rotation = 0f
                isAnimating = false
                showGame()
            }
            .start()
    }

    private fun updateLikedCounter() {
        btnLikedList.text = "Polubione (${GameRepository.likedGames.size})"
    }
}
