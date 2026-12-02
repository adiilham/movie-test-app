package com.example.movietest.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.movietest.domain.model.Movie
import com.example.movietest.domain.usecase.DiscoverMoviesUseCase
import com.example.movietest.domain.usecase.GetGenresUseCase
import com.example.movietest.domain.usecase.GetMoviesByCategoryUseCase
import com.example.movietest.domain.usecase.SearchMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class MovieListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val discoverMoviesUseCase: DiscoverMoviesUseCase,
    private val searchMoviesUseCase: SearchMoviesUseCase,
    private val getMoviesByCategoryUseCase: GetMoviesByCategoryUseCase,
    private val getGenresUseCase: GetGenresUseCase
) : ViewModel() {

    private val listType: String = savedStateHandle["listType"] ?: "genre"
    private val listParam: String = savedStateHandle["listParam"] ?: ""

    private val _searchQuery = MutableStateFlow(if (listType == "search") listParam else "")
    val searchQuery = _searchQuery.asStateFlow()
    
    private val _pageTitle = MutableStateFlow("Movies")
    val pageTitle = _pageTitle.asStateFlow()

    init {
        when (listType) {
            "search" -> _pageTitle.value = "Search: $listParam"
            "category" -> _pageTitle.value = when (listParam) {
                "now_playing" -> "Now Playing Movies"
                "popular" -> "Popular Movies"
                "upcoming" -> "Upcoming Movies"
                else -> "Movies"
            }
            "genre" -> {
                val genreIdInt = listParam.toIntOrNull() ?: 0
                viewModelScope.launch {
                    getGenresUseCase().collect { result ->
                        result.onSuccess { genres ->
                            val genreName = genres.find { it.id == genreIdInt }?.name
                            _pageTitle.value = if (genreName != null) "$genreName Movies" else "Genre Movies"
                        }
                    }
                }
            }
        }
    }

    val movies: Flow<PagingData<Movie>> = _searchQuery
        .debounce(500L)
        .flatMapLatest { query ->
            if (query.isNotBlank()) {
                searchMoviesUseCase(query)
            } else {
                when (listType) {
                    "genre" -> discoverMoviesUseCase(listParam.toIntOrNull() ?: 0)
                    "category" -> getMoviesByCategoryUseCase(listParam)
                    else -> emptyFlow()
                }
            }
        }
        .cachedIn(viewModelScope)

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
