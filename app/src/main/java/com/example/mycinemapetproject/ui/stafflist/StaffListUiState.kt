package com.example.mycinemapetproject.ui.stafflist

import androidx.annotation.StringRes
import com.example.mycinemapetproject.data.models.StaffMember

data class StaffListUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val filmTitle: String = "",
    @StringRes val titleRes: Int = 0,
    val type: StaffListType = StaffListType.ACTORS,
    val staff: List<StaffMember> = emptyList()
)

sealed interface StaffListAction {
    data object Retry : StaffListAction
}