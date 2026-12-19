package com.example.mycinemapetproject.ui.gallery

import com.example.mycinemapetproject.data.models.ImageItem
import com.example.mycinemapetproject.data.models.ImageType

data class GalleryGroup(
    val type: ImageType,
    val total: Int,
    val images: List<ImageItem>,
    val currentPage: Int,
    val hasMorePages: Boolean
)

data class GalleryUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isEmpty: Boolean = false,
    val errorMessage: String? = null,
    val groups: List<GalleryGroup> = emptyList(),
    val selectedIndex: Int = 0
) {
    val selectedGroup: GalleryGroup?
        get() = groups.getOrNull(selectedIndex)

    val selectedImages: List<ImageItem>
        get() = selectedGroup?.images.orEmpty()
}

sealed interface GalleryAction {
    data class SelectType(val index: Int) : GalleryAction
    data object Retry : GalleryAction
    data object LoadMore : GalleryAction
}