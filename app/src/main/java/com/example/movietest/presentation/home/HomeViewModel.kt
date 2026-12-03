package com.example.movietest.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movietest.domain.model.Genre
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.usecase.GetNowPlayingMoviesUseCase
import com.example.movietest.domain.usecase.GetPopularMoviesUseCase
import com.example.movietest.domain.usecase.GetUpcomingMoviesUseCase
import com.example.movietest.domain.usecase.GetGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val nowPlayingMovies: List<Movie> = emptyList(),
    val popularMovies: List<Movie> = emptyList(),
    val upcomingMovies: List<Movie> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNowPlayingMoviesUseCase: GetNowPlayingMoviesUseCase,
    private val getPopularMoviesUseCase: GetPopularMoviesUseCase,
    private val getUpcomingMoviesUseCase: GetUpcomingMoviesUseCase,
    private val getGenresUseCase: GetGenresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    init {
        loadHomeData()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refresh() {
        fetchHomeData(isRefresh = true)
    }

    fun loadHomeData() {
        fetchHomeData(isRefresh = false)
    }

    private fun fetchHomeData(isRefresh: Boolean) {
        if (isRefresh) {
            _isRefreshing.value = true
        } else {
            _uiState.value = _uiState.value.copy(isLoading = true)
        }

        viewModelScope.launch {
            val job1 = launch {
                getGenresUseCase().collect { result ->
                    result.onSuccess { genres ->
                        _uiState.value = _uiState.value.copy(genres = genres)
                    }
                }
            }

            val job2 = launch {
                getNowPlayingMoviesUseCase().collect { result ->
                    result.onSuccess { movies ->
                        _uiState.value = _uiState.value.copy(nowPlayingMovies = movies, isLoading = false)
                    }.onFailure { e ->
                        _uiState.value = _uiState.value.copy(error = e.message, isLoading = false)
                    }
                }
            }

            val job3 = launch {
                getPopularMoviesUseCase().collect { result ->
                    result.onSuccess { movies ->
                        _uiState.value = _uiState.value.copy(popularMovies = movies, isLoading = false)
                    }.onFailure { e ->
                        _uiState.value = _uiState.value.copy(error = e.message, isLoading = false)
                    }
                }
            }

            val job4 = launch {
                getUpcomingMoviesUseCase().collect { result ->
                    result.onSuccess { movies ->
                        _uiState.value = _uiState.value.copy(upcomingMovies = movies, isLoading = false)
                    }.onFailure { e ->
                        _uiState.value = _uiState.value.copy(error = e.message, isLoading = false)
                    }
                }
            }

            joinAll(job1, job2, job3, job4)
            _isRefreshing.value = false
        }
    }
}
