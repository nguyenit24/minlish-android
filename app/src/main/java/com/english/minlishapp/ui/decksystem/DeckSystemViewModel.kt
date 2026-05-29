package com.english.minlishapp.ui.decksystem

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.repository.SystemDeckRepository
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
                val list = repository.getSystemDecks(token)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    systemDecks = list
                )
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải bộ từ vựng hệ thống", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể tải bộ từ vựng hệ thống: ${e.localizedMessage}"
                )
            }
        }
    }
}
