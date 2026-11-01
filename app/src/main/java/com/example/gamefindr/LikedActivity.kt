package com.example.gamefindr

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

// WIDOK 3: lista gier, którym dałeś ❤. Kliknięcie otwiera grę na Steamie.
class LikedActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_liked)

        val listView = findViewById<ListView>(R.id.listLiked)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val liked = GameRepository.likedGames

        // Zamieniamy gry na teksty do listy, np. "🌆  Cyberpunk 2077 — RPG / Akcja"
        val items = liked.map { "${it.emoji}  ${it.name} — ${it.genre}" }

        // Adapter = "tłumacz" między listą danych a ListView. Ustawiamy biały tekst.
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.WHITE)
                view.textSize = 18f
                return view
            }
        }
        listView.adapter = adapter
        listView.emptyView = tvEmpty   // gdy lista pusta, pokazuje się tvEmpty

        // Klik w grę -> otwiera jej stronę na Steamie
        listView.setOnItemClickListener { _, _, position, _ ->
            val url = GameRepository.steamStoreUrl(liked[position])
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, "Brak przeglądarki :(", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener { finish() }
    }
}
