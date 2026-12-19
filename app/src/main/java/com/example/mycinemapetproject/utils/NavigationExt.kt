package com.example.mycinemapetproject.utils

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.ImageItem
import com.example.mycinemapetproject.data.models.MovieItem


fun Fragment.openDetails(movie: MovieItem) {
    val args = Bundle().apply { putInt("id", movie.kinopoiskId) }

    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.fade_in)
        .setExitAnim(R.anim.fade_out)
        .setPopEnterAnim(R.anim.fade_in)
        .setPopExitAnim(R.anim.fade_out)
        .build()

    findNavController().navigate(R.id.detailsFragment, args, navOptions)
}
fun Fragment.openMoviesList(
    categoryType: String,
    title: String,
    genreId: Int = -1,
    countryId: Int = -1,
    staffId: Int = -1
) {
    val args = Bundle().apply {
        putString("categoryType", categoryType)
        putString("title", title)
        putInt("genreId", genreId)
        putInt("countryId", countryId)
        putInt("staffId", staffId)
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.slide_in_right)
        .setExitAnim(R.anim.slide_out_left)
        .setPopEnterAnim(R.anim.slide_in_left)
        .setPopExitAnim(R.anim.slide_out_right)
        .build()
    findNavController().navigate(R.id.moviesListFragment, args, navOptions)
}

fun Fragment.openStaffDetails(staffId: Int) {
    val args = Bundle().apply { putInt("staffId", staffId) }

    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.fade_in)
        .setExitAnim(R.anim.fade_out)
        .setPopEnterAnim(R.anim.fade_in)
        .setPopExitAnim(R.anim.fade_out)
        .build()

    findNavController().navigate(R.id.staffDetailsFragment, args, navOptions)
}

fun Fragment.openFilmography(staffId: Int, staffName: String) {
    val args = Bundle().apply {
        putInt("staffId", staffId)
        putString("staffName", staffName)
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.slide_in_right)
        .setExitAnim(R.anim.slide_out_left)
        .setPopEnterAnim(R.anim.slide_in_left)
        .setPopExitAnim(R.anim.slide_out_right)
        .build()
    findNavController().navigate(R.id.filmographyFragment, args, navOptions)
}

fun Fragment.openGallery(filmId: Int) {
    require(filmId > 0) { "filmId must be positive, got $filmId" }
    val args = Bundle().apply {
        putInt("filmId", filmId)
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.slide_in_right)
        .setExitAnim(R.anim.slide_out_left)
        .setPopEnterAnim(R.anim.slide_in_left)
        .setPopExitAnim(R.anim.slide_out_right)
        .build()
    findNavController().navigate(R.id.galleryFragment, args, navOptions)
}

fun Fragment.openImageViewer(urls: List<String>, startIndex: Int) {
    if (urls.isEmpty()) return
    val args = Bundle().apply {
        putStringArray("urls", urls.toTypedArray())
        putInt("startIndex", startIndex.coerceIn(0, urls.lastIndex))
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.fade_in)
        .setExitAnim(R.anim.fade_out)
        .setPopEnterAnim(R.anim.fade_in)
        .setPopExitAnim(R.anim.fade_out)
        .build()
    findNavController().navigate(R.id.imageViewerFragment, args, navOptions)
}

fun Fragment.openImageViewerAt(
    images: List<ImageItem>,
    targetUrl: String,
    limit: Int = 20
) {
    val urls = images.take(limit).mapNotNull { it.url }
    val idx = urls.indexOf(targetUrl)
    if (idx >= 0) openImageViewer(urls, idx)
}

fun Fragment.openStaffList(
    filmId: Int,
    filmTitle: String,
    type: String,
    isSeries: Boolean
) {
    require(filmId > 0) { "filmId must be positive, got $filmId" }
    val args = Bundle().apply {
        putInt("filmId", filmId)
        putString("filmTitle", filmTitle)
        putString("type", type)
        putBoolean("isSeries", isSeries)
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.slide_in_right)
        .setExitAnim(R.anim.slide_out_left)
        .setPopEnterAnim(R.anim.slide_in_left)
        .setPopExitAnim(R.anim.slide_out_right)
        .build()
    findNavController().navigate(R.id.staffListFragment, args, navOptions)
}

fun Fragment.openSeasons(filmId: Int, seriesTitle: String) {
    require(filmId > 0) { "filmId must be positive, got $filmId" }
    val args = Bundle().apply {
        putInt("filmId", filmId)
        putString("seriesTitle", seriesTitle)
    }
    val navOptions = NavOptions.Builder()
        .setEnterAnim(R.anim.slide_in_right)
        .setExitAnim(R.anim.slide_out_left)
        .setPopEnterAnim(R.anim.slide_in_left)
        .setPopExitAnim(R.anim.slide_out_right)
        .build()
    findNavController().navigate(R.id.seasonsFragment, args, navOptions)
}