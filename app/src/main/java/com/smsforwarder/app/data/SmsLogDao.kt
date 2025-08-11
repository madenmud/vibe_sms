package com.smsforwarder.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsLogDao {
    
    @Insert
    suspend fun insert(log: SmsLog)
    
    @Delete
    suspend fun delete(log: SmsLog)
    
    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SmsLog>>
    
    @Query("SELECT * FROM sms_logs WHERE success = :success ORDER BY timestamp DESC")
    fun getLogsByStatus(success: Boolean): Flow<List<SmsLog>>
    
    @Query("SELECT * FROM sms_logs WHERE sender LIKE :query OR body LIKE :query ORDER BY timestamp DESC")
    fun searchLogs(query: String): Flow<List<SmsLog>>
    
    @Query("DELETE FROM sms_logs")
    suspend fun deleteAll()
    
    @Query("DELETE FROM sms_logs WHERE timestamp < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)
}