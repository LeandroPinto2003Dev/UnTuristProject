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
                kind.contains("historic") -> "Patrimonio"
                kind.contains("view_point") -> "Arquitetura"
                kind.contains("museum") -> "museu"
                kind.contains("park") || kind.contains("garden") -> "Jardim"
                kind.contains("religion") || kind.contains("churcj") -> "igreja"
            }
        }
        .distinct()

    return categories.take(2).joinToString(" . ").ifEmpty { "Ponto de interesse" }
}

internal fun formatDistanceAndWalkTime(distMeters: Double): String {
    val distanceText = if (distMeters < 1000.0) {
        "${distMeters.toInt()} m"
    } else {
        String.format(ptLocale,  "%.1f km", distMeters / 1000.0)
    }

    val walkMinutes = (distMeters / 80.0).coerceAtLeast(1.0).toInt()
    return "$distanceText - $walkMinutes min a pé"
}

internal fun formatRating(rate: Int) : String? {
    val score = when (rate) {
        3 -> 4.8
        2 -> 4.5
        1 -> 4.0
        else -> return null
    }
    return String().format(ptLocale, "%.1f",  score)
}