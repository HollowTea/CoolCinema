package com.example.mycinemapetproject.ui.movielist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.FixedCategoryType
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.repository.MoviesListRepository
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.data.repository.StaffRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesListViewModel @Inject constructor(
    private val repository: MoviesListRepository,
    private val staffRepository: StaffRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val categoryTypeArg: String = savedStateHandle["categoryType"] ?: "TOP_250"
    private val genreIdArg: Int = savedStateHandle["genreId"] ?: -1
    private val countryIdArg: Int = savedStateHandle["countryId"] ?: -1
    private val staffIdArg: Int = savedStateHandle["staffId"] ?: -1

    private val fixedType: FixedCategoryType? =
        if (categoryTypeArg == "DYNAMIC" || categoryTypeArg == "STAFF") null
        else FixedCategoryType.valueOf(categoryTypeArg)

    private val _uiState = MutableStateFlow(MoviesListUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFirstPage()
        observeWatchedState()
    }

    private fun loadFirstPage() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }

            if (staffIdArg > 0) {
                loadStaffFilms()
                return@launch
            }

            runCatching {
                repository.getMovies(
                    fixedType = fixedType,
                    genreId = genreIdArg.takeIf { it > 0 },
                    countryId = countryIdArg.takeIf { it > 0 },
                    page = 1
                )
            }.onSuccess { result ->
                val watchedIds = profileRepository.getWatchedIds().toSet()
                val processedMovies = result.movies.map {
                    it.copy(isWatched = watchedIds.contains(it.kinopoiskId))
                }
                _uiState.update {
                    it.copy(
                        movies = processedMovies,
                        isLoading = false,
                        hasMorePages = processedMovies.isNotEmpty() && result.totalPages > 1,
                        currentPage = 1
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, isError = true, errorMessage = e.message)
                }
            }
        }
    }

    private suspend fun loadStaffFilms() {
        runCatching { staffRepository.getStaffFilms(staffIdArg) }
            .onSuccess { films ->
                val watchedIds = profileRepository.getWatchedIds().toSet()
                val movies = films
                    .filter { it.filmId != null }
                    .distinctBy { it.filmId }
                    .map { film ->
                        val filmId = requireNotNull(film.filmId)
                        MovieItem(
                            kinopoiskId = filmId,
                            nameRu = film.nameRu,
                            nameEn = film.nameEn,
                            nameOriginal = film.nameOriginal,
                            genres = emptyList(),
                            ratingKinopoisk = film.rating?.toDoubleOrNull(),
                            posterUrlPreview = null,
                            type = null,
                            isWatched = watchedIds.contains(filmId)
                        )
                    }
                _uiState.update {
                    it.copy(
                        movies = movies,
                        isLoading = false,
                        hasMorePages = false,
                        currentPage = 1
                    )
                }
            }
            .onFailure { e ->
                _uiState.update {
                    it.copy(isLoading = false, isError = true, errorMessage = e.message)
                }
            }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMorePages) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }

            val nextPage = state.currentPage + 1
            runCatching {
                repository.getMovies(
                    fixedType = fixedType,
                    genreId = genreIdArg.takeIf { it > 0 },
                    countryId = countryIdArg.takeIf { it > 0 },
                    page = nextPage
                )
            }.onSuccess { result ->
                val watchedIds = profileRepository.getWatchedIds().toSet()
                val processedMovies = result.movies.map {
                    it.copy(isWatched = watchedIds.contains(it.kinopoiskId))
                }

                _uiState.update {
                    it.copy(
                        movies = it.movies + processedMovies,
                        isLoadingMore = false,
                        hasMorePages = processedMovies.isNotEmpty() && nextPage < result.totalPages,
                        currentPage = nextPage
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isLoadingMore = false, errorMessage = e.message)
                }
            }
        }
    }

    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                _uiState.update { state ->
                    state.copy(
                        movies = state.movies.map { movie ->
                            movie.copy(isWatched = movie.kinopoiskId in watchedIds)
                        }
                    )
                }
            }
        }
    }
}