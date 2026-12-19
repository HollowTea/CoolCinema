package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StaffResponse(
    val total: Int,
    val items: List<StaffMember>
)
