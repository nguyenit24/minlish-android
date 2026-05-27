package com.english.minlishapp.ui.auth

import com.english.minlishapp.data.model.UserData

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userData: UserData, val message: String? = null) : AuthState()
    data class Restored(val userData: UserData) : AuthState()
    data class Info(val message: String) : AuthState()
    data class Error(val errorMsg: String) : AuthState()
}
