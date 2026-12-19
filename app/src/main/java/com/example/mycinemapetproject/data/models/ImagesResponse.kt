package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ImagesResponse(
   val total: Int,
   val items: List<ImageItem>
)