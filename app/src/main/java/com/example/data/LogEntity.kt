package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kylrix_diagnostic_logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionName: String,
    val status: String, // "SUCCESS", "FAILURE", "INFO"
    val durationMs: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val details: String
)
