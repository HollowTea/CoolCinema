package com.example.mycinemapetproject.ui.details

import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.ImageItem
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.StaffMember

sealed class DetailsItem {

    data class Header(
        val film: FilmDetails,
        val actionPanel: ActionPanel
    ) : DetailsItem()

    data class SeasonsRow(
        val seasonsCount: Int,
        val episodesCount: Int
    ) : DetailsItem()

    data class Description(
        val shortText: String?,
        val fullText: String?
    ) : DetailsItem()

    data class SectionTitle(
        val title: String,
        val total: Int? = null,
        val sectionKey: SectionKey
    ) : DetailsItem()

    data class StaffRow(
        val staff: List<StaffMember>,
        val showProfession: Boolean
    ) : DetailsItem()

    data class GalleryRow(val images: List<ImageItem>) : DetailsItem()

    data class SimilarRow(val movies: List<MovieItem>) : DetailsItem()

    enum class SectionKey {
        ACTORS, CREW, GALLERY, SIMILAR
    }

    data class ActionPanel(
        val isFavorite: Boolean = false,
        val isWatchLater: Boolean = false,
        val isWatched: Boolean = false
    )
}