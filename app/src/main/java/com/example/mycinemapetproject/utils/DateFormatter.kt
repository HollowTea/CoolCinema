package com.example.mycinemapetproject.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {

    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private val displayFormatter = DateTimeFormatter.ofPattern(
        "d MMMM yyyy",
        Locale.forLanguageTag("ru")
    )

    fun formatReleaseDate(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return runCatching {
            LocalDate.parse(raw, isoFormatter).format(displayFormatter)
        }.getOrNull()
    }
}