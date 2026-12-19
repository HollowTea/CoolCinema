package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.models.MoviesListResult
import com.example.mycinemapetproject.data.models.FixedCategoryType
import com.example.mycinemapetproject.utils.DateHelper
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MoviesListRepository @Inject constructor(private val api: KinopoiskUnofficialApi) {

    suspend fun getMovies(
        fixedType: FixedCategoryType?,
        genreId: Int?,
        countryId: Int?,
        page: Int
    ): MoviesListResult =
        when (fixedType) {
            FixedCategoryType.TOP_250 -> {
                val response = api.getFilmsTop250(page = page)
                MoviesListResult(response.items, response.totalPages)
            }

            FixedCategoryType.POPULAR_FILMS -> {
                val response = api.getPopularFilms(page = page)
                MoviesListResult(response.items, response.totalPages)
            }

            FixedCategoryType.PREMIERES -> {
                val currentYear = DateHelper.getCurrentYear()
                val currentMonth = DateHelper.getCurrentMonthString()
                val response = api.getPremiers(currentYear, currentMonth)
                MoviesListResult(response.items, 1)
            }

            FixedCategoryType.POPULAR_SERIES -> {
                val response = api.getPopularSeries(page = page)
                MoviesListResult(response.items, response.totalPages)
            }

            null -> {
                requireNotNull(genreId) { "genreId required for Dynamic" }
                requireNotNull(countryId) { "countryId required for Dynamic" }
                val response = api.getFilmsByFilters(
                    countryId,
                    genreId,
                    page = page
                )
                MoviesListResult(response.items, response.totalPages)
            }
        }
}