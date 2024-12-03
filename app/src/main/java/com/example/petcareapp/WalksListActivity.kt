package com.example.petcareapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * WalksListActivity is responsible for displaying a list of all saved walks
 **/
class WalksListActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView // RecyclerView to display the list of walks


    //Initializes the RecyclerView and loads walk data when the activity is created

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_walks_list)

        // Initialize the RecyclerView and set its layout manager
        recyclerView = findViewById(R.id.recyclerViewWalks)
        recyclerView.layoutManager = LinearLayoutManager(this) // Linear layout for a vertical list

        // Load walks from the database
        loadWalks()
    }


    //Loads walk data from the database using a coroutine
    private fun loadWalks() {
        val database = AppDatabase.getDatabase(this) // Get an instance of the database

        // Perform the database query on a background thread
        CoroutineScope(Dispatchers.IO).launch {
            val walks = database.walkDao().getAllWalks() // Fetch all walks from the database
            // Update the RecyclerView adapter on the main thread
            runOnUiThread {
                recyclerView.adapter = WalkAdapter(walks) // Set the adapter with the fetched data
            }
        }
    }
}
