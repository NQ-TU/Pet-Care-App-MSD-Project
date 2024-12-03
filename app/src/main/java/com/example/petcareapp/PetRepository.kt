package com.example.petcareapp

import androidx.annotation.WorkerThread
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import kotlinx.coroutines.flow.Flow

class PetRepository(private val petDao: PetDao) {
    val allPets: Flow<List<Pet>> = petDao.getAllPets()

    @WorkerThread
    suspend fun insert(pet: Pet) {
        petDao.insertPet(pet)
    }

    @WorkerThread
    suspend fun update(pet: Pet) {
        petDao.updatePet(pet)
    }

    @WorkerThread
    suspend fun delete(pet: Pet) {
        petDao.deletePet(pet)
    }

    fun getPetById(id: Int): LiveData<Pet> {
        return petDao.getPetById(id)
    }

}

