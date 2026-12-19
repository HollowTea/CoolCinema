package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MoviesResponse(
    val total: Int,
    val totalPages: Int,
    val items: List<MovieItem>
)