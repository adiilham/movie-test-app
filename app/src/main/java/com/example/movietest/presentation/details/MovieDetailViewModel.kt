package com.example.movietest.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.model.Review
import com.example.movietest.domain.model.Video
import com.example.movietest.domain.usecase.GetMovieDetailsUseCase
import com.example.movietest.domain.usecase.GetMovieReviewsUseCase
import com.example.movietest.domain.usecase.GetMovieVideosUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class MovieDetailUiState {
    object Loading : MovieDetailUiState()
    data class Success(val movie: Movie) : MovieDetailUiState()
    data class Error(val message: String) : MovieDetailUiState()
}

sealed class MovieVideosUiState {
    object Loading : MovieVideosUiState()
    data class Success(val videos: List<Video>) : MovieVideosUiState()
    data class Error(val message: String) : MovieVideosUiState()
}

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val getMovieVideosUseCase: GetMovieVideosUseCase,
    getMovieReviewsUseCase: GetMovieReviewsUseCase
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    private val _detailUiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val detailUiState: StateFlow<MovieDetailUiState> = _detailUiState.asStateFlow()

    private val _videosUiState = MutableStateFlow<MovieVideosUiState>(MovieVideosUiState.Loading)
    val videosUiState: StateFlow<MovieVideosUiState> = _videosUiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val reviews: Flow<PagingData<Review>> = getMovieReviewsUseCase(movieId)
        .cachedIn(viewModelScope)

    init {
        fetchMovieDetails()
        fetchMovieVideos()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val job1 = launch { fetchMovieDetails(isRefresh = true) }
            val job2 = launch { fetchMovieVideos(isRefresh = true) }
            joinAll(job1, job2)
            _isRefreshing.value = false
        }
    }

    private fun fetchMovieDetails() {
        viewModelScope.launch {
            fetchMovieDetails(isRefresh = false)
        }
    }

    private suspend fun fetchMovieDetails(isRefresh: Boolean) {
        if (!isRefresh) {
            _detailUiState.value = MovieDetailUiState.Loading
        }
        getMovieDetailsUseCase(movieId).collect { result ->
            result.fold(
                onSuccess = { movie ->
                    _detailUiState.value = MovieDetailUiState.Success(movie)
                },
                onFailure = { exception ->
                    _detailUiState.value = MovieDetailUiState.Error(exception.message ?: "Failed to load movie details")
                }
            )
        }
    }

    private fun fetchMovieVideos() {
        viewModelScope.launch {
            fetchMovieVideos(isRefresh = false)
        }
    }

    private suspend fun fetchMovieVideos(isRefresh: Boolean) {
        if (!isRefresh) {
            _videosUiState.value = MovieVideosUiState.Loading
        }
        getMovieVideosUseCase(movieId).collect { result ->
            result.fold(
                onSuccess = { videos ->
                    _videosUiState.value = MovieVideosUiState.Success(videos)
                },
                onFailure = { exception ->
                    _videosUiState.value = MovieVideosUiState.Error(exception.message ?: "Failed to load videos")
                }
            )
        }
    }
}
