package com.example.mycinemapetproject.ui.staffdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.StaffByIdResponse
import com.example.mycinemapetproject.data.models.StaffFilmResponse
import com.example.mycinemapetproject.data.repository.FilmRepository
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.data.repository.StaffRepository
import com.example.mycinemapetproject.utils.orNullIfBlank
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffDetailsViewModel @Inject constructor(
    private val filmRepository: FilmRepository,
    private val staffRepository: StaffRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val staffId: Int = savedStateHandle["staffId"] ?: 0

    private val _uiState = MutableStateFlow(StaffDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        load()
        observeWatchedState()
    }

    fun onAction(action: StaffDetailsAction) {
        when (action) {
            StaffDetailsAction.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false, errorMessage = null) }

            runCatching { staffRepository.getStaffDetails(staffId) }
                .onSuccess { response -> _uiState.value = buildState(response) }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, isError = true, errorMessage = e.message)
                    }
                }
        }
    }

    private suspend fun buildState(response: StaffByIdResponse): StaffDetailsUiState {
        val name = response.nameRu.orNullIfBlank()
            ?: response.nameEn.orNullIfBlank()
            ?: ""

        return StaffDetailsUiState(
            isLoading = false,
            staffId = staffId,
            name = name,
            profession = response.profession.orNullIfBlank().orEmpty(),
            posterUrl = response.posterUrl,
            bestMovies = loadBestMovies(response.films),
            filmographyCount = response.films
                .filter { it.filmId != null }
                .distinctBy { it.filmId }
                .size
        )
    }

    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                _uiState.update { state ->
                    state.copy(
                        bestMovies = state.bestMovies.map { movie ->
                            movie.copy(isWatched = movie.kinopoiskId in watchedIds)
                        }
                    )
                }
            }
        }
    }

    private suspend fun loadBestMovies(films: List<StaffFilmResponse>): List<MovieItem> {
        val watchedIds = profileRepository.getWatchedIds().toSet()

        return coroutineScope {
            films
                .asSequence()
                .filter { it.filmId != null }
                .distinctBy { it.filmId }
                .sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
                .take(BEST_MOVIES_LIMIT)
                .map { film ->
                    async {
                        val filmId = requireNotNull(film.filmId)
                        val details = runCatching {
                            filmRepository.getFilmDetails(filmId)
                        }.getOrNull()

                        MovieItem(
                            kinopoiskId = filmId,
                            nameRu = film.nameRu,
                            nameEn = film.nameEn,
                            nameOriginal = film.nameOriginal,
                            genres = details?.genres.orEmpty(),
                            ratingKinopoisk = film.rating?.toDoubleOrNull(),
                            posterUrlPreview = details?.posterUrlPreview,
                            type = details?.type,
                            isWatched = watchedIds.contains(filmId)
                        )
                    }
                }
                .toList()
                .awaitAll()
        }
    }

    companion object {
        private const val BEST_MOVIES_LIMIT = 15
    }
}