package com.safetrace.safetraceapp.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.safetrace.safetraceapp.data.model.JournalEntry
import com.safetrace.safetraceapp.data.model.PersonalContact
import com.safetrace.safetraceapp.data.model.User

// Migration from version 1 to 2: Add PersonalContact table
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            """CREATE TABLE IF NOT EXISTS personal_contacts (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                phoneNumber TEXT NOT NULL,
                addedDate INTEGER NOT NULL
            )"""
        )
    }
}

@Database(entities = [User::class, JournalEntry::class, PersonalContact::class], version = 2, exportSchema = false)
abstract class SafeTraceDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun journalDao(): JournalDao
    abstract fun personalContactDao(): PersonalContactDao
}
