package com.example.mycinemapetproject.data.models

import android.os.Parcelable
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize


@Parcelize
@JsonClass(generateAdapter = true)
data class MovieItem(
    val kinopoiskId: Int,
    val nameRu: String?,
    val nameOriginal: String?,
    val nameEn: String?,
    val genres: List<GenreInMovie>,
    val ratingKinopoisk: Double?,
    val posterUrlPreview: String?,
    val type: String?,
    val year: Int? = null,
    val countryNames: List<String> = emptyList(),
    val isWatched: Boolean = false // на будущее когда будет БД
): Parcelable