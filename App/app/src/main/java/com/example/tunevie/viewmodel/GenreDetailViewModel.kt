package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.repository.MusicRepository
import com.example.tunevie.ui.components.states.GenreDetailUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GenreDetailViewModel(private val repository: MusicRepository) : ViewModel()
{
    var uiState by mutableStateOf(
        GenreDetailUiState(
            genreName = "",
            songs = emptyList()
        )
    )
        private set

    private var currentJob: Job? = null

    fun loadGenre(genre: String)
    {
        uiState = uiState.copy(genreName = genre)
        currentJob?.cancel()
        currentJob =
            viewModelScope.launch {
                repository
                    .songsForGenre(genre)
                    .collect{
                        uiState = uiState.copy(songs = it)
                    }
            }
    }
}
