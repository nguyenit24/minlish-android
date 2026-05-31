package com.english.minlishapp.ui.deck

import com.english.minlishapp.data.model.Deck

/**
 * Trạng thái giao diện quản lý các Bộ từ vựng (Decks)
 */
data class DeckUiState(
    val isLoading: Boolean = false,
    val decks: List<Deck> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isImporting: Boolean = false,
    val isExporting: Boolean = false,
    val newlyCreatedDeckId: String? = null
)
