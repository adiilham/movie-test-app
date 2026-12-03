package com.example.movietest.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.movietest.data.local.GenreDao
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
    private val dao: MovieDao,
    private val genreDao: GenreDao
) : MovieRepository {

    override fun getNowPlayingMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getNowPlayingMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            upsertNowPlayingMovies(movies)
            emit(Result.success(movies))
        } catch (e: Exception) {
            val localMovies = dao.getNowPlayingMovies().map { it.toDomain() }
            if (localMovies.isNotEmpty()) {
                emit(Result.success(localMovies))
            } else {
                emit(Result.failure(e))
            }
        }
    }

    override fun getPopularMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getPopularMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            upsertPopularMovies(movies)
            emit(Result.success(movies))
        } catch (e: Exception) {
            val localMovies = dao.getPopularMovies().map { it.toDomain() }
            if (localMovies.isNotEmpty()) {
                emit(Result.success(localMovies))
            } else {
                emit(Result.failure(e))
            }
        }
    }

    override fun getUpcomingMovies(): Flow<Result<List<Movie>>> = flow {
        try {
            val response = api.getUpcomingMovies()
            val movies = response.results.take(10).map { it.toDomain() }
            upsertUpcomingMovies(movies)
            emit(Result.success(movies))
        } catch (e: Exception) {
            val localMovies = dao.getUpcomingMovies().map { it.toDomain() }
            if (localMovies.isNotEmpty()) {
                emit(Result.success(localMovies))
            } else {
                emit(Result.failure(e))
            }
        }
    }

    override fun getMoviesByCategoryPaginated(category: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    try {
                        val response = when (category) {
                            "now_playing" -> api.getNowPlayingMovies(page)
                            "popular" -> api.getPopularMovies(page)
                            "upcoming" -> api.getUpcomingMovies(page)
                            else -> api.getPopularMovies(page)
                        }
                        val movies = response.results.map { it.toDomain() }
                        upsertMovies(movies, category)
                        movies
                    } catch (e: Exception) {
                        if (page == 1) {
                            val localEntities = when (category) {
                                "now_playing" -> dao.getNowPlayingMovies()
                                "popular" -> dao.getPopularMovies()
                                "upcoming" -> dao.getUpcomingMovies()
                                else -> dao.getAllMovies()
                            }
                            if (localEntities.isNotEmpty()) {
                                localEntities.map { it.toDomain() }
                            } else throw e
                        } else throw e
                    }
                }
            }
        ).flow
    }

    override fun getGenres(): Flow<Result<List<Genre>>> = flow {
        try {
            val response = api.getGenres()
            val genres = response.genres.map { it.toDomain() }
            genreDao.insertGenres(genres.map { it.toEntity() })
            emit(Result.success(genres))
        } catch (e: Exception) {
            val localGenres = genreDao.getAllGenres().map { it.toDomain() }
            if (localGenres.isNotEmpty()) {
                emit(Result.success(localGenres))
            } else {
                emit(Result.failure(e))
            }
        }
    }

    override fun discoverMoviesByGenre(genreId: Int): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    try {
                        val response = api.discoverMoviesByGenre(genreId, page)
                        val movies = response.results.map { it.toDomain() }
                        upsertMovies(movies)
                        movies
                    } catch (e: Exception) {
                        if (page == 1) {
                            val localEntities = dao.getMoviesByGenre(genreId.toString())
                            if (localEntities.isNotEmpty()) {
                                localEntities.map { it.toDomain() }
                            } else throw e
                        } else throw e
                    }
                }
            }
        ).flow
    }

    override fun searchMovies(query: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                MoviePagingSource { page ->
                    try {
                        val response = api.searchMovies(query, page)
                        val movies = response.results.map { it.toDomain() }
                        upsertMovies(movies)
                        movies
                    } catch (e: Exception) {
                        if (page == 1) {
                            val localEntities = dao.searchMovies(query)
                            if (localEntities.isNotEmpty()) {
                                localEntities.map { it.toDomain() }
                            } else throw e
                        } else throw e
                    }
                }
            }
        ).flow
    }

    override fun getMovieDetails(movieId: Int): Flow<Result<Movie>> = flow {
        try {
            val remoteMovie = api.getMovieDetails(movieId).toDomain()
            upsertMovie(remoteMovie)
            emit(Result.success(remoteMovie))
        } catch (e: Exception) {
            val localMovie = dao.getMovieById(movieId)
            if (localMovie != null) {
                emit(Result.success(localMovie.toDomain()))
            } else {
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

    private suspend fun upsertNowPlayingMovies(movies: List<Movie>) {
        val entities = movies.map { movie ->
            val existing = dao.getMovieById(movie.id)
            movie.toEntity(
                isNowPlaying = true,
                isPopular = existing?.isPopular ?: false,
                isUpcoming = existing?.isUpcoming ?: false
            )
        }
        dao.insertMovies(entities)
    }

    private suspend fun upsertPopularMovies(movies: List<Movie>) {
        val entities = movies.map { movie ->
            val existing = dao.getMovieById(movie.id)
            movie.toEntity(
                isNowPlaying = existing?.isNowPlaying ?: false,
                isPopular = true,
                isUpcoming = existing?.isUpcoming ?: false
            )
        }
        dao.insertMovies(entities)
    }

    private suspend fun upsertUpcomingMovies(movies: List<Movie>) {
        val entities = movies.map { movie ->
            val existing = dao.getMovieById(movie.id)
            movie.toEntity(
                isNowPlaying = existing?.isNowPlaying ?: false,
                isPopular = existing?.isPopular ?: false,
                isUpcoming = true
            )
        }
        dao.insertMovies(entities)
    }

    private suspend fun upsertMovies(movies: List<Movie>, category: String? = null) {
        val entities = movies.map { movie ->
            val existing = dao.getMovieById(movie.id)
            movie.toEntity(
                isNowPlaying = (category == "now_playing") || (existing?.isNowPlaying ?: false),
                isPopular = (category == "popular") || (existing?.isPopular ?: false),
                isUpcoming = (category == "upcoming") || (existing?.isUpcoming ?: false)
            )
        }
        dao.insertMovies(entities)
    }

    private suspend fun upsertMovie(movie: Movie) {
        val existing = dao.getMovieById(movie.id)
        val entity = movie.toEntity(
            isNowPlaying = existing?.isNowPlaying ?: false,
            isPopular = existing?.isPopular ?: false,
            isUpcoming = existing?.isUpcoming ?: false
        )
        dao.insertMovie(entity)
    }
}
