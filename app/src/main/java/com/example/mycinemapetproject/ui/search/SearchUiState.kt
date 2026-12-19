package com.example.mycinemapetproject.ui.search

import com.example.mycinemapetproject.data.models.Country
import com.example.mycinemapetproject.data.models.Genre
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.SearchFilters

data class SearchUiState(
    val query: String = "",
    val filters: SearchFilters = SearchFilters(),
    val results: List<MovieItem> = emptyList(),
    val availableCountries: List<Country> = emptyList(),
    val availableGenres: List<Genre> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true
)

sealed interface SearchAction {
    data class OnQueryChange(val query: String) : SearchAction
    data class OnFiltersApply(val filters: SearchFilters) : SearchAction
    data object LoadMore : SearchAction
    data object Retry : SearchAction
}