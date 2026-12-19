package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StaffByIdResponse(
    val personId: Int,
    val nameRu: String? = null,
    val nameEn: String? = null,
    val posterUrl: String? = null,
    val profession: String? = null,
    val films: List<StaffFilmResponse> = emptyList()
)
