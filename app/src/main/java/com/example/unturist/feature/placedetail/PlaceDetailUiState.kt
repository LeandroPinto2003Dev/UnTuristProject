package com.example.unturist.feature.placedetail

import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.ui.components.CrowdLevel

data class PlaceDetailUiState(
    val place: PlaceEntity? = null,
    val isLoading: Boolean = false,
    val isDescriptionExpanded: Boolean = false,
    val affluence: CrowdAffluenceSummary = CrowdAffluenceSummary(),
    val userRating: Int = 0
)
