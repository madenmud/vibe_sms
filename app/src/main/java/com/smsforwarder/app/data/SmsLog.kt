package com.smsforwarder.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sms_logs")
data class SmsLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sender: String,
    val body: String,
    val targetNumber: String,
    val timestamp: Long,
    val success: Boolean,
    val status: String
)