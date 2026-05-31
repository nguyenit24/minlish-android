package com.english.minlishapp.ui.word

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.repository.DeckRepository
import com.english.minlishapp.data.repository.WordRepository
import com.english.minlishapp.util.extractBackendMessage
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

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

    private fun parseBackendMessage(raw: String?, fallback: String): String {
        return extractBackendMessage(raw, fallback)
    }

    fun loadWords(deckId: String) {
        viewModelScope.launch {
            _wordUiState.value = _wordUiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val decksRes: retrofit2.Response<List<com.english.minlishapp.data.model.Deck>> =
                    deckRepository.getDecks(token)
                if (!decksRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            decksRes.errorBody()?.string(),
                            "Không thể tải danh sách bộ từ vựng"
                        )
                    )
                    return@launch
                }

                val wordsRes: retrofit2.Response<List<com.english.minlishapp.data.model.Word>> =
                    wordRepository.getWords(deckId, token)
                if (!wordsRes.isSuccessful) {
                    val message = parseBackendMessage(
                        wordsRes.errorBody()?.string(),
                        "Không thể tải danh sách từ vựng"
                    )
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                    return@launch
                }

                val decks = decksRes.body() ?: emptyList()
                val currentDeck = decks.firstOrNull { it.id == deckId }
                val list = wordsRes.body() ?: emptyList()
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
                val addRes = wordRepository.addWord(deckId, word, pronunciation, meaning, descriptionEn, example, collocation, relatedWords, note, token)
                if (!addRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            addRes.errorBody()?.string(),
                            "Không thể thêm từ mới"
                        )
                    )
                    return@launch
                }

                val decksRes: retrofit2.Response<List<com.english.minlishapp.data.model.Deck>> =
                    deckRepository.getDecks(token)
                val wordsRes: retrofit2.Response<List<com.english.minlishapp.data.model.Word>> =
                    wordRepository.getWords(deckId, token)
                if (!decksRes.isSuccessful || !wordsRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            (if (!decksRes.isSuccessful) decksRes.errorBody() else wordsRes.errorBody())?.string(),
                            "Không thể tải lại dữ liệu"
                        )
                    )
                    return@launch
                }

                val decks = decksRes.body() ?: emptyList()
                val words = wordsRes.body() ?: emptyList()
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = decks.firstOrNull { it.id == deckId },
                    words = words,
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
                val updateRes = wordRepository.updateWord(id, deckId, word, pronunciation, meaning, descriptionEn, example, collocation, relatedWords, note, token)
                if (!updateRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            updateRes.errorBody()?.string(),
                            "Không thể cập nhật từ vựng"
                        )
                    )
                    return@launch
                }

                val decksRes: retrofit2.Response<List<com.english.minlishapp.data.model.Deck>> =
                    deckRepository.getDecks(token)
                val wordsRes: retrofit2.Response<List<com.english.minlishapp.data.model.Word>> =
                    wordRepository.getWords(deckId, token)
                if (!decksRes.isSuccessful || !wordsRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            (if (!decksRes.isSuccessful) decksRes.errorBody() else wordsRes.errorBody())?.string(),
                            "Không thể tải lại dữ liệu"
                        )
                    )
                    return@launch
                }

                val decks = decksRes.body() ?: emptyList()
                val words = wordsRes.body() ?: emptyList()
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = decks.firstOrNull { it.id == deckId },
                    words = words,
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
                val deleteRes = wordRepository.deleteWord(id, deckId, token)
                if (!deleteRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            deleteRes.errorBody()?.string(),
                            "Không thể xóa từ vựng"
                        )
                    )
                    return@launch
                }

                val decksRes: retrofit2.Response<List<com.english.minlishapp.data.model.Deck>> =
                    deckRepository.getDecks(token)
                val wordsRes: retrofit2.Response<List<com.english.minlishapp.data.model.Word>> =
                    wordRepository.getWords(deckId, token)
                if (!decksRes.isSuccessful || !wordsRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            (if (!decksRes.isSuccessful) decksRes.errorBody() else wordsRes.errorBody())?.string(),
                            "Không thể tải lại dữ liệu"
                        )
                    )
                    return@launch
                }

                val decks = decksRes.body() ?: emptyList()
                val words = wordsRes.body() ?: emptyList()
                _wordUiState.value = _wordUiState.value.copy(
                    isLoading = false,
                    currentDeck = decks.firstOrNull { it.id == deckId },
                    words = words,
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
                val reviewRes = wordRepository.reviewWord(deckId, wordId, quality, token)
                if (reviewRes.isSuccessful) {
                    val updatedWord = reviewRes.body()
                    val currentWords = _wordUiState.value.words.toMutableList()
                    if (updatedWord != null) {
                        val index = currentWords.indexOfFirst { it.id == wordId }
                        if (index != -1) {
                            currentWords[index] = updatedWord
                            _wordUiState.value = _wordUiState.value.copy(words = currentWords)
                        }
                    }
                } else {
                    _wordUiState.value = _wordUiState.value.copy(
                        errorMessage = parseBackendMessage(
                            reviewRes.errorBody()?.string(),
                            "Không thể cập nhật tiến độ học"
                        )
                    )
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
                val planRes = wordRepository.getTodayWords(token)
                if (planRes.isSuccessful) {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        todayPlan = planRes.body()
                    )
                } else {
                    _wordUiState.value = _wordUiState.value.copy(
                        isLoading = false,
                        errorMessage = parseBackendMessage(
                            planRes.errorBody()?.string(),
                            "Không thể tải bài học hôm nay"
                        )
                    )
                }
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
