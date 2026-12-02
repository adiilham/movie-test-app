package com.example.movietest.domain.usecase

import androidx.paging.PagingData
import com.example.movietest.domain.model.Review
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieReviewsUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(movieId: Int): Flow<PagingData<Review>> {
        return repository.getMovieReviews(movieId)
    }
}