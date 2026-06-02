package com.example.data.database

import kotlinx.coroutines.flow.Flow

class ReportRepository(private val reportDao: ReportDao) {
    val allReports: Flow<List<ReportEntity>> = reportDao.getAllReports()

    suspend fun insert(report: ReportEntity) {
        reportDao.insertReport(report)
    }

    suspend fun deleteById(id: Int) {
        reportDao.deleteReportById(id)
    }

    fun search(query: String): Flow<List<ReportEntity>> {
        return reportDao.searchReports("%$query%")
    }
}
