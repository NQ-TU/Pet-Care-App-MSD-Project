package com.example.petcareapp

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class PetCareApplication : Application() {
    // Coroutine scope for database operations
    private val applicationScope = CoroutineScope(SupervisorJob())

    // Lazy initialization of the database and repository
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { PetRepository(database.petDao()) }
}

