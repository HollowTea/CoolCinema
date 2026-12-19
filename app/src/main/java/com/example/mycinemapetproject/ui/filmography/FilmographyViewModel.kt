package com.example.mycinemapetproject.ui.filmography

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.StaffByIdResponse
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.data.repository.StaffRepository
import com.example.mycinemapetproject.utils.ProfessionMapper
import com.example.mycinemapetproject.utils.orNullIfBlank
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FilmographyViewModel @Inject constructor(
    private val staffRepository: StaffRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val staffId: Int = savedStateHandle["staffId"] ?: 0
    private val staffNameArg: String = savedStateHandle["staffName"] ?: ""

    private val _uiState = MutableStateFlow(FilmographyUiState(staffName = staffNameArg))
    val uiState: StateFlow<FilmographyUiState> = _uiState.asStateFlow()

    init {
        load()
        observeWatchedState()
    }

    fun onAction(action: FilmographyAction) {
        when (action) {
            is FilmographyAction.SelectProfession -> selectProfession(action.index)
            FilmographyAction.Retry -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, isError = false, errorMessage = null)
            }

            runCatching { staffRepository.getStaffDetails(staffId) }
                .onSuccess { response ->
                    val groups = buildGroups(response)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            staffName = it.staffName.ifBlank {
                                response.nameRu.orNullIfBlank()
                                    ?: response.nameEn.orNullIfBlank()
                                    ?: ""
                            },
                            professions = groups,
                            selectedIndex = 0
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, isError = true, errorMessage = e.message)
                    }
                }
        }
    }

    /** Реактивно обновляет isWatched у всех фильмов во всех профессиях. */
    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                _uiState.update { state ->
                    state.copy(
                        professions = state.professions.map { group ->
                            group.copy(
                                films = group.films.map { movie ->
                                    movie.copy(isWatched = movie.kinopoiskId in watchedIds)
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    private fun selectProfession(index: Int) {
        _uiState.update {
            if (index in it.professions.indices) it.copy(selectedIndex = index) else it
        }
    }

    private suspend fun buildGroups(response: StaffByIdResponse): List<ProfessionGroup> {
        val watchedIds = profileRepository.getWatchedIds().toSet()

        return response.films
            .filter { it.filmId != null && !it.professionKey.isNullOrBlank() }
            .groupBy { normalizeProfessionKey(requireNotNull(it.professionKey)) }
            .mapNotNull { (key, films) ->
                val textRes = ProfessionMapper.toResId(key)
                val textFallback = films.firstOrNull()?.professionText.orNullIfBlank() ?: key

                val movieItems = films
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

                if (movieItems.isEmpty()) null
                else ProfessionGroup(
                    professionKey = key,
                    professionTextRes = textRes,
                    professionTextFallback = textFallback,
                    films = movieItems
                )
            }
            .sortedWith(
                compareBy<ProfessionGroup> {
                    val idx = PROFESSION_ORDER.indexOf(it.professionKey)
                    if (idx >= 0) idx else Int.MAX_VALUE
                }.thenByDescending { it.films.size }
            )
    }

    private fun normalizeProfessionKey(key: String): String = when (key) {
        "HIMSELF", "HERSELF", "HRONO_TITR_MALE", "HRONO_TITR_FEMALE" -> "CAMEO"
        else -> key
    }

    companion object {
        private val PROFESSION_ORDER = listOf(
            "ACTOR", "DIRECTOR", "WRITER", "PRODUCER",
            "OPERATOR", "COMPOSER", "DESIGN", "EDITOR", "CAMEO"
        )
    }
}