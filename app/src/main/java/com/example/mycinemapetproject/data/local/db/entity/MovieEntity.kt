package com.example.mycinemapetproject.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.mycinemapetproject.data.models.GenreInMovie
import com.example.mycinemapetproject.data.models.MovieItem

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val kinopoiskId: Int,
    val nameRu: String?,
    val nameOriginal: String?,
    val posterUrlPreview: String?,
    val ratingKinopoisk: Double?,
    val year: Int?,
    val type: String?,
    val genresString: String, //сохранение жанров через запятую
    val countryNames: String = ""
)

//мапперы
fun MovieItem.toEntity(): MovieEntity = MovieEntity(
    kinopoiskId = kinopoiskId,
    nameRu = nameRu,
    nameOriginal = nameOriginal,
    posterUrlPreview = posterUrlPreview,
    ratingKinopoisk = ratingKinopoisk,
    year = year,
    type = type,
    genresString = genres.joinToString(", ") { it.genre },
    countryNames = countryNames.joinToString(", ")
)

fun MovieEntity.toMovieItem(): MovieItem = MovieItem(
    kinopoiskId = kinopoiskId,
    nameRu = nameRu,
    nameOriginal = nameOriginal,
    nameEn = null,
    genres = genresString.split(", ").filter { it.isNotBlank() }.map {GenreInMovie(it)},
    ratingKinopoisk = ratingKinopoisk,
    posterUrlPreview = posterUrlPreview,
    type = type,
    year = year,
    countryNames = countryNames.split(", ").filter { it.isNotBlank() },
    isWatched = false //заполнится динамически при запросе
)


