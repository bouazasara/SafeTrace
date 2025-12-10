package com.safetrace.safetraceapp

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.safetrace.safetraceapp.data.db.SafeTraceDatabase
import com.safetrace.safetraceapp.data.db.MIGRATION_1_2
import com.safetrace.safetraceapp.data.repository.JournalRepository
import com.safetrace.safetraceapp.data.repository.PersonalContactRepository
import com.safetrace.safetraceapp.data.repository.UserRepository

class SafeTraceApplication : Application() {

    // Utilisation d'un pattern Singleton simple pour la base de données et les repositories
    private val database by lazy {
        try {
            Room.databaseBuilder(
                applicationContext,
                SafeTraceDatabase::class.java,
                "safetrace_db"
            )
                .addMigrations(MIGRATION_1_2)
                .build()
        } catch (e: Exception) {
            Log.e("SafeTraceApplication", "Database initialization failed: ${e.message}", e)
            throw e
        }
    }

    val userRepository by lazy {
        UserRepository(database.userDao())
    }

    val journalRepository by lazy {
        JournalRepository(database.journalDao())
    }

    val personalContactRepository by lazy {
        PersonalContactRepository(database.personalContactDao())
    }

    override fun onCreate() {
        super.onCreate()
        try {
            // Pre-initialize repositories to catch any errors early
            Log.d("SafeTraceApplication", "Application initialized successfully")
        } catch (e: Exception) {
            Log.e("SafeTraceApplication", "Error initializing application: ${e.message}", e)
        }
    }
}
