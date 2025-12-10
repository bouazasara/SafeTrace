package com.safetrace.safetraceapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.safetrace.safetraceapp.data.repository.UserRepository
import com.safetrace.safetraceapp.databinding.ActivityMainBinding
import com.safetrace.safetraceapp.ui.emergency.EmergencyActivity
import com.safetrace.safetraceapp.utils.LocationHelper
import com.safetrace.safetraceapp.utils.SharedPreferencesManager
import com.safetrace.safetraceapp.utils.ThemeManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var userRepository: UserRepository
    
    private var volumeButtonTapCount = 0
    private var lastVolumeTapTime = 0L
    private val VOLUME_TAP_THRESHOLD = 2000 // 2 seconds
    private val REQUIRED_VOLUME_TAPS = 4

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Gérer les résultats des permissions
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            // Apply saved theme before onCreate
            ThemeManager.isDarkModeEnabled(this).let { isDark ->
                if (isDark) {
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
                } else {
                    androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
                }
            }
            
            super.onCreate(savedInstanceState)
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            userRepository = (application as SafeTraceApplication).userRepository
            
            // Start the volume button monitor service for SOS detection
            // This allows SOS to work even when the app is closed
            startVolumeButtonMonitorService()

            setupNavigation()
            requestNecessaryPermissions()
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate: ${e.message}", e)
            finish()
        }
    }

    private fun startVolumeButtonMonitorService() {
        // Temporarily disabled to debug crash
        Log.d("MainActivity", "VolumeButtonMonitorService startup disabled for debugging")
        /*
        try {
            val serviceIntent = Intent(this, com.safetrace.safetraceapp.service.VolumeButtonMonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    startForegroundService(serviceIntent)
                } catch (e: Exception) {
                    Log.w("MainActivity", "Cannot start foreground service: ${e.message}")
                    startService(serviceIntent)
                }
            } else {
                startService(serviceIntent)
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Failed to start VolumeButtonMonitorService: ${e.message}")
            // Don't crash the app if service fails to start
        }
        */
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return handleVolumeTap()
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            return true
        }
        return super.onKeyUp(keyCode, event)
    }

    private fun handleVolumeTap(): Boolean {
        val currentTime = System.currentTimeMillis()
        
        // Reset if too much time has passed
        if (currentTime - lastVolumeTapTime > VOLUME_TAP_THRESHOLD) {
            volumeButtonTapCount = 1
        } else {
            volumeButtonTapCount++
        }
        
        lastVolumeTapTime = currentTime
        Log.d("VolumeTap", "Volume tap count: $volumeButtonTapCount")
        
        if (volumeButtonTapCount >= REQUIRED_VOLUME_TAPS) {
            Log.d("VolumeTap", "Emergency triggered!")
            EmergencyActivity.startEmergency(this)
            volumeButtonTapCount = 0
            return true
        }
        
        return true
    }

    private fun setupNavigation() {
        try {
            val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as? NavHostFragment
                ?: throw IllegalStateException("NavHostFragment not found")
            val navController = navHostFragment.navController

            // Configuration de la BottomNavigationView
            binding.bottomNavigation.setupWithNavController(navController)

            // Masquer la BottomNavigationView sur les fragments d'authentification/enregistrement
            navController.addOnDestinationChangedListener { _, destination, _ ->
                when (destination.id) {
                    R.id.authFragment, R.id.registrationFragment, R.id.cameraFragment, R.id.addEntryFragment -> {
                        binding.bottomNavigation.visibility = View.GONE
                    }
                    else -> {
                        binding.bottomNavigation.visibility = View.VISIBLE
                    }
                }
            }

            // Vérification de l'enregistrement de l'utilisateur pour définir le point de départ
            lifecycleScope.launch {
                val isRegistered = userRepository.isUserRegistered()
                if (!isRegistered) {
                    // Première ouverture, naviguer vers l'enregistrement
                    navController.navigate(R.id.registrationFragment)
                }
                // Sinon, le graph démarre déjà sur authFragment
            }
        } catch (e: Exception) {
            Log.e("MainActivity", "Error in navigation setup: ${e.message}", e)
        }
    }

    private fun requestNecessaryPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        // Permission caméra
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CAMERA)
        }

        // Permission localisation
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        // Permission appel téléphonique
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.CALL_PHONE)
        }

        // Permission SMS
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) 
            != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.SEND_SMS)
        }

        // Permission notification (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}
