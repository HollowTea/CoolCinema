package com.example.mycinemapetproject.ui.seasons

import com.example.mycinemapetproject.data.models.Episode
import com.example.mycinemapetproject.data.models.Season

data class SeasonsUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val seriesTitle: String = "",
    val seasons: List<Season> = emptyList(),
    val selectedIndex: Int = 0
) {
    val selectedSeason: Season?
        get() = seasons.getOrNull(selectedIndex)

    val selectedEpisodes: List<Episode>
        get() = selectedSeason?.episodes.orEmpty()
}

sealed interface SeasonsAction {
    data class SelectSeason(val index: Int) : SeasonsAction
    data object Retry : SeasonsAction
}