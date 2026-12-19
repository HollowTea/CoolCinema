package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.data.api.KinopoiskUnofficialApi
import com.example.mycinemapetproject.data.models.StaffByIdResponse
import com.example.mycinemapetproject.data.models.StaffFilmResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaffRepository @Inject constructor(
    private val api: KinopoiskUnofficialApi
) {
    suspend fun getStaffDetails(staffId: Int): StaffByIdResponse =
        api.getStaffDetails(id = staffId)

    suspend fun getStaffFilms(staffId: Int): List<StaffFilmResponse> =
        api.getStaffDetails(id = staffId).films
}