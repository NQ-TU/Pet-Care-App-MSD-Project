package com.example.petcareapp

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class FeedingLogsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var feedingLogAdapter: FeedingLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feeding_logs)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Feeding Logs"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val buttonLogFeeding = findViewById<Button>(R.id.buttonLogFeeding)
        buttonLogFeeding.setOnClickListener {
            showPetSelectionDialog() // Add functionality to select a pet
        }

        recyclerView = findViewById(R.id.recyclerViewFeedingLogs)
        feedingLogAdapter = FeedingLogAdapter(emptyList()) // Adapter setup
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = feedingLogAdapter

        setupSwipeToDelete()
        loadFeedingLogs() // Load existing logs from database
    }

    private fun loadFeedingLogs() {
        lifecycleScope.launch {
            val feedingLogs = AppDatabase.getDatabase(this@FeedingLogsActivity).feedingLogDao().getAllFeedingLogs()
            feedingLogAdapter.updateFeedingLogs(feedingLogs)
        }
    }

    private fun showPetSelectionDialog() {
        lifecycleScope.launch {
            val petList = AppDatabase.getDatabase(this@FeedingLogsActivity).petDao().getAllPets()
            val pets = petList.firstOrNull() // Use Flow's extension to get the first emitted value
            if (pets.isNullOrEmpty()) {
                Toast.makeText(
                    this@FeedingLogsActivity,
                    "No pets available to log feeding.",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val petNames = pets.map { it.name }.toTypedArray()

            // Show an AlertDialog for pet selection
            AlertDialog.Builder(this@FeedingLogsActivity)
                .setTitle("Select Pet")
                .setItems(petNames) { _, which ->
                    val selectedPet = pets[which]
                    logFeedingForPet(selectedPet)
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }


    private fun logFeedingForPet(selectedPet: Pet) {
        lifecycleScope.launch {
            val feedingLog = FeedingLog(
                petId = selectedPet.id,
                petName = selectedPet.name,
                timestamp = System.currentTimeMillis()
            )
            AppDatabase.getDatabase(this@FeedingLogsActivity)
                .feedingLogDao()
                .insertFeedingLog(feedingLog)

            loadFeedingLogs()
        }
    }

    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val feedingLog = feedingLogAdapter.getFeedingLogAt(position)

                // Remove the feeding log from the database
                lifecycleScope.launch {
                    AppDatabase.getDatabase(this@FeedingLogsActivity)
                        .feedingLogDao()
                        .deleteFeedingLog(feedingLog)

                    // Refresh the list
                    loadFeedingLogs()
                }
            }
        }

        // Attach the callback to the RecyclerView
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
