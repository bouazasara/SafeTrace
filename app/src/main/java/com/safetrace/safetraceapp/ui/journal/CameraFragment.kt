package com.safetrace.safetraceapp.ui.journal

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.safetrace.safetraceapp.databinding.FragmentCameraBinding
import com.safetrace.safetraceapp.utils.FileHelper
import java.io.File
import java.io.FileOutputStream

class CameraFragment : Fragment() {

    private var _binding: FragmentCameraBinding? = null
    private val binding get() = _binding!!
    private val args: CameraFragmentArgs by navArgs()

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            if (permissions[Manifest.permission.READ_EXTERNAL_STORAGE] == true) {
                openGallery()
            } else {
                Toast.makeText(requireContext(), "Permission refusée", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                copyToAppStorage(uri)
            } catch (exc: Exception) {
                Toast.makeText(requireContext(), "Erreur: ${exc.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            findNavController().popBackStack()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCameraBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvCameraStatus.text = "Sélectionner ${if (args.isPhoto) "une photo" else "une vidéo"} depuis la galerie"
        binding.viewFinder.visibility = View.GONE

        binding.btnCapture.text = if (args.isPhoto) "Sélectionner Photo" else "Sélectionner Vidéo"
        binding.btnCapture.setOnClickListener {
            if (hasGalleryPermission()) {
                openGallery()
            } else {
                requestGalleryPermission()
            }
        }
    }

    private fun hasGalleryPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestGalleryPermission() {
        val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (args.isPhoto) {
                arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            } else {
                arrayOf(Manifest.permission.READ_MEDIA_VIDEO)
            }
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        requestPermissionLauncher.launch(permissions)
    }

    private fun openGallery() {
        val mimeType = if (args.isPhoto) "image/*" else "video/*"
        galleryLauncher.launch(mimeType)
    }

    private fun copyToAppStorage(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val isPhoto = args.isPhoto
                val mediaFile = FileHelper.createMediaFile(requireContext(), isPhoto)
                
                inputStream.use { input ->
                    FileOutputStream(mediaFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val filePath = mediaFile.absolutePath
                val message = if (isPhoto) "Photo importée!" else "Vidéo importée!"
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

                // Navigate back with result on main thread
                binding.root.post {
                    if (isAdded) {
                        try {
                            val key = if (isPhoto) "photoPath" else "videoPath"
                            findNavController().previousBackStackEntry?.savedStateHandle?.set(key, filePath)
                            findNavController().popBackStack()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(requireContext(), "Impossible d'ouvrir le fichier", Toast.LENGTH_SHORT).show()
            }
        } catch (exc: Exception) {
            Toast.makeText(requireContext(), "Erreur: ${exc.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
