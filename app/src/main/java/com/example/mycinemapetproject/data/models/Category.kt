package com.example.mycinemapetproject.data.models

sealed class Category {

    abstract val movies: List<MovieItem>
    abstract val hasMore: Boolean

    data class Fixed(
        val type: FixedCategoryType,
        override val movies: List<MovieItem>,
        override val hasMore: Boolean
    ) : Category()

    data class Dynamic(
        val genre: String,
        val country: String,
        val genreId: Int,
        val countryId: Int,
        override val movies: List<MovieItem>,
        override val hasMore: Boolean
    ) : Category()

}