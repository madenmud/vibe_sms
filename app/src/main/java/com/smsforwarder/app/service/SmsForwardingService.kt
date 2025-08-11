package com.smsforwarder.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.NotificationCompat
import com.smsforwarder.app.MainActivity
import com.smsforwarder.app.R
import com.smsforwarder.app.data.SmsLog
import com.smsforwarder.app.data.SmsLogDatabase
import com.smsforwarder.app.utils.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Date

class SmsForwardingService : Service() {

    companion object {
        private const val TAG = "SmsForwardingService"
        private const val CHANNEL_ID = "sms_forwarding_channel"
        private const val NOTIFICATION_ID = 1
    }

    private lateinit var database: SmsLogDatabase
    private val serviceScope = CoroutineScope(Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = SmsLogDatabase.getInstance(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val sender = intent.getStringExtra("sender") ?: ""
        val body = intent.getStringExtra("body") ?: ""
        val timestamp = intent.getLongExtra("timestamp", System.currentTimeMillis())

        startForeground(NOTIFICATION_ID, createNotification())
        
        forwardSms(sender, body, timestamp)
        
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SMS Forwarding Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notification channel for SMS forwarding service"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SMS Forwarder")
            .setContentText("Forwarding SMS messages...")
            .setSmallIcon(android.R.drawable.ic_dialog_email)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun forwardSms(sender: String, body: String, timestamp: Long) {
        val prefManager = PreferenceManager(this)
        val targetNumbers = prefManager.getTargetNumbers()
        
        if (targetNumbers.isEmpty()) {
            Log.w(TAG, "No target numbers configured")
            saveLog(sender, body, "", false, "No target numbers configured", timestamp)
            stopSelf()
            return
        }

        val formattedMessage = formatMessage(sender, body, timestamp)
        
        for (targetNumber in targetNumbers) {
            sendSms(targetNumber, formattedMessage, sender, body, timestamp)
        }
        
        stopSelf()
    }

    private fun formatMessage(sender: String, body: String, timestamp: Long): String {
        val prefManager = PreferenceManager(this)
        val format = prefManager.getMessageFormat()
        val date = Date(timestamp)
        
        return format
            .replace("{sender}", sender)
            .replace("{message}", body)
            .replace("{time}", android.text.format.DateFormat.format("yyyy-MM-dd HH:mm:ss", date).toString())
    }

    private fun sendSms(targetNumber: String, message: String, originalSender: String, originalBody: String, timestamp: Long) {
        try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            
            val parts = smsManager.divideMessage(message)
            
            if (parts.size == 1) {
                smsManager.sendTextMessage(targetNumber, null, message, null, null)
            } else {
                smsManager.sendMultipartTextMessage(targetNumber, null, parts, null, null)
            }
            
            Log.d(TAG, "SMS forwarded to $targetNumber")
            saveLog(originalSender, originalBody, targetNumber, true, "Successfully forwarded", timestamp)
            
        } catch (e: Exception) {
            Log.e(TAG, "Failed to forward SMS to $targetNumber", e)
            saveLog(originalSender, originalBody, targetNumber, false, e.message ?: "Unknown error", timestamp)
        }
    }

    private fun saveLog(sender: String, body: String, targetNumber: String, success: Boolean, status: String, timestamp: Long) {
        serviceScope.launch {
            try {
                val log = SmsLog(
                    sender = sender,
                    body = body,
                    targetNumber = targetNumber,
                    timestamp = timestamp,
                    success = success,
                    status = status
                )
                database.smsLogDao().insert(log)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save log", e)
            }
        }
    }
}