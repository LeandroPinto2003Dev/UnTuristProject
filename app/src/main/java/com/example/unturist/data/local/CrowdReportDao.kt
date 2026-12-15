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

    @Insert
    suspend fun insertReport(report: CrowdReportEntity)

    @Query(
        """
        DELETE FROM crowd_reports
        WHERE placeXid = :placeXid
          AND isCurrentUser = 1
          AND timestampMillis >= :cutoffMillis
        """
    )
    suspend fun deleteActiveUserReport(placeXid: String, cutoffMillis: Long)

    // Garante 1 voto ativo por utilizador na janela de 3h; se mudar de ideias, substitui em vez de duplicar
    @Transaction
    suspend fun upsertUserReport(
        placeXid: String,
        level: String,
        nowMillis: Long,
        cutoffMillis: Long
    ) {
        deleteActiveUserReport(placeXid, cutoffMillis)
        insertReport(
            CrowdReportEntity(
                placeXid = placeXid,
                level = level,
                timestampMillis = nowMillis,
                isCurrentUser = true
            )
        )
    }
}
