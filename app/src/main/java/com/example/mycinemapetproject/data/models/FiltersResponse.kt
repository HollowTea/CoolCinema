package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class FiltersResponse(
    val countries: List<Country>,
    val genres: List<Genre>
)