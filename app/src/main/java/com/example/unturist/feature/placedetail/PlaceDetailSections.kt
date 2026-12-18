package com.example.unturist.feature.placedetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.unturist.R
import com.example.unturist.ui.util.normalizeWikimediaUrl
import com.example.unturist.ui.components.AffluenceArcGauge
import com.example.unturist.ui.components.CrowdLevel
import com.example.unturist.ui.components.StarRatingBar
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTouristPrimitives
import com.example.unturist.ui.util.formatCrowdReportsSummary

@Composable
internal fun SheetDragHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        )
    }
}

@Composable
internal fun PlaceHeaderSection(
    categorySubtitle: String,
    name: String,
    ratingText: String?,
    distanceText: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = categorySubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Spacing.sm))

        Text(
            text = name,
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(Spacing.xs))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xl)
        ) {
            // Badge "Criado pela UnTourist" derivado do token Blue600
            Surface(
                color = UnTouristPrimitives.Blue600.copy(alpha = 0.28f),
                shape = CircleShape,
                border = BorderStroke(1.dp, UnTouristPrimitives.Blue600)
            ) {
                Text(
                    text = "Criado pela UnTourist",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = UnTouristPrimitives.Teal950,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = 5.dp)
                )
            }

            if (ratingText != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xxs)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = ratingText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Spacing.sm))

        Text(
            text = distanceText,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun PlaceHeroImage(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val imageShape = RoundedCornerShape(Spacing.lg)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(imageShape)
            .background(UnTouristPrimitives.Sand200)
    ) {
        if (!imageUrl.isNullOrBlank()) {
            val cleanUrl = remember(imageUrl) { normalizeWikimediaUrl(imageUrl, width = 640) }
            AsyncImage(
                model = cleanUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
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
    }
}

@Composable
internal fun ExpandableDescriptionSection(
    description: String,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    var hasOverflow by remember(description) { mutableStateOf(false) }
    val backgroundColor = MaterialTheme.colorScheme.background

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Clip,
                onTextLayout = { result ->
                    if (!isExpanded) {
                        hasOverflow = result.hasVisualOverflow
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Gradiente suave na 2.ª linha + "Ver mais" ancorado no fundo à direita
            if (!isExpanded && hasOverflow) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.45f to Color.Transparent,
                                1.0f to backgroundColor
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .background(
                            Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.25f to backgroundColor,
                                1.0f to backgroundColor
                            )
                        )
                        .clickable(onClick = onToggleExpanded)
                        .padding(start = Spacing.lg, top = 2.dp, bottom = 2.dp)
                ) {
                    Text(
                        text = "Ver mais",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        if (isExpanded && hasOverflow) {
            Text(
                text = "Ver menos",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(onClick = onToggleExpanded)
                    .padding(top = Spacing.xs)
            )
        }
    }
}

@Composable
internal fun PlaceActionButtonsRow(
    isBookmarked: Boolean,
    onDirectionsClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonShape = RoundedCornerShape(Spacing.md)

    Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = modifier.fillMaxWidth()
    ) {
        Button(
            onClick = onDirectionsClick,
            shape = buttonShape,
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.pointerguide2unfocused_icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(
                text = "Direções",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Button(
            onClick = onBookmarkClick,
            shape = buttonShape,
            contentPadding = PaddingValues(horizontal = Spacing.md, vertical = Spacing.sm),
            border = if (isBookmarked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isBookmarked) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                contentColor = if (isBookmarked) {
                    MaterialTheme.colorScheme.onSecondary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 52.dp)
        ) {
            Icon(
                painter = painterResource(
                    id = if (isBookmarked) R.drawable.savedbanner_icon else R.drawable.bannerunsaved_icon
                ),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(
                text = if (isBookmarked) "Guardado" else "Guardar",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
internal fun PlaceSectionDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl)
    )
}


@Composable
internal fun AffluenceOverviewSection(
    crowdLevel: CrowdLevel?,
    reportHours: Int,
    reportCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Afluência",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Spacing.lg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Spacing.md)
            ) {
                Text(
                    text = crowdLevel?.label ?: "Sem relatos",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = UnTouristPrimitives.Teal950
                )

                Spacer(modifier = Modifier.height(Spacing.xs))

                Text(
                    text = formatCrowdReportsSummary(reportHours, reportCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = UnTouristPrimitives.Teal600
                )
            }

            AffluenceArcGauge(currentLevel = crowdLevel)
        }
    }
}

@Composable
internal fun CrowdReportSection(
    userVote: CrowdLevel?,
    onSelectLevel: (CrowdLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val canVote = userVote == null

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Como está agora?",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium
            ),
            color = UnTouristPrimitives.Teal600
        )

        if (!canVote) {
            Spacer(modifier = Modifier.height(Spacing.xxs))
            Text(
                text = "Já enviaste o teu relato. Podes votar novamente após 3 horas.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(Spacing.sm))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            modifier = Modifier.fillMaxWidth()
        ) {
            CrowdLevel.entries.forEach { level ->
                val isSelected = userVote == level
                val contentAlpha = if (canVote || isSelected) 1f else 0.45f

                Surface(
                    onClick = { onSelectLevel(level) },
                    enabled = canVote,
                    shape = CircleShape,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.background
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            UnTouristPrimitives.Teal950
                        } else {
                            UnTouristPrimitives.Teal600.copy(alpha = 0.7f * contentAlpha)
                        }
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                        modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(level.dotColor.copy(alpha = contentAlpha))
                        )
                        Text(
                            text = level.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun PlaceRatingSection(
    userRating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "O Que Achaste?",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Normal
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Spacing.md))

        StarRatingBar(
            rating = userRating,
            onRatingChange = onRatingChange,
            filledColor = UnTouristPrimitives.Teal950,
            unfilledColor = UnTouristPrimitives.Teal950,
            starSize = 44.dp
        )
    }
}
