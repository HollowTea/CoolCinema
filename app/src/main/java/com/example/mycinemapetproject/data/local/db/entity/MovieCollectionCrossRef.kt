package com.example.mycinemapetproject.data.local.db.entity

import androidx.room.Entity

@Entity(tableName = "movie_collection_cross_ref", primaryKeys = ["movieId", "collectionId"])
data class MovieCollectionCrossRef(
    val movieId: Int,
    val collectionId: Long
)