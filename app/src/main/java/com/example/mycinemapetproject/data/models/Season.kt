package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Season(
    val number: Int,
    val episodes: List<Episode>
)