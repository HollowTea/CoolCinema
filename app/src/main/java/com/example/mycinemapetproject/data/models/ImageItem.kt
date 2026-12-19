package com.example.mycinemapetproject.data.models

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ImageItem(
    @Json(name = "imageUrl") val url: String?,
    val previewUrl: String?,
    val type: String?
)
