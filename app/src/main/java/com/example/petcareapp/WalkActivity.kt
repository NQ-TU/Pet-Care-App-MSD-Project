package com.example.petcareapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.recyclerview.widget.ItemTouchHelper
import kotlinx.coroutines.flow.firstOrNull

/**
 * This activity is responsible for displaying a list of recorded walks and allowing users
 * to start a new walk or also delete previous walks via swipe gestures.
 */
class WalkActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView // RecyclerView for displaying the list of walks
    private lateinit var walkAdapter: WalkAdapter // Adapter for managing walk items in the RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_walk)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Walks"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish() // Close the activity when the back button is clicked
        }

        // Button to start tracking a new walk
        val buttonGoForWalk = findViewById<Button>(R.id.buttonGoForWalk)
        buttonGoForWalk.setOnClickListener {
            showPetSelectionDialog() // Show the dialog to select a pet
//            val intent = Intent(this, TrackWalkActivity::class.java) // Jump to TrackWalkActivity
//            startActivity(intent)
        }



        // Initialize RecyclerView and its adapter
        recyclerView = findViewById(R.id.recyclerViewWalks)
        recyclerView.layoutManager = LinearLayoutManager(this)

        walkAdapter = WalkAdapter(emptyList()) // Create adapter with an empty list initially
        recyclerView.adapter = walkAdapter // Attach the adapter to the RecyclerView

        loadWalks() // Load walks from the database into the RecyclerView

        setupSwipeToDelete() // Setup swipe functionality to delete walks
    }

    override fun onResume() {
        super.onResume()
        refreshWalks() // Refresh the walk list when returning to the activity
    }

    private fun refreshWalks() {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val walks = db.walkDao().getAllWalks() // Fetch all walks from the database
            walkAdapter.updateWalks(walks) // Update the adapter with the new walk data
        }
    }

     //Load walks from the database on a background thread and update the RecyclerView.
    private fun loadWalks() {
        val database = AppDatabase.getDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            val walks = database.walkDao().getAllWalks() // Get all walks from the database
            withContext(Dispatchers.Main) {
                walkAdapter.updateWalks(walks) // Update UI with fetched data on the main thread
            }
        }
    }

     //swipe-to-delete functionality for removing walks from the list and database.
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
                val position = viewHolder.adapterPosition // Get the position of the swiped item
                val walk = walkAdapter.walksList[position] // Get the walk associated with that position

                // Remove the walk from the database
                lifecycleScope.launch {
                    AppDatabase.getDatabase(this@WalkActivity).walkDao().deleteWalk(walk) // Delete the walk
                    walkAdapter.removeWalk(position)
                }
            }
        }

        // Attach the swipe-to-delete callback to the RecyclerView
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }

    private var selectedPet: Pet? = null // To store the selected pet for the walk.

    private fun showPetSelectionDialog() {
        lifecycleScope.launch {
            val petList = AppDatabase.getDatabase(this@WalkActivity).petDao().getAllPets()
            val pets = petList.firstOrNull() // Get the first emitted value of Flow.
            if (pets.isNullOrEmpty()) {
                Toast.makeText(
                    this@WalkActivity,
                    "No pets available for this walk.",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }

            val petNames = pets.map { it.name }.toTypedArray()

            AlertDialog.Builder(this@WalkActivity)
                .setTitle("Select Pet")
                .setItems(petNames) { _, which ->
                    selectedPet = pets[which]
                    Toast.makeText(this@WalkActivity, "Selected ${selectedPet?.name}", Toast.LENGTH_SHORT).show()

                    // Start TrackWalkActivity and pass the pet info
                    val intent = Intent(this@WalkActivity, TrackWalkActivity::class.java)
                    intent.putExtra("PET_ID", selectedPet?.id)
                    intent.putExtra("PET_NAME", selectedPet?.name)
                    startActivity(intent)
                }
                .setNegativeButton("Cancel", null)
                .show()

        }
    }

    private fun saveWalk(routeJson: String, distance: Float, duration: Int, steps: Int) {
        if (selectedPet == null) {
            Toast.makeText(this, "Please select a pet before starting the walk.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val walk = Walk(
                distance = distance,
                duration = duration,
                steps = steps,
                timestamp = System.currentTimeMillis(),
                routeJson = routeJson,
                petId = selectedPet!!.id,
                petName = selectedPet!!.name
            )
            AppDatabase.getDatabase(this@WalkActivity).walkDao().insertWalk(walk)
            Toast.makeText(this@WalkActivity, "Walk saved for ${selectedPet?.name}.", Toast.LENGTH_SHORT).show()
            loadWalks() // Refresh the list of walks
        }
    }
}
