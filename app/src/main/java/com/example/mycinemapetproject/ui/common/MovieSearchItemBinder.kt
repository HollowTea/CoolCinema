package com.example.mycinemapetproject.ui.common

import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.databinding.ItemMovieSearchBinding
import java.util.Locale

fun ItemMovieSearchBinding.bindMovie(movie: MovieItem) {
    val context = root.context

    movieName.text = movie.nameRu?.takeIf { it.isNotBlank() }
        ?: movie.nameOriginal?.takeIf { it.isNotBlank() }
                ?: movie.nameEn?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.staff_without_name)

    val rating = movie.ratingKinopoisk
    movieRating.isVisible = true
    movieRating.text = if (rating != null && rating > 0.0) {
        String.format(Locale.US, "%.1f", rating)
    } else {
        context.getString(R.string.rating_not_available)
    }

    val parts = mutableListOf<String>()
    movie.year?.let { parts.add(it.toString()) }
    movie.genres.firstOrNull()?.genre?.let { parts.add(it) }
    movieYearGenre.text = parts.joinToString(", ")

    Glide.with(context)
        .load(movie.posterUrlPreview)
        .placeholder(R.drawable.ic_poster_placeholder)
        .error(R.drawable.ic_poster_placeholder)
        .fallback(R.drawable.ic_poster_placeholder)
        .into(moviePoster)

    watchedOverlay.isVisible = movie.isWatched
}