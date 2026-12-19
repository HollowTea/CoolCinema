package com.example.mycinemapetproject.data.models

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OnboardingSlide(
    val title: Int,
    val imageRes: Int
)