package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FilmDetails(
    val kinopoiskId: Int,
    val imdbId: String?,
    val nameRu: String?,
    val nameEn: String?,
    val nameOriginal: String?,
    val posterUrl: String?,
    val posterUrlPreview: String?,
    val logoUrl: String?,
    val ratingKinopoisk: Double?,
    val ratingAgeLimits: String?,
    val year: Int?,
    val filmLength: Int?,
    val slogan: String?,
    val description: String?,
    val shortDescription: String?,
    val type: String?,
    val countries: List<CountryInMovie>,
    val genres: List<GenreInMovie>,
    val startYear: Int?,
    val endYear: Int?
)
