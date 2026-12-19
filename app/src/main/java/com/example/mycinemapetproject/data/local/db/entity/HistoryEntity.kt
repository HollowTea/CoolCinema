package com.example.mycinemapetproject.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val movieId: Int,
    val timestamp: Long = System.currentTimeMillis()
)
