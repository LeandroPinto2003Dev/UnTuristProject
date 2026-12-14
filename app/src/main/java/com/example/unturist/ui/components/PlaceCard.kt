package com.example.unturist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.unturist.R
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.theme.UnTuristTheme
import java.util.Locale
import java.net.URLDecoder


@Composable
fun PlaceCard(
    name: String,
    distanceMeters: Double,
    rate: Int,
    kinds: String,
    imageUrl: String?,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageShape = RoundedCornerShape(Spacing.lg)

    Column(
        modifier = modifier
            .fillMaxWidth()
            // Evitar: .clip(imageShape) aqui corta os cantos do texto em baixo
            .clickable(onClick = onCardClick)
    ) {
        // Contentor da fotografia + Badges sobrepostos
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(imageShape)
                .background(UnTouristPrimitives.Sand200)
        ) {
            if (!imageUrl.isNullOrBlank()) {
                val cleanUrl = remember(imageUrl) { normalizeWikimediaUrl(imageUrl) }
                AsyncImage(
                    model = cleanUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    onError = { error ->
                        android.util.Log.e("UnTuristCoil", "Falha a carregar $cleanUrl", error.result.throwable)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Landscape,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .align(Alignment.Center)
                )
            }

            // Badge "Calmo"
            if (rate <= 2) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(Spacing.sm),
                    shape = CircleShape,
                    color = UnTouristPrimitives.Success700
                ) {
                    Text(
                        text = "Calmo",
                        color = UnTouristPrimitives.Sand50,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(
                            horizontal = Spacing.md,
                            vertical = Spacing.xs
                        )
                    )
                }
            }

            // Botão circular de Bookmark com fundo claro para contrastar com a foto
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Spacing.sm)
                    .size(40.dp),
                shape = CircleShape,
                color = if (isBookmarked) {
                    MaterialTheme.colorScheme.onTertiary
                } else {
                    UnTouristPrimitives.Sand300
                }
            ) {
                IconButton(onClick = onBookmarkClick) {
                    if (isBookmarked) {
                        Icon(
                            painter = painterResource(id = R.drawable.savedbanner_icon),
                            contentDescription = "Remover dos guardados",
                            tint = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.bannerunsaved_icon),
                            contentDescription = "Guardar local",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.sm))

        // Linha 1: Nome do local + Distância
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Spacing.sm)
            )
            Text(
                text = formatDistance(distanceMeters),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Linha 2: Estrela dourada + Avaliação + Categoria
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = Color(0xFFE5A93B))) {
                    append("★ ")
                }
                append("${formatRating(rate)} • ${formatPrimaryKind(kinds)}")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatDistance(meters: Double): String {
    return if (meters < 1000) {
        "${meters.toInt()} m"
    } else {
        String.format(Locale.forLanguageTag("pt-PT"), "%.1f km", meters / 1000.0)
    }
}

private fun formatRating(rate: Int): String {
    val score = (4.0 + (rate.coerceIn(1, 7) * 0.14)).coerceAtMost(5.0)
    return String.format(Locale.forLanguageTag("pt-PT"), "%.1f", score)
}

private fun formatPrimaryKind(kinds: String): String {
    val first = kinds.split(",").firstOrNull()?.trim().orEmpty()
    return when {
        first.contains("view_point") || first.contains("tower") -> "Miradouro"
        first.contains("historic") || first.contains("castle") || first.contains("monument") -> "Património"
        first.contains("museum") -> "Museu"
        first.contains("natural") || first.contains("park") || first.contains("garden") -> "Natureza"
        first.contains("religion") || first.contains("church") -> "Igreja"
        else -> "Local"
    }
}


private fun normalizeWikimediaUrl(rawUrl: String): String {
    val httpsUrl = rawUrl.replace("http://", "https://")
    if (!httpsUrl.contains("upload.wikimedia.org")) return httpsUrl

    val cleanBase = if (httpsUrl.contains("/thumb/")) {
        httpsUrl.substringBeforeLast("/")
    } else {
        httpsUrl
    }
    val fileName = cleanBase.substringAfterLast("/")
    return "https://commons.wikimedia.org/wiki/Special:FilePath/$fileName?width=500"

}




@Preview(showBackground = true, backgroundColor = 0xFFFAF6F0)
@Composable
private fun PlaceCardPreview() {
    UnTuristTheme {
        PlaceCard(
            name = "Miradouro do Castelo",
            distanceMeters = 800.0,
            rate = 2,
            kinds = "view_point,historic",
            imageUrl = null,
            isBookmarked = false,
            onBookmarkClick = {},
            onCardClick = {},
            modifier = Modifier.padding(Spacing.md)
        )
    }
}

