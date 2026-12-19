package com.example.mycinemapetproject.ui.home
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.Category
import com.example.mycinemapetproject.data.repository.HomeRepository
import com.example.mycinemapetproject.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HomeRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadHome()
        observeWatchedState()
    }

    fun loadHome() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val watchedIds = profileRepository.getWatchedIds().toSet()
                val categories = repository.getHomepageData().map { it.withWatched(watchedIds) }
                _uiState.value = HomeUiState.Success(categories)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message)
            }
        }
    }

    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                _uiState.update { currentState ->
                    if (currentState is HomeUiState.Success) {
                        currentState.copy(
                            categories = currentState.categories.map { it.withWatched(watchedIds) }
                        )
                    } else {
                        currentState
                    }
                }
            }
        }
    }

    private fun Category.withWatched(watchedIds: Set<Int>): Category = when (this) {
        is Category.Fixed -> copy(
            movies = movies.map { it.copy(isWatched = it.kinopoiskId in watchedIds) }
        )
        is Category.Dynamic -> copy(
            movies = movies.map { it.copy(isWatched = it.kinopoiskId in watchedIds) }
        )
    }
}