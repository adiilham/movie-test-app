package com.example.movietest.domain.usecase

import androidx.paging.PagingData
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DiscoverMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(genreId: Int): Flow<PagingData<Movie>> {
        return repository.discoverMoviesByGenre(genreId)
    }
}