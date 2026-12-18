package com.example.unturist.ui.util

import java.util.Locale

private val ptLocale: Locale = Locale.forLanguageTag("pt-PT")

fun normalizeWikimediaUrl(rawUrl: String, width: Int = 640): String {
    val httpsUrl = rawUrl.replace("http://", "https://")
    if (!httpsUrl.contains("upload.wikimedia.org")) return httpsUrl

    val cleanBase = if (httpsUrl.contains("/thumb/")) {
        httpsUrl.substringBeforeLast("/")
    } else {
        httpsUrl
    }
    val fileName = cleanBase.substringAfterLast("/")
    return "https://commons.wikimedia.org/wiki/Special:FilePath/$fileName?width=$width"
}


fun formatDistance(meters: Double): String {
    return if (meters < 1000.0) {
        "${meters.toInt()} m"
    } else {
        String.format(ptLocale, "%.1f km", meters / 1000.0)
    }
}

fun formatDistanceAndWalkTime(meters: Double): String {
    val walkMinutes = (meters / 80.0).coerceAtLeast(1.0).toInt()
    return "${formatDistance(meters)} – $walkMinutes min a pé"
}

fun formatPrimaryKind(kinds: String): String {
    return kinds.split(",")
        .firstNotNullOfOrNull { mapKindToLabel(it.trim()) }
        ?: "Local"
}


fun formatRating(rate: Int): String {
    val score = (4.0 + (rate.coerceIn(1, 7) * 0.14)).coerceAtMost(5.0)
    return String.format(ptLocale, "%.1f", score)
}

fun formatCategorySubtitle(kinds: String): String {
    return kinds.split(",")
        .mapNotNull { mapKindToLabel(it.trim()) }
        .distinct()
        .take(2)
        .joinToString(" · ")
        .ifEmpty { "Ponto de interesse" }
}

fun formatCrowdReportsSummary(hours: Int, count: Int): String {
    val hoursLabel = if (hours == 1) "última hora" else "últimas $hours horas"
    val reportsLabel = if (count == 1) "1 relato" else "$count relatos"
    return "Nas $hoursLabel –\n($reportsLabel)"
}

private fun mapKindToLabel(kind: String): String? = when {
    kind.contains("view_point") || kind.contains("tower") -> "Miradouro"
    kind.contains("historic") || kind.contains("castle") || kind.contains("monument") -> "Património"
    kind.contains("architecture") -> "Arquitetura"
    kind.contains("museum") -> "Museu"
    kind.contains("natural") || kind.contains("park") || kind.contains("garden") -> "Natureza"
    kind.contains("religion") || kind.contains("church") -> "Igreja"
    else -> null
}