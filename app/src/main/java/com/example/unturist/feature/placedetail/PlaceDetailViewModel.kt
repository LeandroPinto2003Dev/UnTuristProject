package com.example.unturist.feature.placedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.ui.components.CrowdLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlaceDetailViewModel(
    private val xid: String,
    private val repository: PlaceRepository
) : ViewModel() {

    private val _isDescriptionExpanded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.fetchCachePlaceDetails(xid)
        }
    }

    val uiState: StateFlow<PlaceDetailUiState> = combine(
        repository.getPlaceById(xid),
        repository.observeRecentCrowdReports(xid),
        _isDescriptionExpanded
    ) { place, reports, isExpanded ->
        PlaceDetailUiState(
            place = place,
            isLoading = place == null,
            isDescriptionExpanded = isExpanded,
            affluence = CrowdAffluenceCalculator.summarize(
                reports = reports,
                currentUserId = repository.getCurrentUserId()
                ),
            userRating = place?.userRating ?: 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlaceDetailUiState(isLoading = true)
    )

    fun toggleBookmark() {
        val currentPlace = uiState.value.place ?: return
        viewModelScope.launch {
            repository.toggleBookmark(currentPlace.xid, currentPlace.isBookmarked)
        }
    }

    fun submitCrowdReport(level: CrowdLevel) {
        if (uiState.value.affluence.userVote != null) return
        viewModelScope.launch {
            repository.submitCrowdReport(xid, level.name)
        }
    }

    fun updateUserRating(rating: Int) {
        viewModelScope.launch {
            repository.updateUserRating(xid, rating)
        }
    }

    fun toggleDescriptionExpanded() {
        _isDescriptionExpanded.value = !_isDescriptionExpanded.value
    }

    class Factory(
        private val xid: String,
        private val repository: PlaceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlaceDetailViewModel::class.java)) {
                return PlaceDetailViewModel(xid, repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
