package com.example.unturist.feature.placedetail

import java.util.Locale

private val ptLocale: Locale = Locale.forLanguageTag("pt-PT")

internal fun formatCategorySubtitle(kinds: String): String {
    val categories = kinds.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .mapNotNull { kind ->
            when {
                kind.contains("view_point") -> "Miradouro"
                kind.contains("historic") -> "Património"
                kind.contains("architecture") -> "Arquitetura"
                kind.contains("museum") -> "Museu"
                kind.contains("park") || kind.contains("garden") -> "Jardim"
                kind.contains("religion") || kind.contains("church") -> "Igreja"
                else -> null
            }
        }
        .distinct()

    return categories.take(2).joinToString(" · ").ifEmpty { "Ponto de interesse" }
}

internal fun formatDistanceAndWalkTime(distMeters: Double): String {
    val distanceText = if (distMeters < 1000.0) {
        "${distMeters.toInt()} m"
    } else {
        String.format(ptLocale, "%.1f km", distMeters / 1000.0)
    }

    val walkMinutes = (distMeters / 80.0).coerceAtLeast(1.0).toInt()
    return "$distanceText – $walkMinutes min a pé"
}

internal fun formatRating(rate: Int): String? {
    val score = when (rate) {
        3 -> 4.8
        2 -> 4.5
        1 -> 4.0
        else -> return null
    }
    return String.format(ptLocale, "%.1f", score)
}

internal fun formatCrowdReportsSummary(hours: Int, count: Int): String {
    val hoursLabel = if (hours == 1) "última hora" else "últimas $hours horas"
    val reportsLabel = if (count == 1) "1 relato" else "$count relatos"
    return "Nas $hoursLabel –\n($reportsLabel)"
}
