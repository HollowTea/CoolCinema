package com.example.mycinemapetproject.ui.profile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class CollectionMoviesViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val collectionId: Long = savedStateHandle["collectionId"] ?: 0L
    private val isHistory: Boolean = savedStateHandle["isHistory"] ?: false
    private val hideWatchedOverlay: Boolean = savedStateHandle["hideWatchedOverlay"] ?: false

    private val sourceFlow = if (isHistory) {
        profileRepository.getHistory()
    } else {
        profileRepository.getMoviesInCollection(collectionId)
    }

    val movies: Flow<List<MovieItem>> = if (hideWatchedOverlay) {
        sourceFlow.map { movies -> movies.map { it.copy(isWatched = false) } }
    } else {
        combine(sourceFlow, profileRepository.watchedIdsFlow) { movies, watchedIds ->
            movies.map { it.copy(isWatched = it.kinopoiskId in watchedIds) }
        }
    }
}