package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "production_reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val shift: String,
    val rawReport: String,
    val jsonData: String,
    val timestamp: Long = System.currentTimeMillis()
)
