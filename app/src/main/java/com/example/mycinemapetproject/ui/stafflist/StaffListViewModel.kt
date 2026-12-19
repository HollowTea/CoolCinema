package com.example.mycinemapetproject.ui.stafflist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.repository.FilmRepository
import com.example.mycinemapetproject.utils.ProfessionKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffListViewModel @Inject constructor(
    private val repository: FilmRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val filmId: Int = savedStateHandle["filmId"] ?: 0
    private val filmTitleArg: String = savedStateHandle["filmTitle"] ?: ""
    private val typeArg: String = savedStateHandle["type"] ?: "ACTORS"
    private val isSeriesArg: Boolean = savedStateHandle["isSeries"] ?: false

    private val type: StaffListType = StaffListType.from(typeArg)
    private val titleRes = resolveTitleRes(type, isSeriesArg)

    private val _uiState = MutableStateFlow(
        StaffListUiState(
            filmTitle = filmTitleArg,
            titleRes = titleRes,
            type = type
        )
    )
    val uiState: StateFlow<StaffListUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onAction(action: StaffListAction) {
        when (action) {
            StaffListAction.Retry -> load()
        }
    }

    private fun load() {
        if (filmId <= 0) {
            _uiState.update {
                it.copy(isLoading = false, isEmpty = true, errorMessage = "Invalid film id: $filmId")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, isError = false, isEmpty = false, errorMessage = null)
            }

            runCatching { repository.getStaff(filmId) }
                .onSuccess { allStaff ->
                    val filtered = when (type) {
                        StaffListType.ACTORS -> allStaff
                            .filter { it.professionKey in ProfessionKeys.ACTOR_KEYS }
                            .filter { !it.nameRu.isNullOrBlank() || !it.nameEn.isNullOrBlank() }
                            .distinctBy { it.nameRu ?: it.nameEn ?: it.staffId.toString() }

                        StaffListType.CREW -> allStaff
                            .filter { it.professionKey in ProfessionKeys.CREW_KEYS }
                            .filter { !it.nameRu.isNullOrBlank() || !it.nameEn.isNullOrBlank() }
                            .distinctBy { it.nameRu ?: it.nameEn ?: it.staffId.toString() }
                    }

                    if (filtered.isEmpty()) {
                        _uiState.update { it.copy(isLoading = false, isEmpty = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, staff = filtered) }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, isError = true, errorMessage = e.message)
                    }
                }
        }
    }

    private fun resolveTitleRes(type: StaffListType, isSeries: Boolean): Int = when {
        type == StaffListType.ACTORS && isSeries -> R.string.section_actors_series
        type == StaffListType.ACTORS -> R.string.section_actors
        isSeries -> R.string.section_crew_series
        else -> R.string.section_crew
    }
}