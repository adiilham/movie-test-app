package com.example.movietest.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.movietest.data.local.MovieDao
import com.example.movietest.data.local.toEntity
import com.example.movietest.data.remote.TmdbApi
import com.example.movietest.domain.model.Genre
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.model.Review
import com.example.movietest.domain.model.Video
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MovieRepositoryImpl(
    private val api: TmdbApi,
    private val dao: MovieDao
) : MovieRepository {

    override fun getNowPlayingMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getNowPlayingMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            emit(Result.success(movies))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getPopularMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getPopularMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            emit(Result.success(movies))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getUpcomingMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getUpcomingMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            emit(Result.success(movies))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun getMoviesByCategoryPaginated(category: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    val response = when (category) {
                        "now_playing" -> api.getNowPlayingMovies(page)
                        "popular" -> api.getPopularMovies(page)
                        "upcoming" -> api.getUpcomingMovies(page)
                        else -> api.getPopularMovies(page)
                    }
                    val movies = response.results.map { it.toDomain() }
                    dao.insertMovies(movies.map { it.toEntity() })
                    movies
                }
            }
        ).flow
    }

    override fun getGenres(): Flow<Result<List<Genre>>> = flow {
        try {
            val response = api.getGenres()
            val genres = response.genres.map { it.toDomain() }
            emit(Result.success(genres))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    override fun discoverMoviesByGenre(genreId: Int): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    val response = api.discoverMoviesByGenre(genreId, page)
                    val movies = response.results.map { it.toDomain() }
                    dao.insertMovies(movies.map { it.toEntity() })
                    movies
                }
            }
        ).flow
    }

    override fun searchMovies(query: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    val response = api.searchMovies(query, page)
                    val movies = response.results.map { it.toDomain() }
                    dao.insertMovies(movies.map { it.toEntity() })
                    movies
                }
            }
        ).flow
    }

    override fun getMovieDetails(movieId: Int): Flow<Result<Movie>> = flow {
        try {
            val localMovie = dao.getMovieById(movieId)
            if (localMovie != null) {
                emit(Result.success(localMovie.toDomain()))
            }

            val remoteMovie = api.getMovieDetails(movieId).toDomain()
            dao.insertMovie(remoteMovie.toEntity())
            emit(Result.success(remoteMovie))
        } catch (e: Exception) {
            val localMovie = dao.getMovieById(movieId)
            if (localMovie == null) {
                emit(Result.failure(e))
            }
        }
    }

    override fun getMovieReviews(movieId: Int): Flow<PagingData<Review>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                ReviewPagingSource { page ->
                    val response = api.getMovieReviews(movieId, page)
                    response.results.map { it.toDomain() }
                }
            }
        ).flow
    }

    override fun getMovieVideos(movieId: Int): Flow<Result<List<Video>>> = flow {
        try {
            val response = api.getMovieVideos(movieId)
            val data = response.results.filter { it.type == "Trailer" }.take(1)
            val videos = data.map { it.toDomain() }
            emit(Result.success(videos))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}
