package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.ImagesResponse
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.SeasonsResponse
import com.example.mycinemapetproject.data.models.StaffByIdResponse
import com.example.mycinemapetproject.data.models.StaffMember
import com.example.mycinemapetproject.data.models.toMovieItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilmRepository @Inject constructor(
    private val api: KinopoiskUnofficialApi
) {

    suspend fun getFilmDetails(id: Int): FilmDetails = api.getFilmDetails(id = id)

    suspend fun getStaff(filmId: Int): List<StaffMember> = api.getStaff(filmId)

    suspend fun getImages(
        id: Int,
        type: String = "STILL",
        page: Int = 1
    ): ImagesResponse = api.getImages(id = id, type = type, page = page)

    suspend fun getSimilars(id: Int): List<MovieItem> =
        api.getSimilars(id).items.map { it.toMovieItem() }

    suspend fun getSeasons(id: Int): SeasonsResponse = api.getSeasons(id)
}