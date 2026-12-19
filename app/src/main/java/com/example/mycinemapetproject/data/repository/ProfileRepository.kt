package com.example.mycinemapetproject.data.repository

import com.example.mycinemapetproject.data.local.db.dao.ProfileDao
import com.example.mycinemapetproject.data.local.db.entity.*
import com.example.mycinemapetproject.data.models.MovieItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val dao: ProfileDao
) {

    val watchedMovies: Flow<List<MovieItem>> =
        dao.getMoviesInCollectionByType("WATCHED").map { list -> list.map { it.toMovieItem() } }
    // Коллекции
    val allCollections = dao.getAllCollections()

    fun getMoviesInCollection(collectionId: Long): Flow<List<MovieItem>> =
        dao.getMoviesInCollection(collectionId).map { list -> list.map { it.toMovieItem() } }

    suspend fun createCollection(name: String): Long {
        return dao.insertCollection(CollectionEntity(name = name, isDefault = false, type = "CUSTOM"))
    }

    suspend fun deleteCollection(id: Long) {
        dao.deleteCustomCollection(id)
    }

    // Добавление/удаление фильма
    suspend fun toggleMovieInCollection(movie: MovieItem, collectionId: Long): Boolean =
        dao.toggleMovieInCollectionTx(movie.toEntity(), collectionId)

    suspend fun addMovieToCollection(movie: MovieItem, collectionId: Long) {
        dao.addMovieToCollectionTx(movie.toEntity(), collectionId)
    }

    suspend fun removeMovieFromCollection(movieId: Int, collectionId: Long) {
        dao.removeMovieFromCollection(movieId, collectionId)
    }

    fun isMovieInCollection(movieId: Int, collectionId: Long): Flow<Boolean> =
        dao.isMovieInCollection(movieId, collectionId)

    // Просмотренные
    fun isMovieWatched(movieId: Int): Flow<Boolean> = dao.isMovieWatched(movieId)
    suspend fun getWatchedIds(): List<Int> = dao.getWatchedMovieIds()

    // История
    fun getHistory(): Flow<List<MovieItem>> = dao.getHistory().map { list -> list.map { it.toMovieItem() } }

    suspend fun addToHistory(movie: MovieItem) {
        dao.insertMovie(movie.toEntity())
        dao.insertHistory(HistoryEntity(movie.kinopoiskId))
        dao.trimHistory()
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }

    suspend fun clearWatched() {
        dao.clearWatchedCollection()
    }

    val collectionCounts: Flow<Map<Long, Int>> =
        dao.getCollectionCounts().map { list ->
            list.associate { it.collectionId to it.count }
        }

    val watchedIdsFlow: Flow<Set<Int>> =
        dao.getWatchedMovieIdsFlow().map { it.toSet() }
}