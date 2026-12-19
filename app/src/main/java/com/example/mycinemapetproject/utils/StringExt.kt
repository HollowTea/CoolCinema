package com.example.mycinemapetproject.utils

import java.util.Locale

fun String?.orNullIfBlank(): String? = this?.takeIf { it.isNotBlank() }

fun String.capitalizeRu(): String = replaceFirstChar {
    if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("ru")) else it.toString()
}