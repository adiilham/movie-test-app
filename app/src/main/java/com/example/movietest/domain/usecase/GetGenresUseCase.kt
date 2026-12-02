package com.example.movietest.domain.usecase

import com.example.movietest.domain.model.Genre
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetGenresUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(): Flow<Result<List<Genre>>> {
        return repository.getGenres()
    }
}