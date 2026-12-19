package com.example.mycinemapetproject.ui.gallery

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.data.models.ImageType
import com.example.mycinemapetproject.data.repository.FilmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GalleryViewModel @Inject constructor(
    private val filmRepository: FilmRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val filmId: Int = savedStateHandle["filmId"] ?: 0

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    init {
        loadAllTypes()
    }

    fun onAction(action: GalleryAction) {
        when (action) {
            is GalleryAction.SelectType -> selectType(action.index)
            GalleryAction.Retry -> loadAllTypes()
            GalleryAction.LoadMore -> loadMore()
        }
    }

    private fun loadAllTypes() {
        if (filmId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isEmpty = true,
                    errorMessage = "Invalid film id: $filmId"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isError = false,
                    isEmpty = false,
                    errorMessage = null
                )
            }

            runCatching {
                coroutineScope {
                    ImageType.entries
                        .map { type ->
                            async {
                                runCatching {
                                    filmRepository.getImages(filmId, type.apiValue, page = 1)
                                }.getOrNull()
                                    ?.takeIf { it.items.isNotEmpty() }
                                    ?.let { response ->
                                        GalleryGroup(
                                            type = type,
                                            total = response.total,
                                            images = response.items,
                                            currentPage = 1,
                                            hasMorePages = response.items.size < response.total
                                        )
                                    }
                            }
                        }
                        .awaitAll()
                        .filterNotNull()
                }
            }.onSuccess { groups ->
                if (groups.isEmpty()) {
                    _uiState.update {
                        it.copy(isLoading = false, isEmpty = true)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            groups = groups,
                            selectedIndex = 0
                        )
                    }
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isError = true,
                        errorMessage = e.message
                    )
                }
            }
        }
    }

    private fun selectType(index: Int) {
        _uiState.update {
            if (index in it.groups.indices) it.copy(selectedIndex = index) else it
        }
    }

    private fun loadMore() {
        val state = _uiState.value
        val group = state.selectedGroup ?: return
        if (!group.hasMorePages) return

        viewModelScope.launch {
            val nextPage = group.currentPage + 1
            runCatching {
                filmRepository.getImages(filmId, group.type.apiValue, nextPage)
            }.onSuccess { response ->
                _uiState.update { current ->
                    val groups = current.groups.toMutableList()
                    val idx = current.selectedIndex
                    val old = groups.getOrNull(idx) ?: return@update current
                    val newImages = old.images + response.items
                    groups[idx] = old.copy(
                        images = newImages,
                        currentPage = nextPage,
                        hasMorePages = newImages.size < old.total
                    )
                    current.copy(groups = groups)
                }
            }
        }
    }
}