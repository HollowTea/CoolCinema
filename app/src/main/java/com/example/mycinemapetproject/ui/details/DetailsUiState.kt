package com.example.mycinemapetproject.ui.details

import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.ImageItem
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.StaffMember

data class DetailsUiState(

    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val film: FilmDetails? = null,
    val seasonsCount: Int? = null,
    val episodesCount: Int? = null,

    val actors: List<StaffMember> = emptyList(),
    val actorsTotal: Int = 0,
    val crew: List<StaffMember> = emptyList(),
    val crewTotal: Int = 0,
    val images: List<ImageItem> = emptyList(),
    val imagesTotal: Int = 0,
    val similar: List<MovieItem> = emptyList(),

    val isLoadingActors: Boolean = false,
    val isLoadingImages: Boolean = false,
    val isLoadingSimilar: Boolean = false,

    val isFavorite: Boolean = false,
    val isWatchLater: Boolean = false,
    val isWatched: Boolean = false
)
