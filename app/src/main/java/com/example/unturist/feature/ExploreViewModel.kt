package com.example.unturist.feature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.unturist.data.local.PlaceEntity
import com.example.unturist.data.repository.PlaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingCommand
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExploreUiState(
    val places: List<PlaceEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class ExploreViewModel(
    private val repository: PlaceRepository
) : ViewModel() {

    private  val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExploreUiState> = combine(
        repository.allPlaces,
        _isLoading,
        _errorMessage
    ) { places, isLoading, error ->
        ExploreUiState(
            places = places,
            isLoading = isLoading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        // Mantém o fluxo ativo 5s após a UI ir para background para sobreviver a rotações de ecrã
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true)
    )

    init {
        refreshPlaces()
    }

    // Coordenadas de Beja por defeito até ligarmos o GPS
    fun refreshPlaces(lat: Double = 38.0151, lon: Double = -7.8632){
        viewModelScope.launch {
            viewModelScope.launch {
                _isLoading.value = true
                _errorMessage.value = null

                val result = repository.refreshPlaces(lat = lat, lon = lon)
                result.onFailure {
                    _errorMessage.value = "Sem Ligação. A Mostrar locais guardados"
                }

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
        override  fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ExploreViewModel::class.java)) {
                return ExploreViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}