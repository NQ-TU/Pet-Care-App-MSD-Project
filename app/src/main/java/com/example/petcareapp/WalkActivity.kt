package com.example.petcareapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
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

class WalkActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var walkAdapter: WalkAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_walk)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Walks"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        val buttonGoForWalk = findViewById<Button>(R.id.buttonGoForWalk)
        buttonGoForWalk.setOnClickListener {
            val intent = Intent(this, TrackWalkActivity::class.java)
            startActivity(intent)
        }

        recyclerView = findViewById(R.id.recyclerViewWalks)
        recyclerView.layoutManager = LinearLayoutManager(this)


        walkAdapter = WalkAdapter(emptyList())
        recyclerView.adapter = walkAdapter

        loadWalks()

        setupSwipeToDelete()
    }

    override fun onResume() {
        super.onResume()
        refreshWalks()
    }

    private fun refreshWalks() {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val walks = db.walkDao().getAllWalks() // Fetch the latest walks from the database
            walkAdapter.updateWalks(walks) // Update the RecyclerView adapter with the new data
        }
    }

    private fun loadWalks() {
        val database = AppDatabase.getDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            val walks = database.walkDao().getAllWalks()
            withContext(Dispatchers.Main) {
                walkAdapter.updateWalks(walks)
            }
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
                val position = viewHolder.adapterPosition // Get the swiped position
                val walk = walkAdapter.walksList[position]

                // Remove the walk from the database
                lifecycleScope.launch {
                    AppDatabase.getDatabase(this@WalkActivity).walkDao().deleteWalk(walk)
                    walkAdapter.removeWalk(position) // Remove from adapter
                }
            }
        }

        // Attach the callback to the RecyclerView
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(recyclerView)
    }
}
