package com.example.mycinemapetproject.ui.filmography

import android.content.Context
import androidx.annotation.StringRes
import com.example.mycinemapetproject.data.models.MovieItem

data class ProfessionGroup(
    val professionKey: String,
    @StringRes val professionTextRes: Int,
    val professionTextFallback: String,
    val films: List<MovieItem>
) {
    fun getTitle(context: Context): String =
        if (professionTextRes != 0) context.getString(professionTextRes)
        else professionTextFallback
}

data class FilmographyUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val staffName: String = "",
    val professions: List<ProfessionGroup> = emptyList(),
    val selectedIndex: Int = 0
) {
    val selectedGroup: ProfessionGroup?
        get() = professions.getOrNull(selectedIndex)
    val selectedFilms: List<MovieItem>
        get() = selectedGroup?.films.orEmpty()
}

sealed interface FilmographyAction {
    data class SelectProfession(val index: Int) : FilmographyAction
    data object Retry : FilmographyAction
}