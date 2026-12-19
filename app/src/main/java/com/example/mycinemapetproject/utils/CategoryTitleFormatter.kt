package com.example.mycinemapetproject.utils

import android.content.Context
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.Category
import com.example.mycinemapetproject.data.models.FixedCategoryType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryTitleFormatter @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun format(category: Category): String = when (category) {
        is Category.Fixed -> formatFixedCategories(category.type)
        is Category.Dynamic -> formatDynamicCategories(category.genre, category.country)
    }

    fun formatDynamicCategories(genre: String, country: String): String {
        return "${getFormattedGenreName(genre)} ${getFormattedCountryName(country)}"
    }

    fun formatFixedCategories(type: FixedCategoryType): String = when (type) {
        FixedCategoryType.TOP_250 -> context.getString(R.string.top_250_title_homepage)
        FixedCategoryType.POPULAR_FILMS -> context.getString(R.string.popular_films_title_homepage)
        FixedCategoryType.POPULAR_SERIES -> context.getString(R.string.popular_series_title_homepage)
        FixedCategoryType.PREMIERES -> context.getString(R.string.premieres_title_homepage)
    }

    private fun getFormattedGenreName(genre: String): String = when (genre.lowercase()) {
        "триллер" -> context.getString(R.string.genre_thriller)
        "драма" -> context.getString(R.string.genre_drama)
        "криминал" -> context.getString(R.string.genre_crime)
        "мелодрама" -> context.getString(R.string.genre_melodrama)
        "детектив" -> context.getString(R.string.genre_detective)
        "фантастика" -> context.getString(R.string.genre_sci_fi)
        "приключения" -> context.getString(R.string.genre_adventure)
        "боевик" -> context.getString(R.string.genre_action)
        "фэнтези" -> context.getString(R.string.genre_fantasy)
        "комедия" -> context.getString(R.string.genre_comedy)
        "ужасы" -> context.getString(R.string.genre_horror)
        "мультфильм" -> context.getString(R.string.genre_cartoon)
        "аниме" -> context.getString(R.string.genre_anime)
        else -> genre.replaceFirstChar { it.uppercase() }
    }

    private fun getFormattedCountryName(country: String): String = when (country) {
        "США" -> context.getString(R.string.country_usa)
        "Россия" -> context.getString(R.string.country_russia)
        "Великобритания" -> context.getString(R.string.country_uk)
        "Франция" -> context.getString(R.string.country_france)
        "Германия" -> context.getString(R.string.country_germany)
        "Италия" -> context.getString(R.string.country_italy)
        "Испания" -> context.getString(R.string.country_spain)
        "Япония" -> context.getString(R.string.country_japan)
        "Корея Южная" -> context.getString(R.string.country_south_korea)
        "Китай" -> context.getString(R.string.country_china)
        "Индия" -> context.getString(R.string.country_india)
        "Канада" -> context.getString(R.string.country_canada)
        "Австралия" -> context.getString(R.string.country_australia)
        "Бразилия" -> context.getString(R.string.country_brazil)
        "Мексика" -> context.getString(R.string.country_mexico)
        "Аргентина" -> context.getString(R.string.country_argentina)
        "Турция" -> context.getString(R.string.country_turkey)
        "Польша" -> context.getString(R.string.country_poland)
        "Швеция" -> context.getString(R.string.country_sweden)
        "Норвегия" -> context.getString(R.string.country_norway)
        "Дания" -> context.getString(R.string.country_denmark)
        "Нидерланды" -> context.getString(R.string.country_netherlands)
        "Бельгия" -> context.getString(R.string.country_belgium)
        "Швейцария" -> context.getString(R.string.country_switzerland)
        "Австрия" -> context.getString(R.string.country_austria)
        else -> country
    }

}