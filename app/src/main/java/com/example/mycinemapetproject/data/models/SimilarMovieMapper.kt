package com.example.mycinemapetproject.data.models



fun SimilarMovie.toMovieItem(): MovieItem = MovieItem(
    kinopoiskId = filmId,
    nameRu = nameRu,
    nameEn = nameEn,
    nameOriginal = nameOriginal,
    genres = emptyList(),
    ratingKinopoisk = null,
    posterUrlPreview = posterUrlPreview,
    type = null,
    isWatched = false
)