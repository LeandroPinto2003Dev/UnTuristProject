package com.example.unturist.feature.explore

import androidx.compose.runtime.MovableContentState
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.ui.components.PlaceCategory

data class  ExploreUiState(
    val locationName: String = "Beja, Portugal",
    val radiusKm: Int = 15,
    val query: String = "",
    val selectedCategory: PlaceCategory = PlaceCategory.ALL,
    val contentState: ExploreContentState = ExploreContentState.Loading
)

sealed interface ExploreContentState {
    data object Loading : ExploreContentState
    data object Empty : ExploreContentState
    data class Success(val places: List<PlaceEntity>) : ExploreContentState
    data class Error(val message: String) : ExploreContentState
}