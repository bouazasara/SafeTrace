package com.safetrace.safetraceapp.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.safetrace.safetraceapp.MainActivity
import com.safetrace.safetraceapp.R

class VolumeButtonMonitorService : Service() {

    companion object {
        private const val CHANNEL_ID = "SOS_MONITOR_CHANNEL"
        private const val NOTIFICATION_ID = 102
    }

    override fun onCreate() {
        super.onCreate()
        try {
            Log.d("VolumeButtonMonitorService", "Service creating")
            createNotificationChannel()
            val notification = buildNotification()
            startForeground(NOTIFICATION_ID, notification)
            Log.d("VolumeButtonMonitorService", "Service created successfully")
        } catch (e: Exception) {
            Log.e("VolumeButtonMonitorService", "Error in onCreate: ${e.message}", e)
            stopSelf()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("VolumeButtonMonitorService", "Service started")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        Log.d("VolumeButtonMonitorService", "Service destroyed")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "SafeTrace SOS Monitor",
                    NotificationManager.IMPORTANCE_LOW
                )
                channel.setShowBadge(false)
                channel.enableVibration(false)
                val manager = getSystemService(NotificationManager::class.java)
                manager?.createNotificationChannel(channel)
            } catch (e: Exception) {
                Log.e("VolumeButtonMonitorService", "Error creating channel: ${e.message}")
            }
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SafeTrace SOS Ready")
            .setContentText("Emergency monitoring active")
            .setSmallIcon(R.drawable.ic_positive)
            .setContentIntent(getPendingIntent())
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    private fun getPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java)
        return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

