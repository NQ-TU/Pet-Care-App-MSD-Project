package com.example.petcareapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WalksListActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_walks_list)

        recyclerView = findViewById(R.id.recyclerViewWalks)
        recyclerView.layoutManager = LinearLayoutManager(this)

        loadWalks()
    }

    private fun loadWalks() {
        val database = AppDatabase.getDatabase(this)

        CoroutineScope(Dispatchers.IO).launch {
            val walks = database.walkDao().getAllWalks() // Fetch walks from database
            runOnUiThread {
                recyclerView.adapter = WalkAdapter(walks)
            }
        }
    }
}
