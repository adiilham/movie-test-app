package com.example.movietest.presentation.genres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movietest.domain.model.Genre
import com.example.movietest.domain.usecase.GetGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GenresUiState {
    object Loading : GenresUiState()
    data class Success(val genres: List<Genre>) : GenresUiState()
    data class Error(val message: String) : GenresUiState()
}

@HiltViewModel
class GenresViewModel @Inject constructor(
    private val getGenresUseCase: GetGenresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GenresUiState>(GenresUiState.Loading)
    val uiState: StateFlow<GenresUiState> = _uiState.asStateFlow()

    init {
        fetchGenres()
    }

    private fun fetchGenres() {
        viewModelScope.launch {
            _uiState.value = GenresUiState.Loading
            getGenresUseCase().collect { result ->
                result.fold(
                    onSuccess = { genres ->
                        _uiState.value = GenresUiState.Success(genres)
                    },
                    onFailure = { exception ->
                        _uiState.value = GenresUiState.Error(exception.message ?: "An unexpected error occurred")
                    }
                )
            }
        }
    }
}
