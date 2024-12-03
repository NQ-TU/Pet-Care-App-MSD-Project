package com.example.petcareapp

import androidx.room.*

/**
 * Data Access Object (DAO) interface for managing operations on the 'walks' table in the database.
 * Provides methods for inserting, querying, and deleting walk records.
 */
@Dao
interface WalkDao {

    //nserts a new walk into the database.
    @Insert
    suspend fun insertWalk(walk: Walk): Long

    //Retrieves a walk by its unique ID.
    @Query("SELECT * FROM walks WHERE id = :walkId")
    suspend fun getWalkById(walkId: Int): Walk


    //Retrieves all walks from the database, ordered by timestamp in descending order.
    @Query("SELECT * FROM walks ORDER BY timestamp DESC")
    suspend fun getAllWalks(): List<Walk>

    @Query("SELECT * FROM walks ORDER BY timestamp DESC LIMIT 1")
    suspend fun getMostRecentWalk(): Walk?

    //Deletes a specific walk from the database.
    @Delete
    suspend fun deleteWalk(walk: Walk)
}
