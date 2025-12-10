package com.safetrace.safetraceapp.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.safetrace.safetraceapp.ViewModelFactory
import com.safetrace.safetraceapp.databinding.FragmentSettingsBinding
import com.safetrace.safetraceapp.ui.auth.UserViewModel
import com.safetrace.safetraceapp.ui.journal.JournalViewModel
import com.safetrace.safetraceapp.utils.DataExporter
import com.safetrace.safetraceapp.utils.ThemeManager
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var userViewModel: UserViewModel
    private lateinit var journalViewModel: JournalViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        userViewModel = ViewModelProvider(this, ViewModelFactory(requireActivity().application)).get(UserViewModel::class.java)
        journalViewModel = ViewModelProvider(this, ViewModelFactory(requireActivity().application)).get(JournalViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Dark Mode Toggle
        binding.switchDarkMode.isChecked = ThemeManager.isDarkModeEnabled(requireContext())
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            ThemeManager.setDarkMode(requireContext(), isChecked)
        }

        // Afficher le contact d'urgence actuel
        binding.etEmergencyContactSettings.setText(userViewModel.getEmergencyContactNumber())

        binding.btnSaveEmergencyContact.setOnClickListener {
            saveEmergencyContact()
        }

        binding.btnChangePassword.setOnClickListener {
            Toast.makeText(requireContext(), "Fonctionnalité de changement de mot de passe à implémenter.", Toast.LENGTH_SHORT).show()
        }

        binding.btnExportData.setOnClickListener {
            exportData()
        }

        // Hide manage contacts button for now
        binding.btnManageContacts.visibility = View.GONE
    }

    private fun exportData() {
        lifecycleScope.launch {
            try {
                val entries = journalViewModel.allEntries.value ?: emptyList()
                val exportPath = DataExporter.exportJournalData(requireContext(), entries)
                Toast.makeText(
                    requireContext(),
                    "Données exportées vers:\n$exportPath",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Erreur lors de l'export: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun saveEmergencyContact() {
        val newContact = binding.etEmergencyContactSettings.text.toString().trim()
        if (newContact.isNotEmpty()) {
            userViewModel.saveEmergencyContact(newContact)
            Toast.makeText(requireContext(), "Contact d'urgence mis à jour.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Le numéro de contact ne peut pas être vide.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


