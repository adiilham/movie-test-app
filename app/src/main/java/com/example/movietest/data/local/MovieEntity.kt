package com.example.movietest.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.movietest.domain.model.Movie

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val voteAverage: Double,
    val releaseDate: String,
    val genreIds: String, // Stored as comma-separated String
    val isNowPlaying: Boolean = false,
    val isPopular: Boolean = false,
    val isUpcoming: Boolean = false
) {
    fun toDomain(): Movie = Movie(
        id = id,
        title = title,
        overview = overview,
        posterPath = posterPath,
        backdropPath = backdropPath,
        voteAverage = voteAverage,
        releaseDate = releaseDate,
        genreIds = if (genreIds.isBlank()) emptyList() else genreIds.split(",").mapNotNull { it.toIntOrNull() }
    )
}

fun Movie.toEntity(
    isNowPlaying: Boolean = false,
    isPopular: Boolean = false,
    isUpcoming: Boolean = false
): MovieEntity = MovieEntity(
    id = id,
    title = title,
    overview = overview,
    posterPath = posterPath,
    backdropPath = backdropPath,
    voteAverage = voteAverage,
    releaseDate = releaseDate,
    genreIds = genreIds.joinToString(","),
    isNowPlaying = isNowPlaying,
    isPopular = isPopular,
    isUpcoming = isUpcoming
)
