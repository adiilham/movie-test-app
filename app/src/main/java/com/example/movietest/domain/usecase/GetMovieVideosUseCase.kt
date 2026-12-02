package com.example.movietest.domain.usecase

import com.example.movietest.domain.model.Video
import com.example.movietest.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieVideosUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(movieId: Int): Flow<Result<List<Video>>> {
        return repository.getMovieVideos(movieId)
    }
}