package com.example.mycinemapetproject.ui.home

import com.example.mycinemapetproject.data.models.Category

sealed class HomeUiState {
    object Loading: HomeUiState()
    data class Success(val categories: List<Category>): HomeUiState()
    data class Error(val message: String?): HomeUiState()
}