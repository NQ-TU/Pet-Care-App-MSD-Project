package com.example.petcareapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feeding_logs")
data class FeedingLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val petId: Int,
    val timestamp: Long,
    val notes: String?
)