package com.example.unturist.feature.placedetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.unturist.ui.components.AffluenceArcGauge
import com.example.unturist.ui.components.CrowdLevel
import com.example.unturist.ui.components.StarRatingBar
import com.example.unturist.ui.theme.FrauncesFontFamily
import com.example.unturist.ui.theme.PlusJakartaFontFamily
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives

@Composable
fun PlaceDetailScreen(
    viewModel: PlaceDetailViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val place = uiState.place

    Surface(
        color = UnTouristPrimitives.Sand50,
        modifier = modifier.fillMaxSize()
    ) {
        if (uiState.isLoading || place == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator(color = UnTouristPrimitives.Teal800)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.cardPadding)
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(Spacing.sm))

                // Drag Handle indicador do ecrã / BottomSheet
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(UnTouristPrimitives.Stone600.copy(alpha = 0.4f))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                // Subtítulo da Categoria
                Text(
                    text = formatCategoryScorubtitle(place.kinds),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnTouristPrimitives.Stone600
                )

                Spacer(modifier = Modifier.height(Spacing.xxs))

                // Título do Local (com FrauncesFontFamily)
                Text(
                    text = place.name,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = FrauncesFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = UnTouristPrimitives.Stone900
                )

                Spacer(modifier = Modifier.height(Spacing.xs))

                // Linha com Badge "Criado pela UnTourist" e Avaliação "★ 4,8"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    Surface(
                        color = Color(0xFFD4E6E1),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Criado pela UnTourist",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color(0xFF1D5E52),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = UnTouristPrimitives.Stone900,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.xxs))
                        Text(
                            text = formatRating(place.rate),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = UnTouristPrimitives.Stone900
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xs))

                // Distância e Tempo de Caminhada
                Text(
                    text = formatDistanceAndWalkTime(place.dist),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnTouristPrimitives.Stone600
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                // Imagem de Pré-visualização do Local
                val imageUrl = place.imageUrl
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = normalizeWikimediaUrl(imageUrl),
                        contentDescription = place.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    Spacer(modifier = Modifier.height(Spacing.md))
                }

                // Descrição com botão "Ver mais" / "Ver menos"
                val description = place.description ?: "Sem descrição disponível para este local de interesse."
                Column {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = UnTouristPrimitives.Stone900,
                        maxLines = if (uiState.isDescriptionExpanded) Int.MAX_VALUE else 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (uiState.isDescriptionExpanded) "Ver menos" else "Ver mais",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = UnTouristPrimitives.Clay600,
                        modifier = Modifier
                            .clickable { viewModel.toggleDescriptionExpanded() }
                            .padding(vertical = Spacing.xxs)
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                // Botões de Ação: Direções e Guardar
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.itemGap),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Botão Direções
                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("geo:${place.lat},${place.lon}?q=${Uri.encode(place.name)}")
                            )
                            context.startActivity(intent)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UnTouristPrimitives.Teal800,
                            contentColor = UnTouristPrimitives.Sand50
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NearMe,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text(
                            text = "Direções",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    // Botão Guardar / Bookmark
                    Button(
                        onClick = { viewModel.toggleBookmark() },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UnTouristPrimitives.Stone200,
                            contentColor = UnTouristPrimitives.Stone900
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                    ) {
                        Icon(
                            imageVector = if (place.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.xs))
                        Text(
                            text = if (place.isBookmarked) "Guardado" else "Guardar",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                HorizontalDivider(color = UnTouristPrimitives.Stone200.copy(alpha = 0.6f))

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                // Secção Afluência
                Text(
                    text = "Afluência",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FrauncesFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = UnTouristPrimitives.Stone900
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.selectedCrowdLevel.label,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = PlusJakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp
                            ),
                            color = UnTouristPrimitives.Stone900
                        )

                        Spacer(modifier = Modifier.height(Spacing.xxs))

                        Text(
                            text = "Nas últimas ${place.crowdReportHours} horas -\n(${place.crowdReportCount} relatos)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = UnTouristPrimitives.Stone600
                        )
                    }

                    AffluenceArcGauge(
                        currentLevel = uiState.selectedCrowdLevel,
                        size = 130.dp
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                HorizontalDivider(color = UnTouristPrimitives.Stone200.copy(alpha = 0.6f))

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                // Pergunta "Como está agora?" para Adicionar Relato de Afluência
                Text(
                    text = "Como está agora?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = UnTouristPrimitives.Stone900
                )

                Spacer(modifier = Modifier.height(Spacing.sm))

                // Linha de Chips para adicionar novo relato de afluência
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CrowdLevel.entries.forEach { level ->
                        val isSelected = uiState.selectedCrowdLevel == level
                        Surface(
                            onClick = { viewModel.addCrowdReport(level) },
                            shape = CircleShape,
                            color = UnTouristPrimitives.Sand50,
                            modifier = Modifier.border(
                                width = 1.dp,
                                color = if (isSelected) UnTouristPrimitives.Stone900 else UnTouristPrimitives.Stone600.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(level.dotColor)
                                )
                                Spacer(modifier = Modifier.width(Spacing.xs))
                                Text(
                                    text = level.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = UnTouristPrimitives.Stone900
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Spacing.xl))

                // Secção "O Que Achaste?"
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "O Que Achaste?",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = UnTouristPrimitives.Stone900
                    )

                    Spacer(modifier = Modifier.height(Spacing.md))

                    StarRatingBar(
                        rating = uiState.userRating,
                        onRatingChange = { newRating ->
                            viewModel.updateUserRating(newRating)
                        },
                        filledColor = UnTouristPrimitives.Stone900,
                        unfilledColor = UnTouristPrimitives.Stone900,
                        starSize = 44.dp
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

private fun formatCategorySubtitle(kinds: String): String {
    val categories = kinds.split(",")
        .filter { it.isNotBlank() }
        .map { kind ->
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
        .filterNotNull()
        .distinct()

    return if (categories.isNotEmpty()) {
        categories.take(2).joinToString(" · ")
    } else {
        "Miradouro · Património"
    }
}

private fun formatDistanceAndWalkTime(distMeters: Double): String {
    val distanceText = if (distMeters < 1000) {
        "${distMeters.toInt()} m"
    } else {
        String.format("%.1f km", distMeters / 1000.0)
    }

    val walkMinutes = (distMeters / 80.0).coerceAtLeast(1.0).toInt()
    return "$distanceText - $walkMinutes min a pé"
}

private fun formatRating(rate: Int): String {
    val score = when (rate) {
        3 -> 4.8
        2 -> 4.5
        1 -> 4.0
        else -> 4.8
    }
    return String.format("%.1f", score).replace(".", ",")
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
    return "https://commons.wikimedia.org/wiki/Special:FilePath/$fileName?width=640"
}
