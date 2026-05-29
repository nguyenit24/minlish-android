package com.english.minlishapp.ui.wordsystem

import com.english.minlishapp.data.model.SystemDeck
import com.english.minlishapp.data.model.SystemWord

data class WordSystemUiState(
    val isLoading: Boolean = false,
    val systemWords: List<SystemWord> = emptyList(),
    val selectedSystemDeck: SystemDeck? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null,
    val isActionLoading: Boolean = false
)
