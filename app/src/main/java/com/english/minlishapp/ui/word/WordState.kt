package com.english.minlishapp.ui.word

import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.data.model.Word

/**
 * Trạng thái giao diện quản lý danh sách Từ vựng trong một bộ (Words)
 */
data class WordUiState(
    val isLoading: Boolean = false,
    val currentDeck: Deck? = null,
    val words: List<Word> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val todayPlan: com.english.minlishapp.data.network.DailyPlanResponse? = null
)
