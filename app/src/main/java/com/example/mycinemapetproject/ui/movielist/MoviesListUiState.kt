package com.example.mycinemapetproject.ui.movielist

import com.example.mycinemapetproject.data.models.MovieItem

data class MoviesListUiState (
    val movies: List<MovieItem> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val hasMorePages: Boolean = true,
    val currentPage: Int = 1
)