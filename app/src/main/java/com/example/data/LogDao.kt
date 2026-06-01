package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    @Query("SELECT * FROM kylrix_diagnostic_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLogs(): Flow<List<LogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntity): Long

    @Query("DELETE FROM kylrix_diagnostic_logs")
    suspend fun clearAllLogs()

    @Query("DELETE FROM kylrix_diagnostic_logs WHERE id = :logId")
    suspend fun deleteLogById(logId: Long)
}
