package com.smsforwarder.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import com.smsforwarder.app.service.SmsForwardingService
import com.smsforwarder.app.utils.PreferenceManager

class SmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "SmsReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            return
        }

        val prefManager = PreferenceManager(context)
        if (!prefManager.isForwardingEnabled()) {
            Log.d(TAG, "SMS forwarding is disabled")
            return
        }

        val messages = extractMessagesFromIntent(intent)
        if (messages.isEmpty()) {
            return
        }

        for (message in messages) {
            val sender = message.displayOriginatingAddress
            val body = message.messageBody
            val timestamp = message.timestampMillis

            Log.d(TAG, "Received SMS from $sender: $body")

            if (shouldForwardMessage(context, sender, body)) {
                forwardSms(context, sender, body, timestamp)
            }
        }
    }

    private fun extractMessagesFromIntent(intent: Intent): List<SmsMessage> {
        val messages = mutableListOf<SmsMessage>()
        val bundle = intent.extras ?: return messages

        try {
            val pdus = bundle.get("pdus") as? Array<*> ?: return messages
            val format = bundle.getString("format")

            for (pdu in pdus) {
                if (pdu is ByteArray) {
                    val message = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        SmsMessage.createFromPdu(pdu, format)
                    } else {
                        @Suppress("DEPRECATION")
                        SmsMessage.createFromPdu(pdu)
                    }
                    messages.add(message)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to extract SMS messages", e)
        }

        return messages
    }

    private fun shouldForwardMessage(context: Context, sender: String, body: String): Boolean {
        val prefManager = PreferenceManager(context)
        
        val useWhitelist = prefManager.isWhitelistEnabled()
        val useBlacklist = prefManager.isBlacklistEnabled()
        val whitelist = prefManager.getWhitelist()
        val blacklist = prefManager.getBlacklist()
        
        if (useBlacklist && blacklist.contains(sender)) {
            Log.d(TAG, "Sender $sender is in blacklist, not forwarding")
            return false
        }
        
        if (useWhitelist && !whitelist.contains(sender)) {
            Log.d(TAG, "Sender $sender is not in whitelist, not forwarding")
            return false
        }
        
        val keywords = prefManager.getKeywords()
        if (keywords.isNotEmpty()) {
            val hasKeyword = keywords.any { keyword ->
                body.contains(keyword, ignoreCase = true)
            }
            if (!hasKeyword) {
                Log.d(TAG, "Message doesn't contain required keywords, not forwarding")
                return false
            }
        }
        
        return true
    }

    private fun forwardSms(context: Context, sender: String, body: String, timestamp: Long) {
        val serviceIntent = Intent(context, SmsForwardingService::class.java).apply {
            putExtra("sender", sender)
            putExtra("body", body)
            putExtra("timestamp", timestamp)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}