package com.example.mycinemapetproject.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.SearchFilters
import com.example.mycinemapetproject.data.models.SearchType
import com.example.mycinemapetproject.data.models.WatchedFilter
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.data.repository.SearchRepository
import com.example.mycinemapetproject.utils.capitalizeRu
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: SearchRepository,
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadFilters()
        performSearch(reset = true)
        observeWatchedState()
    }

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.OnQueryChange -> {
                if (action.query == _uiState.value.query) return
                _uiState.update { it.copy(query = action.query) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(500.milliseconds)
                    performSearch(reset = true)
                }
            }
            is SearchAction.OnFiltersApply -> {
                _uiState.update { it.copy(filters = action.filters) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    performSearch(reset = true)
                }
            }
            SearchAction.LoadMore -> loadMore()
            SearchAction.Retry -> performSearch(reset = true)
        }
    }

    private fun loadFilters() {
        viewModelScope.launch {
            runCatching { repository.getFilters() }
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            availableCountries = response.countries,
                            availableGenres = response.genres.map { g ->
                                g.copy(genre = g.genre.capitalizeRu())
                            }
                        )
                    }
                }
        }
    }

    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                val state = _uiState.value

                if (state.filters.watchedFilter == WatchedFilter.WATCHED && state.query.isBlank()) {
                    searchWatchedLocally(state.filters)
                    return@collect
                }

                _uiState.update { state ->
                    val filtered = state.results
                        .map { it.copy(isWatched = it.kinopoiskId in watchedIds) }
                        .filter { movie ->
                            when (state.filters.watchedFilter) {
                                WatchedFilter.WATCHED -> movie.isWatched
                                WatchedFilter.UNWATCHED -> !movie.isWatched
                            }
                        }

                    state.copy(
                        results = filtered,
                        isEmpty = filtered.isEmpty() && !state.isLoading
                    )
                }
            }
        }
    }

    private fun performSearch(reset: Boolean) {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.update {
                if (reset) it.copy(isLoading = true, isError = false)
                else it.copy(isLoadingMore = true, isError = false)
            }

            if (state.filters.watchedFilter == WatchedFilter.WATCHED && state.query.isBlank()) {
                searchWatchedLocally(state.filters)
                return@launch
            }

            val page = if (reset) 1 else state.currentPage + 1

            runCatching { repository.search(state.query, state.filters, page) }
                .onSuccess { response ->
                    val watchedIds = profileRepository.getWatchedIds().toSet()

                    val filteredItems = when (state.filters.watchedFilter) {
                        WatchedFilter.WATCHED -> response.items.filter { it.kinopoiskId in watchedIds }
                        WatchedFilter.UNWATCHED -> response.items.filter { it.kinopoiskId !in watchedIds }
                    }

                    val processedItems = filteredItems.map { movie ->
                        movie.copy(isWatched = watchedIds.contains(movie.kinopoiskId))
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            results = if (reset) processedItems else it.results + processedItems,
                            isEmpty = reset && processedItems.isEmpty(),
                            currentPage = page,
                            hasMorePages = response.items.isNotEmpty() && page < response.totalPages
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            isError = true,
                            errorMessage = e.message
                        )
                    }
                }
        }
    }

    private suspend fun searchWatchedLocally(filters: SearchFilters) {
        val watched = profileRepository.watchedMovies.first()

        val genreName = filters.genreId?.let { id ->
            _uiState.value.availableGenres.firstOrNull { it.id == id }?.genre
        }
        val countryName = filters.countryId?.let { id ->
            _uiState.value.availableCountries.firstOrNull { it.id == id }?.country
        }

        val filtered = watched.filter { movie ->
            val yearOk = movie.year == null || movie.year in filters.yearFrom..filters.yearTo
            val ratingOk = movie.ratingKinopoisk == null ||
                    (movie.ratingKinopoisk >= filters.ratingFrom && movie.ratingKinopoisk <= filters.ratingTo)
            val typeOk = when (filters.type) {
                SearchType.ALL -> true
                SearchType.FILM -> movie.type !in setOf("TV_SERIES", "MINI_SERIES", "TV_SHOW")
                SearchType.SERIES -> movie.type in setOf("TV_SERIES", "MINI_SERIES", "TV_SHOW")
            }
            val genreOk = genreName == null || movie.genres.any {
                it.genre.equals(genreName, ignoreCase = true)
            }

            val countryOk = countryName == null
                    || movie.countryNames.any { it.equals(countryName, ignoreCase = true) }

            yearOk && ratingOk && typeOk && genreOk && countryOk
        }

        _uiState.update {
            it.copy(
                isLoading = false,
                isLoadingMore = false,
                results = filtered.map { it.copy(isWatched = true) },
                isEmpty = filtered.isEmpty(),
                currentPage = 1,
                hasMorePages = false
            )
        }
    }

    private fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMorePages) return
        performSearch(reset = false)
    }
}