package com.english.minlishapp.ui.decksystem

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.repository.SystemDeckRepository
import com.english.minlishapp.util.extractBackendMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "MinLishDeckSysVM"

class DeckSystemViewModel(
    private val repository: SystemDeckRepository,
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckSystemUiState())
    val uiState: StateFlow<DeckSystemUiState> = _uiState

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

    fun loadSystemDecks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val response = repository.getSystemDecks(token)
                if (response.isSuccessful) {
                    val list = response.body().orEmpty()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        systemDecks = list
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = extractBackendMessage(
                            response.errorBody()?.string(),
                            "Không thể tải bộ từ vựng hệ thống"
                        )
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải bộ từ vựng hệ thống", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể tải bộ từ vựng hệ thống: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
