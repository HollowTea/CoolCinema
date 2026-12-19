package com.example.mycinemapetproject.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class CollectionEntity(
@PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isDefault: Boolean = false, // true для "Любимые" и "Хочу посмотреть" (нельзя удалить)
    val type: String = "CUSTOM" // для "FAVORITES", "WATCH_LATER", "CUSTOM"
)