// data/local/CrowdReportDao.kt
package com.example.unturist.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CrowdReportDao {

    @Query(
        """
        SELECT * FROM crowd_reports
        WHERE placeXid = :placeXid AND timestampMillis >= :cutoffMillis
        ORDER BY timestampMillis DESC
        """
    )
    fun observeRecentReports(
        placeXid: String,
        cutoffMillis: Long
    ): Flow<List<CrowdReportEntity>>

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM crowd_reports
            WHERE placeXid = :placeXid
              AND userId = :userId
              AND timestampMillis >= :cutoffMillis
        )
        """
    )

suspend fun hasUserVotedRecently(
    placeXid: String,
    userId: Long,
    cutoffMillis: Long
): Boolean

    @Insert
    suspend fun insertReport(report: CrowdReportEntity)

    @Query("DELETE FROM crowd_reports WHERE timestampMillis < :cutoffMillis")
    suspend fun deleteExpiredReports(cutoffMillis: Long)

    @Transaction
    suspend fun submitReportOncePerWindow(
        placeXid: String,
        userId: Long,
        level: String,
        nowMillis: Long,
        cutoffMillis: Long
    ): Boolean {
        deleteExpiredReports(cutoffMillis)
        if (hasUserVotedRecently(placeXid,userId,cutoffMillis)) return false
        insertReport(
            CrowdReportEntity(
                placeXid = placeXid,
                level = level,
                timestampMillis = nowMillis,
                userId = userId
            )
        )
        return true
    }
}
