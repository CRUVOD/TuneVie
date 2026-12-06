package com.example.tunevie.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tunevie.data.remote.GenreSummary
import com.example.tunevie.data.repository.MusicRepository
import kotlinx.coroutines.launch

class GenreViewModel (private val repository: MusicRepository) : ViewModel()
{
    var genres by mutableStateOf(
        emptyList<GenreSummary>()
    )
        private set

    init {
        viewModelScope.launch {
            repository.observeGenres()
                .collect {
                    genres = it
                }
        }
    }
}