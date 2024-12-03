package com.example.petcareapp

import androidx.room.*

@Dao
interface FeedingLogDao {
    @Insert
    suspend fun insertLog(log: FeedingLog): Long

    @Query("SELECT * FROM feeding_logs WHERE petId = :petId ORDER BY timestamp DESC")
    suspend fun getLogsForPet(petId: Int): List<FeedingLog>
}
