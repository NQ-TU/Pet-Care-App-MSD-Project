package com.example.petcareapp

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface FeedingLogDao {

    @Insert
    suspend fun insertFeedingLog(feedingLog: FeedingLog)

    @Delete
    suspend fun deleteFeedingLog(feedingLog: FeedingLog)

    @Query("SELECT * FROM feedinglog ORDER BY timestamp DESC")
    suspend fun getAllFeedingLogs(): List<FeedingLog>

    @Query("SELECT * FROM feedinglog ORDER BY timestamp DESC LIMIT 1")
    suspend fun getMostRecentFeedingLog(): FeedingLog?
}