package com.safetrace.safetraceapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.safetrace.safetraceapp.data.model.PersonalContact
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonalContactDao {
    
    @Query("SELECT * FROM personal_contacts ORDER BY addedDate DESC")
    fun getAllContacts(): Flow<List<PersonalContact>>
    
    @Query("SELECT * FROM personal_contacts WHERE id = :id")
    suspend fun getContactById(id: Int): PersonalContact?
    
    @Insert
    suspend fun insertContact(contact: PersonalContact): Long
    
    @Update
    suspend fun updateContact(contact: PersonalContact)
    
    @Delete
    suspend fun deleteContact(contact: PersonalContact)
    
    @Query("DELETE FROM personal_contacts")
    suspend fun deleteAllContacts()
}
