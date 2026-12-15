package com.example.unturist.feature.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.unturist.R
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.feature.placedetail.PlaceDetailScreen
import com.example.unturist.feature.placedetail.PlaceDetailViewModel
import com.example.unturist.ui.components.EmptyStateView
import com.example.unturist.ui.components.PlaceCard
import com.example.unturist.ui.components.PlaceCategory
import com.example.unturist.ui.components.SearchFiltreBar
import com.example.unturist.ui.components.UnTouristChip
import com.example.unturist.ui.theme.UnTouristPrimitives

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    repository: PlaceRepository,
    modifier: Modifier = Modifier,
    bottomBarPadding: Dp = 0.dp,
    onPlaceClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedXid by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Explorar",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
        )

        Text(
            text = "${uiState.locationName} . ${uiState.radiusKm} km",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )

        SearchFiltreBar(
            query = uiState.query,
            onQueryChange = viewModel::onQueryChange,
            onFilterClick = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            items(
                items = PlaceCategory.entries,
                key = { it.name }
            ) { category ->
                UnTouristChip(
                    label = category.label,
                    iconRes = category.iconRes,
                    selected = category == uiState.selectedCategory,
                    onClick = { viewModel.onCategorySelect(category) }
                )
            }
        }

        when (val contentState = uiState.contentState) {
            ExploreContentState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {}
            }

            ExploreContentState.Empty -> {
                EmptyStateView(
                    animationRes = R.raw.empty_not_found,
                    title = "Sem locais encontrados",
                    description = "Tenta ajustar a pesquisa ou mudar de categoria.",
                    modifier = Modifier.fillMaxSize()
                )
            }

            is ExploreContentState.Error -> {
                EmptyStateView(
                    animationRes = R.raw.empty_not_found,
                    title = "Algo correu mal",
                    description = contentState.message,
                    actionLabel = "Tentar novamente",
                    onActionClick = { viewModel.refreshPlaces() },
                    modifier = Modifier.fillMaxSize()
                )
            }

            is ExploreContentState.Success -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = contentState.places,
                        key = { it.xid }
                    ) { place ->
                        LaunchedEffect(place.xid) {
                            viewModel.loadDetailsIfNeeded(place)
                        }
                        PlaceCard(
                            name = place.name,
                            distanceMeters = place.dist,
                            rate = place.rate,
                            kinds = place.kinds,
                            imageUrl = place.imageUrl,
                            isBookmarked = place.isBookmarked,
                            onBookmarkClick = { viewModel.toggleBookmark(place) },
                            onCardClick = {
                                selectedXid = place.xid
                                onPlaceClick(place.xid)
                            }
                        )
                    }
                }
            }
        }
    }

    selectedXid?.let { xid ->
        val detailViewModel: PlaceDetailViewModel = viewModel(
            key = xid,
            factory = PlaceDetailViewModel.Factory(xid, repository)
        )

        ModalBottomSheet(
            onDismissRequest = { selectedXid = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = UnTouristPrimitives.Sand50,
            dragHandle = null
        ) {
            PlaceDetailScreen(viewModel = detailViewModel)
        }
    }
}
