package com.example.gamefindr

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

// WIDOK 1: ekran startowy
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Przycisk "Zaczynamy" -> ekran z kartami gier
        findViewById<Button>(R.id.btnStart).setOnClickListener {
            startActivity(Intent(this, SwipeActivity::class.java))
        }

        // Przycisk "Polubione" -> lista polubionych gier
        findViewById<Button>(R.id.btnLiked).setOnClickListener {
            startActivity(Intent(this, LikedActivity::class.java))
        }
    }
}
