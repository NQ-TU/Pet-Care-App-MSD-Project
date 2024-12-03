package com.example.petcareapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.petcareapp.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class PetAdapter(
    private var pets: List<Pet>,
    private val onEditClick: (Pet) -> Unit,
    private val onDeleteClick: (Pet) -> Unit
) : RecyclerView.Adapter<PetAdapter.PetViewHolder>() {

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
//        Card buttons.
        holder.buttonEditPet.setOnClickListener {
            onEditClick(pet)
        }
        holder.buttonDeletePet.setOnClickListener {
            onDeleteClick(pet)
        }
    }

    override fun getItemCount(): Int = pets.size

    class PetViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewPetName: TextView = itemView.findViewById(R.id.textViewPetName)
        val textViewPetBreed: TextView = itemView.findViewById(R.id.textViewPetBreed)
        val textViewPetAge: TextView = itemView.findViewById(R.id.textViewPetAge)
        val textViewPetWeight: TextView = itemView.findViewById(R.id.textViewPetWeight)
        val textViewPetNotes: TextView = itemView.findViewById(R.id.textViewPetNotes)

        val buttonEditPet: ImageButton = itemView.findViewById(R.id.buttonEditPet)
        val buttonDeletePet: ImageButton = itemView.findViewById(R.id.buttonDeletePet)

        val imageViewPetIcon: ImageView = itemView.findViewById(R.id.imageViewPetIcon)
    }

    private fun calculateAgeFromBirthdate(birthdate: String): Int {

        if (birthdate.isNullOrEmpty()) {
            return 0 // Return 0 or an appropriate default age if the birthdate is empty or null
        }
        return try {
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
        } catch (e: Exception) {
            e.printStackTrace()
            return 0
        }
    }



    fun updateData(newPets: List<Pet>) {
        pets = newPets
        notifyDataSetChanged()
    }
}