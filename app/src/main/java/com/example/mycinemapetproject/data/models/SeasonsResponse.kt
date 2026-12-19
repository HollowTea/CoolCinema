package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SeasonsResponse(
   val total: Int,
  val items: List<Season>
)
