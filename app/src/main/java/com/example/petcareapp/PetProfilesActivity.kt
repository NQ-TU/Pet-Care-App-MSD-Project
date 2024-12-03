package com.example.petcareapp

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.widget.Toolbar
import android.view.View
import android.widget.TextView
import android.view.MenuItem
import android.view.Menu
import android.content.Intent

class PetProfilesActivity : AppCompatActivity() {

    private lateinit var petAdapter: PetAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var petViewModel: PetViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pet_profiles)

//        Toolbar, can't get it to go back to mainactivity when back is pressed, I feel its something simple.
        val toolbar = findViewById<Toolbar>(R.id.pet_profile_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Setup RecyclerView and Adapter
        recyclerView = findViewById(R.id.recyclerViewPets)
        petAdapter = PetAdapter(
            pets = emptyList(),
            onEditClick = { pet ->
                // Edit pet
                val intent = Intent(this, PetAddEdit::class.java)
                intent.putExtra("EXTRA_PET_ID", pet.id)
                startActivity(intent)
            },
            onDeleteClick = { pet ->
                // Delete pet
                petViewModel.deletePet(pet)
            }
        )
//        petAdapter = PetAdapter(emptyList())
        recyclerView.adapter = petAdapter

        // Setup ViewModel
        petViewModel = ViewModelProvider(
            this,
            PetViewModelFactory((application as PetCareApplication).repository)
        ).get(PetViewModel::class.java)

        petViewModel.allPets.observe(this) { pets ->
            if (pets.isEmpty()) {
                recyclerView.visibility = View.GONE
                findViewById<TextView>(R.id.textViewNoPets).visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                findViewById<TextView>(R.id.textViewNoPets).visibility = View.GONE
                petAdapter.updateData(pets)
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                // Navigate back to MainActivity, it should anyways.
                finish()
                return true
            }
            R.id.action_add_pet -> {
                val intent = Intent(this, PetAddEdit::class.java)
                startActivity(intent)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_pet_profiles, menu)
        return true
    }
}