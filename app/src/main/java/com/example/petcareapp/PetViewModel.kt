package com.example.petcareapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.launch

class PetViewModel(private val repository: PetRepository) : ViewModel() {

    val allPets: LiveData<List<Pet>> = repository.allPets.asLiveData()

    fun insertPet(pet: Pet) = viewModelScope.launch {
        repository.insert(pet)
    }

    fun updatePet(pet: Pet) = viewModelScope.launch {
        repository.update(pet)
    }

    fun deletePet(pet: Pet) = viewModelScope.launch {
        viewModelScope.launch {
            repository.delete(pet)
        }
    }

    fun getPetById(id: Int): LiveData<Pet> {
        return repository.getPetById(id)
    }

}


