package com.english.minlishapp.ui.wordsystem

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.repository.SystemDeckRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "MinLishWordSysVM"

class WordSystemViewModel(
    private val repository: SystemDeckRepository,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(WordSystemUiState())
    val uiState: StateFlow<WordSystemUiState> = _uiState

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

    fun loadSystemDeckWords(systemDeckId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, systemWords = emptyList())
            try {
                val token = getAuthToken()
                val selectedDeck = repository.getSystemDecks(token).find { it.id == systemDeckId }
                val words = repository.getSystemDeckWords(systemDeckId, token)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedSystemDeck = selectedDeck,
                    systemWords = words
                )
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải chi tiết bộ từ vựng hệ thống", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể tải chi tiết bộ từ vựng hệ thống: ${e.localizedMessage}"
                )
            }
        }
    }

    fun cloneSystemDeck(systemDeckId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isActionLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val response = repository.cloneSystemDeck(systemDeckId, token)
                _uiState.value = _uiState.value.copy(
                    isActionLoading = false,
                    successMessage = response.message
                )
                onSuccess()
                delay(1500)
                _uiState.value = _uiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi sao chép bộ từ vựng hệ thống", e)
                _uiState.value = _uiState.value.copy(
                    isActionLoading = false,
                    errorMessage = "Lỗi khi sao chép bộ từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun cloneSystemWords(targetDeckId: String, systemWordIds: List<String>, onSuccess: () -> Unit) {
        if (systemWordIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Hãy chọn ít nhất một từ vựng để nhập")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isActionLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val response = repository.cloneSystemWords(targetDeckId, systemWordIds, token)
                _uiState.value = _uiState.value.copy(
                    isActionLoading = false,
                    successMessage = response.message
                )
                onSuccess()
                delay(1500)
                _uiState.value = _uiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi nhập các từ vựng hệ thống đã chọn", e)
                _uiState.value = _uiState.value.copy(
                    isActionLoading = false,
                    errorMessage = "Lỗi khi nhập các từ đã chọn: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
