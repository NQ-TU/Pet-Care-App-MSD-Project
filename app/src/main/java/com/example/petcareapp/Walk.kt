package com.example.petcareapp

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data class representing a walk, stored in the database.
 * Uses Room annotations to define the table schema.
 */
@Entity(tableName = "walks") // Define as a Room entity with the table name "walks".
data class Walk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // Primary key, auto-generated for each new walk.
    val distance: Float,
    val duration: Int,
    val steps: Int,
    val timestamp: Long,
    val routeJson: String, // JSON string representing the walk's route (list of coordinates).
    val notes: String? = null, // Optional notes added by the user about the walk.
    val petId: Int,
    val petName: String
)
