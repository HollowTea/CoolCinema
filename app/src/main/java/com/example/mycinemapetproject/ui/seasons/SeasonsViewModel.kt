package com.example.mycinemapetproject.ui.seasons

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.repository.FilmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeasonsViewModel @Inject constructor(
    private val repository: FilmRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val filmId: Int = savedStateHandle["filmId"] ?: 0
    private val seriesTitleArg: String = savedStateHandle["seriesTitle"] ?: ""

    private val _uiState = MutableStateFlow(
        SeasonsUiState(seriesTitle = seriesTitleArg)
    )
    val uiState: StateFlow<SeasonsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onAction(action: SeasonsAction) {
        when (action) {
            is SeasonsAction.SelectSeason -> selectSeason(action.index)
            SeasonsAction.Retry -> load()
        }
    }

    private fun load() {
        if (filmId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isEmpty = true,
                    errorMessage = "Invalid film id: $filmId"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, isError = false, isEmpty = false, errorMessage = null)
            }

            runCatching { repository.getSeasons(filmId) }
                .onSuccess { response ->
                    val validSeasons = response.items
                        .sortedBy { it.number }
                        .filter { it.episodes.isNotEmpty() }

                    if (validSeasons.isEmpty()) {
                        _uiState.update { it.copy(isLoading = false, isEmpty = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                seasons = validSeasons,
                                selectedIndex = 0
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isError = true,
                            errorMessage = e.message
                        )
                    }
                }
        }
    }

    private fun selectSeason(index: Int) {
        _uiState.update {
            if (index in it.seasons.indices) it.copy(selectedIndex = index) else it
        }
    }
}