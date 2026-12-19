package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.models.FiltersResponse
import com.example.mycinemapetproject.data.models.MoviesResponse
import com.example.mycinemapetproject.data.models.SearchFilters
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val api: KinopoiskUnofficialApi
) {
    suspend fun getFilters(): FiltersResponse = api.getFiltersForSearch()

    suspend fun search(query: String, filters: SearchFilters, page: Int): MoviesResponse =
        api.searchFilms(
            keyword = query.takeIf { it.isNotBlank() },
            countryId = filters.countryId,
            genreId = filters.genreId,
            order = filters.order.apiValue,
            type = filters.type.apiValue,
            ratingFrom = filters.ratingFrom,
            ratingTo = filters.ratingTo,
            yearFrom = filters.yearFrom,
            yearTo = filters.yearTo,
            page = page
        )
}