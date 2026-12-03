package com.example.movietest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
@JvmSuppressWildcards
interface GenreDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenres(genres: List<GenreEntity>): List<Long>

    @Query("SELECT * FROM genres")
    suspend fun getAllGenres(): List<GenreEntity>
}
