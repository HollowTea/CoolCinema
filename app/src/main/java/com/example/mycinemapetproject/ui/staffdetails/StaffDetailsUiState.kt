package com.example.mycinemapetproject.ui.staffdetails

import com.example.mycinemapetproject.data.models.MovieItem

data class StaffDetailsUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val name: String = "",
    val staffId: Int = 0,
    val profession: String = "",
    val posterUrl: String? = null,
    val bestMovies: List<MovieItem> = emptyList(),
    val filmographyCount: Int = 0
)

sealed interface StaffDetailsAction {
    data object Retry : StaffDetailsAction
}