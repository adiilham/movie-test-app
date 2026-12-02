package com.example.movietest.domain.usecase

import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieDetailsUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(movieId: Int): Flow<Result<Movie>> {
        return repository.getMovieDetails(movieId)
    }
}