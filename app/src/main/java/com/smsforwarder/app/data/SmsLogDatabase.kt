package com.smsforwarder.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SmsLog::class], version = 1, exportSchema = false)
abstract class SmsLogDatabase : RoomDatabase() {
    
    abstract fun smsLogDao(): SmsLogDao
    
    companion object {
        @Volatile
        private var INSTANCE: SmsLogDatabase? = null
        
        fun getInstance(context: Context): SmsLogDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmsLogDatabase::class.java,
                    "sms_log_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}