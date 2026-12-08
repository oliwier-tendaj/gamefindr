package com.example.gamefindr

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

// activity 1 main ekran
class MainActivity : AppCompatActivity() {

    private var selectedGenre = ALL_GENRES

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnGenre = findViewById<Button>(R.id.btnGenre)

        // gatunek button
        btnGenre.setOnClickListener {
            val genres = listOf(ALL_GENRES) + GameRepository.allGenres()

            AlertDialog.Builder(this)
                .setTitle("Wybierz gatunek")
                .setItems(genres.toTypedArray()) { _, which ->
                    selectedGenre = genres[which]
                    btnGenre.text = "gatunek: $selectedGenre"
                }
                .show()
        }

        // zaczynamy button
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            val intent = Intent(this, SwipeActivity::class.java)
            intent.putExtra(EXTRA_GENRE, selectedGenre)
            startActivity(intent)
        }

        // polubione button
        findViewById<Button>(R.id.btnLiked).setOnClickListener {
            startActivity(Intent(this, LikedActivity::class.java))
        }

    }

    companion object {
        const val ALL_GENRES = "wszystkie"
        const val EXTRA_GENRE = "genre"
    }
}
