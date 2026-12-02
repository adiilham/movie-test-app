package com.example.movietest.domain.repository

import androidx.paging.PagingData
import com.example.movietest.domain.model.Genre
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.model.Review
import com.example.movietest.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getNowPlayingMovies(): Flow<Result<List<Movie>>>
    fun getPopularMovies(): Flow<Result<List<Movie>>>
    fun getUpcomingMovies(): Flow<Result<List<Movie>>>
    fun getMoviesByCategoryPaginated(category: String): Flow<PagingData<Movie>>

    fun getGenres(): Flow<Result<List<Genre>>>

    // We use Flow<PagingData<Movie>> to integrate with Paging 3 natively
    fun discoverMoviesByGenre(genreId: Int): Flow<PagingData<Movie>>

    fun searchMovies(query: String): Flow<PagingData<Movie>>

    // Some primary information might be fetched from local DB if cached
    fun getMovieDetails(movieId: Int): Flow<Result<Movie>>

    fun getMovieReviews(movieId: Int): Flow<PagingData<Review>>

    fun getMovieVideos(movieId: Int): Flow<Result<List<Video>>>
}