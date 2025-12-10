package com.safetrace.safetraceapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "personal_contacts")
data class PersonalContact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val addedDate: Long = System.currentTimeMillis()
)
