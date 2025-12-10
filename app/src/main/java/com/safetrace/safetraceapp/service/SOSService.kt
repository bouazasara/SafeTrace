package com.safetrace.safetraceapp.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.safetrace.safetraceapp.MainActivity
import com.safetrace.safetraceapp.R
import com.safetrace.safetraceapp.SafeTraceApplication
import com.safetrace.safetraceapp.utils.LocationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SOSService : Service() {

    companion object {
        const val ACTION_SEND_SOS = "ACTION_SEND_SOS"
        const val ACTION_CALL_EMERGENCY = "ACTION_CALL_EMERGENCY"
    }

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private val CHANNEL_ID = "SOS_CHANNEL"
    private val NOTIFICATION_ID = 101

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_SEND_SOS -> {
                // Execute SOS sequence asynchronously
                serviceScope.launch {
                    // Show AOD circle on locked screen
                    showAODCircle()
                    // Call emergency contact
                    callEmergencyContact()
                }
            }
            ACTION_CALL_EMERGENCY -> {
                serviceScope.launch {
                    callEmergencyContact()
                }
            }
        }
        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "SafeTrace SOS Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun buildNotification() =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.sos_notification_title))
            .setContentText(getString(R.string.sos_notification_text))
            .setSmallIcon(R.drawable.ic_positive)
            .setContentIntent(getPendingIntent())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

    private fun getPendingIntent(): PendingIntent {
        val notificationIntent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
    }

    private suspend fun callEmergencyContact() {
        try {
            // Retrieve emergency contact from SharedPreferences (where it's saved in SettingsFragment)
            val sharedPrefs = com.safetrace.safetraceapp.utils.SharedPreferencesManager(this)
            val emergencyContact = sharedPrefs.getEmergencyContact()

            Log.d("SOSService", "Emergency contact retrieved: $emergencyContact")

            if (emergencyContact.isNullOrEmpty()) {
                Log.e("SOSService", "Numéro de contact d'urgence non configuré.")
                return
            }

            if (ContextCompat.checkSelfPermission(
                    this@SOSService,
                    Manifest.permission.CALL_PHONE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                try {
                    // Clean up the phone number
                    val cleanNumber = emergencyContact.replace(Regex("[^0-9+]"), "")
                    Log.d("SOSService", "Calling: $cleanNumber")
                    
                    val callIntent = Intent(Intent.ACTION_CALL).apply {
                        data = Uri.parse("tel:$cleanNumber")
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(callIntent)
                    Log.i("SOSService", "Appel d'urgence initié vers $cleanNumber")
                    
                    // Wait 3 seconds before sending WhatsApp message
                    kotlinx.coroutines.delay(3000)
                } catch (e: Exception) {
                    Log.e("SOSService", "Erreur lors de l'appel: ${e.message}")
                }
            } else {
                Log.e("SOSService", "Permission CALL_PHONE not granted")
            }
        } catch (exc: Exception) {
            Log.e("SOSService", "Erreur dans callEmergencyContact: ${exc.message}")
        }
    }

    private fun showAODCircle() {
        // AOD circle functionality removed for simplification
        Log.d("SOSService", "SOS triggered")
    }
}
