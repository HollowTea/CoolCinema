package com.example.mycinemapetproject.data.models

fun FilmDetails.toMovieItem(): MovieItem = MovieItem(
    kinopoiskId = kinopoiskId,
    nameRu = nameRu,
    nameOriginal = nameOriginal,
    nameEn = nameEn,
    genres = genres,
    ratingKinopoisk = ratingKinopoisk,
    posterUrlPreview = posterUrlPreview,
    type = type,
    year = year ?: startYear,
    countryNames = countries.map { it.country },
    isWatched = false
)