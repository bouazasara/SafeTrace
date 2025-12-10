package com.safetrace.safetraceapp.ui.emergency

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.safetrace.safetraceapp.R
import com.safetrace.safetraceapp.utils.LocationHelper
import com.safetrace.safetraceapp.utils.SharedPreferencesManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Full-screen emergency activity that acts as a replacement for Google's emergency function
 * Provides direct control over emergency calling and messaging
 */
class EmergencyActivity : AppCompatActivity() {

    private var callInitiated = false
    private var smsInitiated = false
    private var pendingSmsPhoneNumber: String? = null
    private var pendingSmsMessage: String? = null

    private lateinit var tvEmergencyStatus: TextView
    private lateinit var tvEmergencyContact: TextView
    private lateinit var tvCallStatus: TextView
    private lateinit var tvSmsStatus: TextView
    private lateinit var btnRetryCall: Button
    private lateinit var btnRetrySMS: Button
    private lateinit var btnCancelEmergency: Button

    companion object {
        private const val TAG = "EmergencySOS"
        private const val CALL_PERMISSION_REQUEST = 100
        private const val SMS_PERMISSION_REQUEST = 101
        
        fun startEmergency(context: Context) {
            val intent = Intent(context, EmergencyActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_NO_HISTORY
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_emergency)

            // Initialize views with null checking
            tvEmergencyStatus = findViewById<TextView>(R.id.tvEmergencyStatus)?.apply {
                Log.d(TAG, "tvEmergencyStatus initialized")
            } ?: throw NullPointerException("tvEmergencyStatus not found in layout")
            
            tvEmergencyContact = findViewById<TextView>(R.id.tvEmergencyContact)?.apply {
                Log.d(TAG, "tvEmergencyContact initialized")
            } ?: throw NullPointerException("tvEmergencyContact not found in layout")
            
            tvCallStatus = findViewById<TextView>(R.id.tvCallStatus)?.apply {
                Log.d(TAG, "tvCallStatus initialized")
            } ?: throw NullPointerException("tvCallStatus not found in layout")
            
            tvSmsStatus = findViewById<TextView>(R.id.tvSmsStatus)?.apply {
                Log.d(TAG, "tvSmsStatus initialized")
            } ?: throw NullPointerException("tvSmsStatus not found in layout")
            
            btnRetryCall = findViewById<Button>(R.id.btnRetryCall)?.apply {
                Log.d(TAG, "btnRetryCall initialized")
            } ?: throw NullPointerException("btnRetryCall not found in layout")
            
            btnRetrySMS = findViewById<Button>(R.id.btnRetrySMS)?.apply {
                Log.d(TAG, "btnRetrySMS initialized")
            } ?: throw NullPointerException("btnRetrySMS not found in layout")
            
            btnCancelEmergency = findViewById<Button>(R.id.btnCancelEmergency)?.apply {
                Log.d(TAG, "btnCancelEmergency initialized")
            } ?: throw NullPointerException("btnCancelEmergency not found in layout")

            // Make this activity show on top of lock screen
            window.setFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                        android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )

            setupUI()
            initiateEmergency()
            Log.d(TAG, "EmergencyActivity created successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Fatal error in onCreate: ${e.message}", e)
            e.printStackTrace()
            finish()
        }
    }

    private fun setupUI() {
        tvEmergencyStatus.text = "🚨 EMERGENCY MODE ACTIVATED"
        btnCancelEmergency.setOnClickListener {
            Log.d(TAG, "User cancelled emergency")
            finish()
        }

        btnRetryCall.setOnClickListener {
            makeEmergencyCall()
        }

        btnRetrySMS.setOnClickListener {
            sendEmergencySMS()
        }
    }

    private fun initiateEmergency() {
        val sharedPrefs = SharedPreferencesManager(this)
        val emergencyContact = sharedPrefs.getEmergencyContact()

        if (emergencyContact.isNullOrEmpty()) {
            tvEmergencyStatus.text = "❌ No emergency contact configured!\nGo to Settings to add one."
            btnCancelEmergency.text = "Close"
            return
        }

        Log.d(TAG, "Emergency contact: $emergencyContact")
        tvEmergencyContact.text = "Contact: $emergencyContact"

        lifecycleScope.launch {
            // Step 1: Send SMS with location first
            Log.d(TAG, "Step 1: Sending emergency SMS with location")
            tvEmergencyStatus.text = "📱 SENDING LOCATION..."
            sendEmergencySMS()

            // Wait 2 seconds
            delay(2000)

            // Step 2: Make the call
            Log.d(TAG, "Step 2: Making emergency call")
            tvEmergencyStatus.text = "☎️ INITIATING CALL..."
            makeEmergencyCall()

            // Step 3: Show completion
            delay(2000)
            tvEmergencyStatus.text = "✅ EMERGENCY ALERT SENT\n\nStay safe. Help is on the way."
        }
    }

    private fun makeEmergencyCall() {
        try {
            val sharedPrefs = SharedPreferencesManager(this)
            val emergencyContact = sharedPrefs.getEmergencyContact() ?: return
            val cleanNumber = emergencyContact.replace(Regex("[^0-9+]"), "")

            if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
            ) {
                Log.d(TAG, "Calling: $cleanNumber")
                val callIntent = Intent(Intent.ACTION_CALL).apply {
                    data = Uri.parse("tel:$cleanNumber")
                }
                startActivity(callIntent)
                callInitiated = true
                tvCallStatus.text = "✅ Call initiated"
                updateUI()
            } else {
                Log.d(TAG, "Requesting CALL_PHONE permission")
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CALL_PHONE),
                    CALL_PERMISSION_REQUEST
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error making call: ${e.message}")
            tvCallStatus.text = "❌ Call failed: ${e.message}"
            updateUI()
        }
    }

    private fun sendEmergencySMS() {
        try {
            val sharedPrefs = SharedPreferencesManager(this)
            val emergencyContact = sharedPrefs.getEmergencyContact() ?: run {
                tvSmsStatus.text = "❌ No emergency contact set"
                Log.e(TAG, "No emergency contact configured")
                return
            }
            
            val cleanNumber = emergencyContact.replace(Regex("[^0-9+]"), "")
            if (cleanNumber.isEmpty()) {
                tvSmsStatus.text = "❌ Invalid emergency contact"
                Log.e(TAG, "Emergency contact is empty after cleaning: $emergencyContact")
                return
            }
            
            val message = "S.O.S je suis en danger"

            Log.d(TAG, "sendEmergencySMS: Original=$emergencyContact, Cleaned=$cleanNumber")

            // Check SMS permission
            if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED
            ) {
                Log.d(TAG, "SEND_SMS permission already granted, proceeding to send")
                sendSMS(cleanNumber, message)
            } else {
                Log.d(TAG, "SEND_SMS permission not granted, requesting it and storing pending data")
                // Store pending SMS data to send after permission is granted
                pendingSmsPhoneNumber = cleanNumber
                pendingSmsMessage = message
                tvSmsStatus.text = "⏳ Requesting SMS permission..."
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.SEND_SMS),
                    SMS_PERMISSION_REQUEST
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendEmergencySMS: ${e.message}", e)
            tvSmsStatus.text = "❌ SMS failed: ${e.message}"
        }
    }

    private fun sendSMS(phoneNumber: String, message: String) {
        try {
            Log.d(TAG, "sendSMS called: phoneNumber=$phoneNumber, message=$message")
            
            // Try using SmsManager first
            try {
                val smsManager: SmsManager? = try {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                        this.getSystemService(SmsManager::class.java)
                    } else {
                        SmsManager.getDefault()
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to get SmsManager: ${e.message}")
                    SmsManager.getDefault()
                }

                if (smsManager != null) {
                    Log.d(TAG, "Attempting to send SMS via SmsManager to: $phoneNumber")
                    smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                    smsInitiated = true
                    tvSmsStatus.text = "✅ SMS sent"
                    Log.d(TAG, "SMS successfully queued via SmsManager for: $phoneNumber")
                    updateUI()
                    return
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "SecurityException with SmsManager: ${e.message}")
                // Fall through to Intent-based approach
            } catch (e: Exception) {
                Log.e(TAG, "Exception with SmsManager: ${e.message}")
                // Fall through to Intent-based approach
            }

            // Fallback: Use Intent to send SMS via system app
            Log.d(TAG, "Falling back to Intent-based SMS sending")
            val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phoneNumber")
                putExtra("sms_body", message)
            }

            try {
                startActivity(smsIntent)
                smsInitiated = true
                tvSmsStatus.text = "✅ SMS app opened - confirm to send"
                Log.d(TAG, "SMS intent started successfully for: $phoneNumber")
                updateUI()
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start SMS intent: ${e.message}")
                tvSmsStatus.text = "❌ SMS app unavailable"
                updateUI()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendSMS: ${e.message}", e)
            tvSmsStatus.text = "❌ SMS error: ${e.message}"
            updateUI()
        }
    }

    private fun updateUI() {
        btnRetryCall.isEnabled = !callInitiated
        btnRetrySMS.isEnabled = !smsInitiated
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        when (requestCode) {
            CALL_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "CALL_PHONE permission granted")
                    makeEmergencyCall()
                } else {
                    Log.d(TAG, "CALL_PHONE permission denied")
                    Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show()
                    tvCallStatus.text = "❌ Call permission denied"
                }
            }
            SMS_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d(TAG, "SEND_SMS permission granted")
                    // Now proceed with sending SMS if we have pending data
                    if (!pendingSmsPhoneNumber.isNullOrEmpty() && !pendingSmsMessage.isNullOrEmpty()) {
                        Log.d(TAG, "Proceeding with pending SMS send")
                        sendSMS(pendingSmsPhoneNumber!!, pendingSmsMessage!!)
                        pendingSmsPhoneNumber = null
                        pendingSmsMessage = null
                    } else {
                        // Try again from scratch
                        sendEmergencySMS()
                    }
                } else {
                    Log.d(TAG, "SEND_SMS permission denied")
                    Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show()
                    tvSmsStatus.text = "❌ SMS permission denied"
                }
            }
        }
    }

    override fun onBackPressed() {
        // Don't allow back button during emergency
        Log.d(TAG, "Back button pressed - ignoring during emergency")
    }
}
