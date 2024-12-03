package com.example.petcareapp

import android.os.Bundle
import android.app.DatePickerDialog
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.activity.viewModels
import com.example.petcareapp.PetViewModel


class PetAddEdit : AppCompatActivity() {
    private val petViewModel: PetViewModel by viewModels {
        PetViewModelFactory((application as PetCareApplication).repository)
    }
    private lateinit var birthdateEditText: EditText
    private lateinit var seekBarPetWeight: SeekBar
    private lateinit var weightTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pet_add_edit)

        val nameEditText = findViewById<EditText>(R.id.edit_pet_name)
        val breedEditText = findViewById<EditText>(R.id.edit_pet_breed)
        birthdateEditText = findViewById<EditText>(R.id.edit_pet_age)
        val notesEditText = findViewById<EditText>(R.id.edit_pet_notes)
        val saveButton = findViewById<Button>(R.id.button_save)

        setupWeightSeekBar()
        setupBirthdatePicker()


        val petId = intent.getIntExtra("EXTRA_PET_ID", -1)

        if (petId != -1) {
            petViewModel.getPetById(petId).observe(this) { pet ->
                nameEditText.setText(pet.name)
                breedEditText.setText(pet.breed)
                birthdateEditText.setText(pet.birthdate)
                seekBarPetWeight.progress = pet.weight?.toInt() ?: 0
                notesEditText.setText(pet.notes)
            }
        }

        saveButton.setOnClickListener {
            val pet = Pet(
                id = if (petId != -1) petId else 0,
                name = nameEditText.text.toString(),
                breed = breedEditText.text.toString(),
                birthdate = birthdateEditText.text.toString(),
                weight = weightTextView.text.split(" ").get(1).toFloat(),
                notes = notesEditText.text.toString()
            )
            if (petId != -1) {
                petViewModel.updatePet(pet)
            }
            else {
                petViewModel.insertPet(pet)
            }
            finish()
        }
    }

    private fun setupBirthdatePicker() {
        birthdateEditText.setOnClickListener { showDatePickerDialog() }
    }

    private fun setupWeightSeekBar() {
        seekBarPetWeight = findViewById(R.id.seekBar_pet_weight)
        weightTextView = findViewById(R.id.weightTextView)
        seekBarPetWeight.max = 120 // max weight (heaviest dogs mastiffs weigh at most 110kg) ~

        seekBarPetWeight.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                weightTextView.text = "Weight: $progress Kilograms"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) {}

            override fun onStopTrackingTouch(seekBar: SeekBar) {}
        })
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            birthdateEditText.setText(dateFormat.format(selectedDate.time))
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }
}