package com.example.petcareapp

import androidx.room.*

@Dao
interface WalkDao {
    @Insert
    suspend fun insertWalk(walk: Walk): Long

    @Query("SELECT * FROM walks WHERE petId = :petId ORDER BY timestamp DESC")
    suspend fun getWalksForPet(petId: Int): List<Walk>
}
