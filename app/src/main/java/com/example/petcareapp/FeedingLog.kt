package com.example.petcareapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "feedinglog")
data class FeedingLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val petId: Int,
    val petName: String,
    val timestamp: Long
)