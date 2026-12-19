package com.example.mycinemapetproject.data.models

data class SearchFilters(
    val type: SearchType = SearchType.ALL,
    val countryId: Int? = null,
    val genreId: Int? = null,
    val yearFrom: Int = MIN_YEAR,
    val yearTo: Int = MAX_YEAR,
    val ratingFrom: Int = 1,
    val ratingTo: Int = 10,
    val order: SearchOrder = SearchOrder.RATING,
    val watchedFilter: WatchedFilter = WatchedFilter.UNWATCHED
) {
    companion object {
        const val MIN_YEAR = 1950
        const val MAX_YEAR = 2026
    }
}

enum class SearchType(val apiValue: String?) {
    ALL(null), FILM("FILM"), SERIES("TV_SERIES")
}

enum class SearchOrder(val apiValue: String) {
    RATING("RATING"), POPULARITY("NUM_VOTE"), DATE("YEAR")
}

enum class WatchedFilter {
    UNWATCHED,
    WATCHED
}