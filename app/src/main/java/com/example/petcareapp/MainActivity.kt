package com.example.petcareapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.cardview.widget.CardView
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Apply saved theme
        val sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE)
        val isDarkMode = sharedPreferences.getBoolean("isDarkMode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Link to pet profiles
        val petProfilesCard: CardView = findViewById(R.id.petProfilesCard)
        petProfilesCard.setOnClickListener {
            val intent = Intent(this, PetProfilesActivity::class.java)
            startActivity(intent)
        }

        // Link to feeding logs
        val feedingLogsCard = findViewById<CardView>(R.id.feedingLogsCard)
        feedingLogsCard.setOnClickListener {
            val intent = Intent(this, FeedingLogsActivity::class.java)
            startActivity(intent)
        }

        // Link to settings
        val settingsCard = findViewById<CardView>(R.id.settingsCard)
        settingsCard.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        // Link to walking tracker
        val walkActivityCard = findViewById<CardView>(R.id.walkActivityCard)
        walkActivityCard.setOnClickListener {
            val intent = Intent(this, WalkActivity::class.java)
            startActivity(intent)
        }
    }
}
