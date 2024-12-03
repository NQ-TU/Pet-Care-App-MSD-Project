package com.example.petcareapp

import androidx.room.*

@Dao
interface WalkDao {
    @Insert
    suspend fun insertWalk(walk: Walk): Long

    @Query("SELECT * FROM walks WHERE id = :walkId")
    suspend fun getWalkById(walkId: Int): Walk

    @Query("SELECT * FROM walks ORDER BY timestamp DESC")
    suspend fun getAllWalks(): List<Walk>

    @Delete
    suspend fun deleteWalk(walk: Walk)
}
