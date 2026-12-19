package com.example.mycinemapetproject.data.api

import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.FiltersResponse
import com.example.mycinemapetproject.data.models.ImagesResponse
import com.example.mycinemapetproject.data.models.MoviesResponse
import com.example.mycinemapetproject.data.models.PremiersResponse
import com.example.mycinemapetproject.data.models.SeasonsResponse
import com.example.mycinemapetproject.data.models.SimilarResponse
import com.example.mycinemapetproject.data.models.StaffByIdResponse
import com.example.mycinemapetproject.data.models.StaffMember
import com.example.mycinemapetproject.data.models.StaffResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface KinopoiskUnofficialApi {

    @GET("api/v2.2/films/premieres")
    suspend fun getPremiers(
        @Query("year") year: Int,
        @Query("month") month: String
    ): PremiersResponse

    @GET("api/v2.2/films/collections")
    suspend fun getFilmsTop250(
        @Query("type") type: String = "TOP_250_MOVIES",
        @Query("page") page: Int = 1
    ): MoviesResponse

    @GET("api/v2.2/films/collections")
    suspend fun getPopularFilms(
        @Query("type") type: String = "TOP_POPULAR_MOVIES",
        @Query("page") page: Int = 1
    ): MoviesResponse

    @GET("api/v2.2/films/collections")
    suspend fun getPopularSeries(
        @Query("type") type: String = "POPULAR_SERIES",
        @Query("page") page: Int = 1
    ): MoviesResponse

    @GET("api/v2.2/films/filters")
    suspend fun getFiltersForSearch(): FiltersResponse

    @GET("api/v2.2/films")
    suspend fun getFilmsByFilters(
        @Query("countries") countries: Int,
        @Query("genres") genres: Int,
        @Query("page") page: Int = 1
    ): MoviesResponse

    @GET("api/v2.2/films/{id}")
    suspend fun getFilmDetails(@Path("id") id: Int): FilmDetails

    @GET("api/v1/staff")
    suspend fun getStaff(@Query("filmId") filmId: Int): List<StaffMember>

    @GET("api/v2.2/films/{id}/seasons")
    suspend fun getSeasons(@Path("id") id: Int): SeasonsResponse

    @GET("api/v2.2/films/{id}/images")
    suspend fun getImages(
        @Path("id") id: Int,
        @Query("type") type: String = "STILL",
        @Query("page") page: Int = 1
    ): ImagesResponse

    @GET("api/v2.2/films/{id}/similars")
    suspend fun getSimilars(@Path("id") id: Int): SimilarResponse

    @GET("api/v1/staff/{id}")
    suspend fun getStaffDetails(@Path("id") id: Int): StaffByIdResponse

    @GET("api/v2.2/films")
    suspend fun searchFilms(
        @Query("keyword") keyword: String? = null,
        @Query("countries") countryId: Int? = null,
        @Query("genres") genreId: Int? = null,
        @Query("order") order: String = "RATING",
        @Query("type") type: String? = null,
        @Query("ratingFrom") ratingFrom: Int = 1,
        @Query("ratingTo") ratingTo: Int = 10,
        @Query("yearFrom") yearFrom: Int = 1950,
        @Query("yearTo") yearTo: Int = 2026,
        @Query("page") page: Int = 1
    ): MoviesResponse
}