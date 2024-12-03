package com.example.petcareapp

import android.content.Context
import androidx.room.Room

object AppModule {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "petcare_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
