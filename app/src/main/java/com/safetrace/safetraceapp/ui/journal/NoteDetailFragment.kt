package com.safetrace.safetraceapp.ui.journal

import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.safetrace.safetraceapp.ViewModelFactory
import com.safetrace.safetraceapp.data.model.JournalEntry
import com.safetrace.safetraceapp.databinding.FragmentNoteDetailBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoteDetailFragment : Fragment() {

    private var _binding: FragmentNoteDetailBinding? = null
    private val binding get() = _binding!!
    private val journalViewModel: JournalViewModel by viewModels {
        ViewModelFactory(requireActivity().application)
    }
    private val args: NoteDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val entryId = args.entryId

        // Récupérer l'entrée du journal
        journalViewModel.allEntries.observe(viewLifecycleOwner) { entries ->
            val entry = entries.find { it.id == entryId }
            if (entry != null) {
                displayEntry(entry)
            }
        }

        // Bouton de suppression
        binding.btnDeleteEntry.setOnClickListener {
            journalViewModel.allEntries.value?.find { it.id == entryId }?.let { entry ->
                journalViewModel.deleteEntry(entry)
                findNavController().popBackStack()
            }
        }

        // Bouton de retour
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun displayEntry(entry: JournalEntry) {
        // Afficher le timestamp
        val dateFormat = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.getDefault())
        binding.tvDetailTimestamp.text = dateFormat.format(Date(entry.timestamp))

        // Afficher le texte
        binding.tvDetailEntryText.text = entry.text

        // Afficher la photo si existe
        if (!entry.photoPath.isNullOrEmpty()) {
            val photoFile = File(entry.photoPath)
            if (photoFile.exists()) {
                val bitmap = BitmapFactory.decodeFile(entry.photoPath)
                binding.ivDetailPhoto.setImageBitmap(bitmap)
                binding.ivDetailPhoto.visibility = View.VISIBLE
            } else {
                binding.ivDetailPhoto.visibility = View.GONE
            }
        } else {
            binding.ivDetailPhoto.visibility = View.GONE
        }

        // Afficher la vidéo si existe
        if (!entry.videoPath.isNullOrEmpty()) {
            val videoFile = File(entry.videoPath)
            if (videoFile.exists()) {
                binding.tvVideoIndicator.text = "📹 Vidéo jointe: ${videoFile.name}"
                binding.tvVideoIndicator.visibility = View.VISIBLE
            } else {
                binding.tvVideoIndicator.visibility = View.GONE
            }
        } else {
            binding.tvVideoIndicator.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
