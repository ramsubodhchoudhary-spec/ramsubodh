package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM production_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)

    @Query("DELETE FROM production_reports WHERE id = :id")
    suspend fun deleteReportById(id: Int)

    @Query("SELECT * FROM production_reports WHERE date LIKE :query OR shift LIKE :query ORDER BY timestamp DESC")
    fun searchReports(query: String): Flow<List<ReportEntity>>
}
