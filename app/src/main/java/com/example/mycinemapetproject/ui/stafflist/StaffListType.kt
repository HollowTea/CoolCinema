package com.example.mycinemapetproject.ui.stafflist

enum class StaffListType(val apiValue: String) {
    ACTORS("ACTORS"),
    CREW("CREW");

    companion object {
        fun from(value: String?): StaffListType =
            entries.firstOrNull { it.apiValue == value } ?: ACTORS
    }
}