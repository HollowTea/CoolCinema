package com.example.mycinemapetproject.utils

import java.time.LocalDate
import java.time.Month

object DateHelper {
    fun getCurrentYear(): Int = LocalDate.now().year

    fun getCurrentMonthString(): String {
        return Month.of(LocalDate.now().monthValue).name
    }

    fun getNextMonth(): Int = LocalDate.now().plusMonths(1).monthValue
}