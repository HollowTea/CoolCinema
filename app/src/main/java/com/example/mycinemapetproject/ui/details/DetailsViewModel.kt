package com.example.mycinemapetproject.ui.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.toMovieItem
import com.example.mycinemapetproject.data.repository.FilmRepository
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.utils.ProfessionKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val repository: FilmRepository,
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val filmId: Int = savedStateHandle["id"] ?: 0

    private val _uiState = MutableStateFlow(DetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFilm()
        observeWatchedState()
    }

    fun loadFilm() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isError = false) }

            coroutineScope {
                val filmDeferred = async { runCatching { repository.getFilmDetails(filmId) } }
                val seasonsDeferred = async { runCatching { repository.getSeasons(filmId) } }

                val result = filmDeferred.await()
                val film = result.getOrNull()

                if (film == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isError = true,
                            errorMessage = result.exceptionOrNull()?.message
                        )
                    }
                    return@coroutineScope
                }

                val seasonsResponse = seasonsDeferred.await().getOrNull()
                val validSeasons = if (isSeries(film) && seasonsResponse != null) {
                    seasonsResponse.items.filter { it.episodes.isNotEmpty() }
                } else {
                    emptyList()
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        film = film,
                        seasonsCount = validSeasons.size.takeIf { it > 0 },
                        episodesCount = validSeasons.sumOf { it.episodes.size }.takeIf { validSeasons.isNotEmpty() }
                    )
                }

                profileRepository.addToHistory(film.toMovieItem())
                loadSections(film)
            }
        }
    }

    private fun loadSections(film: FilmDetails) {
        viewModelScope.launch {
            coroutineScope {
                _uiState.update {
                    it.copy(
                        isLoadingActors = true,
                        isLoadingImages = true,
                        isLoadingSimilar = true
                    )
                }

                val staffDeferred = async { runCatching { repository.getStaff(filmId) } }
                val imagesDeferred = async { runCatching { repository.getImages(filmId) } }
                val similarDeferred = async { runCatching { repository.getSimilars(filmId) } }

                staffDeferred.await().onSuccess { staff ->
                    val actors = staff
                        .filter { it.professionKey in ProfessionKeys.ACTOR_KEYS }
                        .filter { !it.nameRu.isNullOrBlank() || !it.nameEn.isNullOrBlank() }
                        .distinctBy { it.nameRu ?: it.nameEn ?: it.staffId.toString() }

                    val crew = staff
                        .filter { it.professionKey in ProfessionKeys.CREW_KEYS }
                        .filter { !it.nameRu.isNullOrBlank() || !it.nameEn.isNullOrBlank() }
                        .distinctBy { it.nameRu ?: it.nameEn ?: it.staffId.toString() }

                    _uiState.update {
                        it.copy(
                            actors = actors,
                            actorsTotal = actors.size,
                            crew = crew,
                            crewTotal = crew.size,
                            isLoadingActors = false
                        )
                    }
                }.onFailure {
                    _uiState.update { it.copy(isLoadingActors = false) }
                }

                imagesDeferred.await().onSuccess { images ->
                    _uiState.update {
                        it.copy(
                            images = images.items,
                            imagesTotal = images.total,
                            isLoadingImages = false
                        )
                    }
                }.onFailure {
                    _uiState.update { it.copy(isLoadingImages = false) }
                }

                similarDeferred.await().onSuccess { similar ->
                    val watchedIds = profileRepository.getWatchedIds().toSet()
                    _uiState.update {
                        it.copy(
                            similar = similar.map { movie ->
                                movie.copy(isWatched = watchedIds.contains(movie.kinopoiskId))
                            },
                            isLoadingSimilar = false
                        )
                    }
                }.onFailure {
                    _uiState.update { it.copy(isLoadingSimilar = false) }
                }
            }
        }
    }

    fun updateActionPanel(
        isFavorite: Boolean? = null,
        isWatchLater: Boolean? = null,
        isWatched: Boolean? = null
    ) {
        _uiState.update {
            it.copy(
                isFavorite = isFavorite ?: it.isFavorite,
                isWatchLater = isWatchLater ?: it.isWatchLater,
                isWatched = isWatched ?: it.isWatched
            )
        }
    }

    fun getShareUrl(): String? {
        val film = _uiState.value.film ?: return null
        return film.imdbId
            ?.takeIf { it.isNotBlank() }
            ?.let { "https://www.imdb.com/title/$it/" }
    }

    private fun isSeries(film: FilmDetails): Boolean {
        return film.type in setOf("TV_SERIES", "MINI_SERIES", "TV_SHOW")
    }

    private fun observeWatchedState() {
        viewModelScope.launch {
            profileRepository.watchedIdsFlow.collect { watchedIds ->
                _uiState.update { state ->
                    state.copy(
                        similar = state.similar.map { movie ->
                            movie.copy(isWatched = movie.kinopoiskId in watchedIds)
                        }
                    )
                }
            }
        }
    }
}