package com.example.mycinemapetproject.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.mycinemapetproject.data.local.db.entity.CollectionEntity
import com.example.mycinemapetproject.data.local.db.entity.HistoryEntity
import com.example.mycinemapetproject.data.local.db.entity.MovieCollectionCrossRef
import com.example.mycinemapetproject.data.local.db.entity.MovieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    // Коллекции
    @Query("SELECT * FROM collections")
    fun getAllCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections WHERE type = :type LIMIT 1")
    suspend fun getCollectionByType(type: String): CollectionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Query("DELETE FROM collections WHERE id = :id AND isDefault = 0")
    suspend fun deleteCustomCollection(id: Long)

    @Query("""
    SELECT EXISTS(
        SELECT 1 FROM movie_collection_cross_ref 
        WHERE movieId = :movieId AND collectionId = :collectionId
    )
""")
    suspend fun isMovieInCollectionOnce(movieId: Int, collectionId: Long): Boolean

    // Фильмы
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity)

    @Query("SELECT * FROM movies WHERE kinopoiskId = :id")
    suspend fun getMovieById(id: Int): MovieEntity?

    // Связи
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addMovieToCollection(crossRef: MovieCollectionCrossRef)

    @Query("DELETE FROM movie_collection_cross_ref WHERE movieId = :movieId AND collectionId = :collectionId")
    suspend fun removeMovieFromCollection(movieId: Int, collectionId: Long)

    @Query(
        """
        SELECT movies.* FROM movies 
        INNER JOIN movie_collection_cross_ref ON movies.kinopoiskId = movie_collection_cross_ref.movieId 
        WHERE movie_collection_cross_ref.collectionId = :collectionId
        ORDER BY movies.kinopoiskId DESC
    """
    )
    fun getMoviesInCollection(collectionId: Long): Flow<List<MovieEntity>>

    // Проверить, есть ли фильм в коллекции
    @Query("SELECT EXISTS(SELECT 1 FROM movie_collection_cross_ref WHERE movieId = :movieId AND collectionId = :collectionId)")
    fun isMovieInCollection(movieId: Int, collectionId: Long): Flow<Boolean>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM movie_collection_cross_ref mcr 
            INNER JOIN collections c ON mcr.collectionId = c.id 
            WHERE mcr.movieId = :movieId AND c.type = 'WATCHED'
        )
    """)
    fun isMovieWatched(movieId: Int): Flow<Boolean>

    // Получить ID всех просмотренных (для поиска)
    @Query("""
        SELECT mcr.movieId FROM movie_collection_cross_ref mcr 
        INNER JOIN collections c ON mcr.collectionId = c.id 
        WHERE c.type = 'WATCHED'
    """)
    suspend fun getWatchedMovieIds(): List<Int>

    // История
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Query("""
    DELETE FROM history 
    WHERE movieId NOT IN (
        SELECT movieId FROM history ORDER BY timestamp DESC LIMIT 500
    )
""")
    suspend fun trimHistory()

    @Query("""
        SELECT movies.* FROM movies 
        INNER JOIN history ON movies.kinopoiskId = history.movieId 
        ORDER BY history.timestamp DESC
    """)
    fun getHistory(): Flow<List<MovieEntity>>

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    @Query("""
    DELETE FROM movie_collection_cross_ref 
    WHERE collectionId IN (SELECT id FROM collections WHERE type = 'WATCHED')
""")
    suspend fun clearWatchedCollection()

    @Query("""
    SELECT movies.* FROM movies 
    INNER JOIN movie_collection_cross_ref ON movies.kinopoiskId = movie_collection_cross_ref.movieId 
    INNER JOIN collections ON movie_collection_cross_ref.collectionId = collections.id 
    WHERE collections.type = :type
    ORDER BY movies.kinopoiskId DESC
""")
    fun getMoviesInCollectionByType(type: String): Flow<List<MovieEntity>>

    data class CollectionCount(
        val collectionId: Long,
        val count: Int
    )

    @Query("""
    SELECT collectionId, COUNT(*) as count 
    FROM movie_collection_cross_ref 
    GROUP BY collectionId
""")
    fun getCollectionCounts(): Flow<List<CollectionCount>>

    @Query("""
    SELECT mcr.movieId FROM movie_collection_cross_ref mcr 
    INNER JOIN collections c ON mcr.collectionId = c.id 
    WHERE c.type = 'WATCHED'
""")
    fun getWatchedMovieIdsFlow(): Flow<List<Int>>

    @Transaction
    suspend fun toggleMovieInCollectionTx(movie: MovieEntity, collectionId: Long): Boolean {
        val isIn = isMovieInCollectionOnce(movie.kinopoiskId, collectionId)
        return if (isIn) {
            removeMovieFromCollection(movie.kinopoiskId, collectionId)
            false
        } else {
            insertMovie(movie)
            addMovieToCollection(MovieCollectionCrossRef(movie.kinopoiskId, collectionId))
            true
        }
    }

    @Transaction
    suspend fun addMovieToCollectionTx(movie: MovieEntity, collectionId: Long) {
        insertMovie(movie)
        addMovieToCollection(MovieCollectionCrossRef(movie.kinopoiskId, collectionId))
    }
}