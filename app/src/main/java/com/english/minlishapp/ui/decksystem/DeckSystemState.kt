package com.english.minlishapp.ui.decksystem

import com.english.minlishapp.data.model.SystemDeck

data class DeckSystemUiState(
    val isLoading: Boolean = false,
    val systemDecks: List<SystemDeck> = emptyList(),
    val errorMessage: String? = null
)
