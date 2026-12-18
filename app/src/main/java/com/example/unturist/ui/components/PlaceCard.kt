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
import com.example.unturist.ui.util.formatDistance
import com.example.unturist.ui.util.formatPrimaryKind
import com.example.unturist.ui.util.formatRating
import com.example.unturist.ui.util.normalizeWikimediaUrl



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
                        android.util.Log.e(
                            "UnTuristCoil",
                            "Falha a carregar $cleanUrl",
                            error.result.throwable
                        )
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

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Spacing.sm)
                    .size(40.dp),
                shape = CircleShape,
                color = if (isBookmarked) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    UnTouristPrimitives.Sand300
                }
            ) {
                IconButton(onClick = onBookmarkClick) {
                    Icon(
                        painter = painterResource(
                            id = if (isBookmarked) R.drawable.savedbanner_icon else R.drawable.bannerunsaved_icon
                        ),
                        contentDescription = if (isBookmarked) "Remover dos guardados" else "Guardar local",
                        tint = if (isBookmarked) {
                            MaterialTheme.colorScheme.onTertiary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.size(20.dp)
                    )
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

        Spacer(modifier = Modifier.height(Spacing.xxs))

        // Linha 2: Estrela dourada + Avaliação + Categoria
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = UnTouristPrimitives.Amber700)) {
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

