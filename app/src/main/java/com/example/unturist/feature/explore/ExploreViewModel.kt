package com.example.unturist.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

import androidx.lifecycle.viewModelScope
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.repository.PlaceRepository
import com.example.unturist.ui.components.PlaceCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class ExploreViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _query = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(PlaceCategory.ALL)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        repository.allPlaces,
        _isLoading,
        _errorMessage,
        _query,
        _selectedCategory
    ) { places, isLoading, error, query, selectedCategory ->
        val filteredPlaces = filterPlaces(places, query, selectedCategory)

        ExploreUiState(
            query = query,
            selectedCategory = selectedCategory,
            contentState = resolveContentState(
                allPlacesEmpty = places.isEmpty(),
                filteredPlaces = filteredPlaces,
                isLoading = isLoading,
                error = error
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState()
    )

    fun onQueryChange(newQuery: String) {
        _query.value = newQuery
    }

    fun onCategorySelect(category: PlaceCategory) {
        _selectedCategory.value = category
    }

    private fun filterPlaces(
        places: List<PlaceEntity>,
        query: String,
        category: PlaceCategory
    ): List<PlaceEntity> {
        val trimmedQuery = query.trim()
        return places.filter { place ->
            val matchesCategory = when (category) {
                PlaceCategory.ALL -> true
                PlaceCategory.SAVED -> place.isBookmarked
                else -> category.apiKindPrefix?.let { prefix ->
                    place.kinds.contains(prefix, ignoreCase = true)
                } ?: true
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                    place.name.contains(trimmedQuery, ignoreCase = true)

            matchesCategory && matchesQuery
        }
    }

    private fun resolveContentState(
        allPlacesEmpty: Boolean,
        filteredPlaces: List<PlaceEntity>,
        isLoading: Boolean,
        error: String?
    ): ExploreContentState = when {
        // Só bloqueia o ecrã se não houver cache local; com dados em disco mantém a UI interativa
        isLoading && allPlacesEmpty -> ExploreContentState.Loading
        error != null && allPlacesEmpty -> ExploreContentState.Error(error)
        filteredPlaces.isEmpty() -> ExploreContentState.Empty
        else -> ExploreContentState.Success(filteredPlaces)
    }

    init {
        refreshPlaces()
    }

    fun refreshPlaces(lat: Double = 38.7139, lon: Double = -9.1394) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.refreshPlaces(lat = lat, lon = lon).onFailure {
                    _errorMessage.value = "Sem ligação. A mostrar locais guardados."
                }
            } finally {
                // Evita prender a UI em Loading caso a corrotina seja cancelada
                _isLoading.value = false
            }
        }
    }

    fun toggleBookmark(place: PlaceEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(place.xid, place.isBookmarked)
        }
    }

    class Factory(private val repository: PlaceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExploreViewModel::class.java)) {
                return ExploreViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    private  val requestedDetails = mutableSetOf<String>()

    fun loadDetailsIfNeeded(place: PlaceEntity) {
        if (place.imageUrl != null || !requestedDetails.add(place.xid)) return

        viewModelScope.launch {
            repository.fetchCachePlaceDetails(place.xid)
        }
    }
}