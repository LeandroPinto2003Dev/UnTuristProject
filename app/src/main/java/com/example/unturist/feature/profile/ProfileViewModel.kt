package com.example.unturist.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.repository.PlaceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val savedPlaces: List<PlaceEntity> = emptyList(),
    val discoveredCount: Int = 0,
    val ratingsCount: Int = 0
)

class ProfileViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    private val requestedDetails = mutableSetOf<String>()

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.bookmarkedPlaces,
        repository.allPlaces
    ) { bookmarked, allPlaces ->
        ProfileUiState(
            savedPlaces = bookmarked,
            discoveredCount = 0,
            ratingsCount = allPlaces.count { it.userRating > 0 }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    fun toggleBookmark(place: PlaceEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(place.xid, place.isBookmarked)
        }
    }

    fun loadDetailsIfNeeded(place: PlaceEntity) {
        if (place.imageUrl != null || !requestedDetails.add(place.xid)) return

        viewModelScope.launch {
            repository.fetchCachePlaceDetails(place.xid)
        }
    }

    class Factory(
        private val repository: PlaceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                return ProfileViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}