package com.safetrace.safetraceapp.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safetrace.safetraceapp.data.model.PersonalContact
import com.safetrace.safetraceapp.data.repository.PersonalContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PersonalContactViewModel(private val repository: PersonalContactRepository) : ViewModel() {

    val allContacts = repository.getAllContacts()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addContact(name: String, phoneNumber: String) {
        if (name.isNotBlank() && phoneNumber.isNotBlank()) {
            viewModelScope.launch {
                repository.addContact(name, phoneNumber)
            }
        }
    }

    fun deleteContact(contact: PersonalContact) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }

    fun updateContact(contact: PersonalContact) {
        viewModelScope.launch {
            repository.updateContact(contact)
        }
    }
}
