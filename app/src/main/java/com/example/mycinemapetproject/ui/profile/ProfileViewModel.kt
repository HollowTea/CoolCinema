package com.example.mycinemapetproject.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.local.db.entity.CollectionEntity
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.repository.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    val watchedMovies: Flow<List<MovieItem>> = profileRepository.watchedMovies
    val collections: Flow<List<CollectionEntity>> = profileRepository.allCollections
    val history: Flow<List<MovieItem>> = combine(
        profileRepository.getHistory(),
        profileRepository.watchedIdsFlow
    ) { movies, watchedIds ->
        movies.map { it.copy(isWatched = it.kinopoiskId in watchedIds) }
    }

    val collectionsWithCounts: Flow<List<CollectionWithCount>> = combine(
        profileRepository.allCollections,
        profileRepository.collectionCounts
    ) { collections, counts ->
        collections.map { collection ->
            CollectionWithCount(
                collection = collection,
                count = counts[collection.id] ?: 0
            )
        }
    }

    private val _events = MutableSharedFlow<ProfileEvent>()
    val events: SharedFlow<ProfileEvent> = _events.asSharedFlow()

    fun clearHistory() {
        viewModelScope.launch {
            runCatching { profileRepository.clearHistory() }
                .onFailure { _events.emit(ProfileEvent.ShowError) }
        }
    }

    fun clearWatched() {
        viewModelScope.launch {
            runCatching { profileRepository.clearWatched() }
                .onFailure { _events.emit(ProfileEvent.ShowError) }
        }
    }

    fun deleteCollection(id: Long) {
        viewModelScope.launch {
            runCatching { profileRepository.deleteCollection(id) }
                .onFailure { _events.emit(ProfileEvent.ShowError) }
        }
    }

    fun createCollection(name: String) {
        viewModelScope.launch {
            runCatching { profileRepository.createCollection(name) }
                .onFailure { _events.emit(ProfileEvent.ShowError) }
        }
    }

    data class CollectionWithCount(
        val collection: CollectionEntity,
        val count: Int
    )
}

sealed interface ProfileEvent {
    data object ShowError : ProfileEvent
}

