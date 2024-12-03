package com.example.petcareapp

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import androidx.lifecycle.LiveData

@Dao
interface PetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: Pet): Long

    @Delete
    suspend fun deletePet(pet: Pet)

    @Update
    suspend fun updatePet(pet: Pet)

    @Query("SELECT * FROM pets ORDER BY name ASC")
    fun getAllPets(): Flow<List<Pet>>

    @Query("SELECT * FROM pets WHERE id = :id")
    fun getPetById(id: Int): LiveData<Pet>

}
