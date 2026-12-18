package com.example.unturist.feature.placedetail

import com.example.unturist.data.local.CrowdReportEntity
import com.example.unturist.ui.components.CrowdLevel

data class CrowdAffluenceSummary(
    val dominantLevel: CrowdLevel? = null,
    val reportCount: Int = 0,
    val windowHours: Int = 3,
    val userVote: CrowdLevel? = null
)

object CrowdAffluenceCalculator {

    fun summarize(
        reports: List<CrowdReportEntity>,
        currentUserId: Long = 0L,
        windowHours: Int = 3
    ): CrowdAffluenceSummary {
        if (reports.isEmpty()) {
            return CrowdAffluenceSummary(windowHours = windowHours)
        }

        val parsed = reports.mapNotNull { report ->
            CrowdLevel.fromString(report.level)?.let { level -> level to report }
        }

        if (parsed.isEmpty()) {
            return CrowdAffluenceSummary(windowHours = windowHours)
        }

        val grouped = parsed.groupBy(
            keySelector = { it.first },
            valueTransform = { it.second }
        )


        val dominant = grouped.entries
            .maxWithOrNull(
                compareBy(
                    { it.value.size },
                    { entry -> entry.value.maxOf { it.timestampMillis } }
                )
            )
            ?.key


        val userVote = parsed
            .filter { (_, report) -> report.userId == currentUserId }
            .maxByOrNull { (_, report) -> report.timestampMillis }
            ?.first

        return CrowdAffluenceSummary(
            dominantLevel = dominant,
            reportCount = parsed.size,
            windowHours = windowHours,
            userVote = userVote
        )
    }
}
