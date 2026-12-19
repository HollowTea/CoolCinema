package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StaffFilmResponse(
    val filmId: Int? = null,
    val nameRu: String? = null,
    val nameEn: String? = null,
    val nameOriginal: String? = null,
    val rating: String? = null,
    val general: Boolean? = null,
    val professionKey: String? = null,
    val professionText: String? = null
)
