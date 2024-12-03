package com.example.petcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.petcareapp.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class PetAdapter(private var pets: List<Pet>) : RecyclerView.Adapter<PetAdapter.PetViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PetViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pet_card, parent, false)
        return PetViewHolder(view)
    }

    override fun onBindViewHolder(holder: PetViewHolder, position: Int) {
        val pet = pets[position]

        holder.textViewPetName.text = pet.name
        holder.textViewPetBreed.text = "Breed: ${pet.breed}"
        holder.textViewPetAge.text = "Age: ${calculateAgeFromBirthdate(pet.birthdate)} years"
        holder.textViewPetWeight.text = "Weight: ${pet.weight} kg"
        holder.textViewPetNotes.text = "Notes: ${pet.notes ?: "No additional notes"}"
        // more properties as required
    }

    override fun getItemCount(): Int = pets.size

    class PetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewPetName: TextView = itemView.findViewById(R.id.textViewPetName)
        val textViewPetBreed: TextView = itemView.findViewById(R.id.textViewPetBreed)
        val textViewPetAge: TextView = itemView.findViewById(R.id.textViewPetAge)
        val textViewPetWeight: TextView = itemView.findViewById(R.id.textViewPetWeight)
        val textViewPetNotes: TextView = itemView.findViewById(R.id.textViewPetNotes)

        val imageViewPetIcon: ImageView = itemView.findViewById(R.id.imageViewPetIcon)
    }

    private fun calculateAgeFromBirthdate(birthdate: String): Int {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val birthDate = dateFormat.parse(birthdate)
        val currentDate = Calendar.getInstance()
        val birthCalendar = Calendar.getInstance()
        birthCalendar.time = birthDate
        val age = currentDate.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)

        // If birthday hasn't occurred yet this year, subtract 1 from age
        if (currentDate.get(Calendar.MONTH) < birthCalendar.get(Calendar.MONTH) ||
            (currentDate.get(Calendar.MONTH) == birthCalendar.get(Calendar.MONTH) && currentDate.get(Calendar.DAY_OF_MONTH) < birthCalendar.get(Calendar.DAY_OF_MONTH))) {
            return age - 1
        }
        return age
    }



    fun updateData(newPets: List<Pet>) {
        pets = newPets
        notifyDataSetChanged()
    }
}