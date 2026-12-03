package com.example.movietest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
@JvmSuppressWildcards
interface MovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<MovieEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity): Long

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovieById(id: Int): MovieEntity?

    @Query("SELECT * FROM movies WHERE isNowPlaying = 1")
    suspend fun getNowPlayingMovies(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE isPopular = 1")
    suspend fun getPopularMovies(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE isUpcoming = 1")
    suspend fun getUpcomingMovies(): List<MovieEntity>

    @Query("SELECT * FROM movies")
    suspend fun getAllMovies(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE genreIds LIKE '%' || :genreId || '%'")
    suspend fun getMoviesByGenre(genreId: String): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE title LIKE '%' || :query || '%'")
    suspend fun searchMovies(query: String): List<MovieEntity>

    @Query("DELETE FROM movies")
    suspend fun clearMovies(): Int
}
