package com.example.petcareapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.google.maps.android.PolyUtil
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the content view first
        setContentView(R.layout.activity_main)

        // Initialize views after setting the content view
        val recentWalkMap = findViewById<ImageView>(R.id.recentWalkMap)
        val recentWalkDetails = findViewById<TextView>(R.id.recentWalkDetails)
        val recentFeedingLogDetails = findViewById<TextView>(R.id.recentFeedingLogDetails)

        val db = AppDatabase.getDatabase(this)

        // Fetch and display the most recent walk
        lifecycleScope.launch {
            val recentWalk = db.walkDao().getMostRecentWalk()
            if (recentWalk != null) {
                recentWalkDetails.text = "Pet: ${recentWalk.petName}\n" +
                        "Distance: ${recentWalk.distance / 1000} km\n" +
                        "Duration: ${recentWalk.duration / 60} mins"

                // Generate static map URL
                if (!recentWalk.routeJson.isNullOrEmpty()) {
                    val routeList: List<LatLng> = Gson().fromJson(
                        recentWalk.routeJson,
                        object : TypeToken<List<LatLng>>() {}.type
                    )
                    val encodedPath = PolyUtil.encode(routeList)
                    val mapUrl =
                        "https://maps.googleapis.com/maps/api/staticmap?size=600x300&path=enc:$encodedPath&key=AIzaSyDCDphkg8XYoT52uNMZjMUzgFWlnwCRHTc"

                    Glide.with(this@MainActivity).load(mapUrl).into(recentWalkMap)
                } else {
                    recentWalkMap.setImageResource(R.drawable.ic_launcher_background)
                }
            } else {
                recentWalkDetails.text = "No recent walks available."
                recentWalkMap.setImageResource(R.drawable.ic_launcher_background)
            }
        }

        // Fetch and display the most recent feeding log
        lifecycleScope.launch {
            val recentFeedingLog = db.feedingLogDao().getMostRecentFeedingLog()

            if (recentFeedingLog != null) {
                val formattedDate = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                    .format(Date(recentFeedingLog.timestamp))
                recentFeedingLogDetails.text = "Pet: ${recentFeedingLog.petName}\nDate: $formattedDate"
            } else {
                recentFeedingLogDetails.text = "No recent feeding logs available."
            }
        }

        // Apply saved theme
        val sharedPreferences = getSharedPreferences("AppPreferences", MODE_PRIVATE)
        val isDarkMode = sharedPreferences.getBoolean("isDarkMode", false)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Link to other activities
        findViewById<CardView>(R.id.petProfilesCard).setOnClickListener {
            startActivity(Intent(this, PetProfilesActivity::class.java))
        }

        findViewById<CardView>(R.id.feedingLogsCard).setOnClickListener {
            startActivity(Intent(this, FeedingLogsActivity::class.java))
        }

        findViewById<CardView>(R.id.settingsCard).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<CardView>(R.id.walkActivityCard).setOnClickListener {
            startActivity(Intent(this, WalkActivity::class.java))
        }
    }
}
