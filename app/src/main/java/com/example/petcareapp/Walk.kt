package com.example.petcareapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "walks")
data class Walk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val petId: Int,
    val distance: Float,
    val duration: Int,
    val timestamp: Long,
    val notes: String?
)