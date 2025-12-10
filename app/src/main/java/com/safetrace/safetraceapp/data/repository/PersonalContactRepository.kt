package com.safetrace.safetraceapp.data.repository

import com.safetrace.safetraceapp.data.db.PersonalContactDao
import com.safetrace.safetraceapp.data.model.PersonalContact
import kotlinx.coroutines.flow.Flow

class PersonalContactRepository(private val personalContactDao: PersonalContactDao) {

    fun getAllContacts(): Flow<List<PersonalContact>> = personalContactDao.getAllContacts()

    suspend fun addContact(name: String, phoneNumber: String): Long {
        val contact = PersonalContact(name = name, phoneNumber = phoneNumber)
        return personalContactDao.insertContact(contact)
    }

    suspend fun updateContact(contact: PersonalContact) {
        personalContactDao.updateContact(contact)
    }

    suspend fun deleteContact(contact: PersonalContact) {
        personalContactDao.deleteContact(contact)
    }

    suspend fun getContactById(id: Int): PersonalContact? {
        return personalContactDao.getContactById(id)
    }
}
