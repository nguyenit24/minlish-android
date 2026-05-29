package com.english.minlishapp.ui.word

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.model.Word
import com.english.minlishapp.data.repository.DeckRepository
import com.english.minlishapp.data.repository.WordRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "MinLishWordViewModel"

class WordViewModel(
    private val wordRepository: WordRepository,
    private val deckRepository: DeckRepository,
    private val context: Context
) : ViewModel() {

    private val _wordUiState = MutableStateFlow(WordUiState())
    val wordUiState: StateFlow<WordUiState> = _wordUiState

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_minlish_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private fun getAuthToken(): String? {
        return sharedPrefs.getString("auth_jwt_token", null)
    }

    fun loadWords(deckId: String) {
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val currentDeck = deckRepository.getDecks(token).firstOrNull { it.id == deckId }
                val list = wordRepository.getWords(deckId, token)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = currentDeck,
                    words = list
                )
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải từ vựng", e)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể tải danh sách từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun addWord(
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String
    ) {
        if (word.isBlank() || meaning.isBlank()) {
            _wordUiState.value = _wordUiState.value.copy(errorMessage = "Từ vựng và ý nghĩa không được bỏ trống")
            return
        }
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                wordRepository.addWord(deckId, word, pronunciation, meaning, descriptionEn, example, collocation, relatedWords, note, token)
                val currentDeck = deckRepository.getDecks(token).firstOrNull { it.id == deckId }
                val list = wordRepository.getWords(deckId, token)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = currentDeck,
                    words = list,
                    successMessage = "Thêm từ vựng thành công!"
                )
                delay(1500)
                _wordUiState.value = _wordUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi thêm từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun updateWord(
        id: String,
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String
    ) {
        if (word.isBlank() || meaning.isBlank()) {
            _wordUiState.value = _wordUiState.value.copy(errorMessage = "Từ vựng và ý nghĩa không được bỏ trống")
            return
        }
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                wordRepository.updateWord(id, deckId, word, pronunciation, meaning, descriptionEn, example, collocation, relatedWords, note, token)
                val currentDeck = deckRepository.getDecks(token).firstOrNull { it.id == deckId }
                val list = wordRepository.getWords(deckId, token)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = currentDeck,
                    words = list,
                    successMessage = "Cập nhật từ vựng thành công!"
                )
                delay(1500)
                _wordUiState.value = _wordUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi cập nhật từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun deleteWord(id: String, deckId: String) {
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                wordRepository.deleteWord(id, deckId, token)
                val currentDeck = deckRepository.getDecks(token).firstOrNull { it.id == deckId }
                val list = wordRepository.getWords(deckId, token)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = currentDeck,
                    words = list,
                    successMessage = "Đã xóa từ vựng"
                )
                delay(1500)
                _wordUiState.value = _wordUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi xóa từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun reviewWord(deckId: String, wordId: String, quality: Int, onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val token = getAuthToken()
                val updatedWord = wordRepository.reviewWord(deckId, wordId, quality, token)
                if (updatedWord != null) {
                    val currentWords = _wordUiState.value.words.toMutableList()
                    val index = currentWords.indexOfFirst { it.id == wordId }
                    if (index != -1) {
                        currentWords[index] = updatedWord
                        _wordUiState.value = _wordUiState.value.copy(words = currentWords)
                    }
                }
                onComplete()
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi khi review từ vựng", e)
                _wordUiState.value = _wordUiState.value.copy(
                    errorMessage = "Lỗi khi cập nhật tiến độ học: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearWordMessages() {
        _wordUiState.value = _wordUiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun loadTodayPlan() {
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val plan = wordRepository.getTodayWords(token)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    todayPlan = plan
                )
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải bài học hôm nay", e)
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi tải bài học hôm nay: ${e.localizedMessage}"
                )
            }
        }
    }
}
