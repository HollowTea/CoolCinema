package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.utils.DateHelper
import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.models.Category
import com.example.mycinemapetproject.data.models.FixedCategoryType
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.utils.DynamicCategoryFilter.popularGenresId
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class HomeRepository @Inject constructor(
    private val api: KinopoiskUnofficialApi
) {

    suspend fun getTop250(page: Int = 1): List<MovieItem> {
        return api.getFilmsTop250(page = page).items
    }

    suspend fun getPremieres(): List<MovieItem> {
        val currentMonth = DateHelper.getCurrentMonthString()
        val currentYear = DateHelper.getCurrentYear()
        return api.getPremiers(currentYear, currentMonth).items
    }

    suspend fun getPopularFilms(page: Int = 1): List<MovieItem> {
        return api.getPopularFilms(page = page).items
    }

    suspend fun getPopularSeries(page: Int = 1): List<MovieItem> {
        return api.getPopularSeries(page = page).items
    }

    private suspend fun getFilmsByFilters(): List<Category.Dynamic> {
        val filters = api.getFiltersForSearch()

        val filteredGenres = filters.genres.filter { it.id in popularGenresId }

        val selectedCountries = filters.countries.shuffled().take(2)
        val selectedGenres = filteredGenres.shuffled().take(2)

        val pairs = selectedCountries
            .zip(selectedGenres)
            .shuffled()

        return pairs.map { (country, genre) ->
            val allMovies = api.getFilmsByFilters(
                countries = country.id,
                genres = genre.id
            ).items

            Category.Dynamic(
                genre = genre.genre,
                country = country.country,
                genreId = genre.id,
                countryId = country.id,
                movies = allMovies.take(MAX_MOVIES_PER_CATEGORY),
                hasMore = allMovies.size > MAX_MOVIES_PER_CATEGORY
            )
        }
    }

    suspend fun getHomepageData(): List<Category> = coroutineScope {
        val top250Deferred = async { runCatching { getTop250() } }
        val premieresDeferred = async { runCatching { getPremieres() } }
        val popularFilmsDeferred = async { runCatching { getPopularFilms() } }
        val popularSeriesDeferred = async { runCatching { getPopularSeries() } }
        val dynamicDeferred = async { runCatching { getFilmsByFilters() } }

        val top250Result = top250Deferred.await()
        val premieresResult = premieresDeferred.await()
        val popularFilmsResult = popularFilmsDeferred.await()
        val popularSeriesResult = popularSeriesDeferred.await()
        val dynamicResult = dynamicDeferred.await()

        val allResults = listOf(
            top250Result,
            premieresResult,
            popularFilmsResult,
            popularSeriesResult,
            dynamicResult
        )

        if (allResults.all { it.isFailure }) {
            throw allResults.firstNotNullOfOrNull { it.exceptionOrNull() }
                ?: IllegalStateException("All homepage requests failed")
        }

        val top250 = top250Result.getOrDefault(emptyList())
        val premieres = premieresResult.getOrDefault(emptyList())
        val popularFilms = popularFilmsResult.getOrDefault(emptyList())
        val popularSeries = popularSeriesResult.getOrDefault(emptyList())

        val fixedCategories = listOf(
            Category.Fixed(
                FixedCategoryType.TOP_250,
                top250.take(MAX_MOVIES_PER_CATEGORY),
                top250.size > MAX_MOVIES_PER_CATEGORY
            ),
            Category.Fixed(
                FixedCategoryType.POPULAR_FILMS,
                popularFilms.take(MAX_MOVIES_PER_CATEGORY),
                popularFilms.size > MAX_MOVIES_PER_CATEGORY
            ),
            Category.Fixed(
                FixedCategoryType.POPULAR_SERIES,
                popularSeries.take(MAX_MOVIES_PER_CATEGORY),
                popularSeries.size > MAX_MOVIES_PER_CATEGORY
            ),
            Category.Fixed(
                FixedCategoryType.PREMIERES,
                premieres.take(MAX_MOVIES_PER_CATEGORY),
                premieres.size > MAX_MOVIES_PER_CATEGORY
            )
        )
        fixedCategories + dynamicResult.getOrDefault(emptyList())
    }

    companion object {
        private const val MAX_MOVIES_PER_CATEGORY = 15
    }
}