package com.example.unturist.feature.placedetail

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.ui.components.CrowdLevel
import com.example.unturist.ui.theme.Spacing
import com.example.unturist.ui.theme.UnTuristTheme
import com.example.unturist.ui.util.formatCategorySubtitle
import com.example.unturist.ui.util.formatDistanceAndWalkTime
import com.example.unturist.ui.util.formatRating


@Composable
fun PlaceDetailScreen(
    viewModel: PlaceDetailViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    PlaceDetailContent(
        uiState = uiState,
        onToggleDescription = viewModel::toggleDescriptionExpanded,
        onDirectionsClick = { place ->
            val intent = Intent(
                Intent.ACTION_VIEW,
                "geo:${place.lat},${place.lon}?q=${android.net.Uri.encode(place.name)}".toUri()
            )
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            }
        },
        onBookmarkClick = viewModel::toggleBookmark,
        onCrowdReport = viewModel::submitCrowdReport,
        onRatingChange = viewModel::updateUserRating,
        modifier = modifier
    )
}

@Composable
internal fun PlaceDetailContent(
    uiState: PlaceDetailUiState,
    onToggleDescription: () -> Unit,
    onDirectionsClick: (PlaceEntity) -> Unit,
    onBookmarkClick: () -> Unit,
    onCrowdReport: (CrowdLevel) -> Unit,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val place = uiState.place

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        if (uiState.isLoading || place == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.screenPadding)
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(Spacing.sm))

                SheetDragHandle()

                Spacer(modifier = Modifier.height(Spacing.md))

                PlaceHeaderSection(
                    categorySubtitle = formatCategorySubtitle(place.kinds),
                    name = place.name,
                    ratingText = formatRating(place.rate),
                    distanceText = formatDistanceAndWalkTime(place.dist)
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                PlaceHeroImage(
                    imageUrl = place.imageUrl,
                    contentDescription = place.name
                )

                Spacer(modifier = Modifier.height(Spacing.md))

                ExpandableDescriptionSection(
                    description = place.description
                        ?: "Sem descrição disponível para este local de interesse.",
                    isExpanded = uiState.isDescriptionExpanded,
                    onToggleExpanded = onToggleDescription
                )

                Spacer(modifier = Modifier.height(Spacing.lg))

                PlaceActionButtonsRow(
                    isBookmarked = place.isBookmarked,
                    onDirectionsClick = { onDirectionsClick(place) },
                    onBookmarkClick = onBookmarkClick
                )

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                PlaceSectionDivider()

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                AffluenceOverviewSection(
                    crowdLevel = uiState.affluence.dominantLevel,
                    reportHours = uiState.affluence.windowHours,
                    reportCount = uiState.affluence.reportCount
                )

                Spacer(modifier = Modifier.height(Spacing.sectionGap))

                PlaceSectionDivider()

                Spacer(modifier = Modifier.height(Spacing.lg))

                CrowdReportSection(
                    userVote = uiState.affluence.userVote,
                    onSelectLevel = onCrowdReport
                )

                Spacer(modifier = Modifier.height(Spacing.xl))

                PlaceRatingSection(
                    userRating = uiState.userRating,
                    onRatingChange = onRatingChange
                )

                Spacer(modifier = Modifier.height(Spacing.xl))
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1050)
@Composable
private fun PlaceDetailPreview() {
    UnTuristTheme {
        PlaceDetailContent(
            uiState = PlaceDetailUiState(
                place = PlaceEntity(
                    xid = "preview_1",
                    name = "Miradouro do Castelo",
                    dist = 450.0,
                    rate = 3,
                    kinds = "view_point,historic",
                    lat = 38.0151,
                    lon = -7.8632,
                    description = "Um miradouro histórico com vista ampla sobre o casario branco e a planície alentejana, ideal para visitar ao fim da tarde longe das multidões.",
                    isBookmarked = true,
                   userRating = 0
                ),
                isLoading = false,
                affluence = CrowdAffluenceSummary(
                    dominantLevel = CrowdLevel.MODERADO,
                    reportCount = 3
                ),
                userRating = 0
            ),
            onToggleDescription = {},
            onDirectionsClick = {},
            onBookmarkClick = {},
            onCrowdReport = {},
            onRatingChange = {}
        )
    }
}
