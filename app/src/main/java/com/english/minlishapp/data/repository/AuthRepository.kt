package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.*
import com.english.minlishapp.data.network.AuthApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val apiService: AuthApiService) {
    suspend fun register(request: RegisterRequest) = withContext(Dispatchers.IO) { apiService.register(request) }
    suspend fun login(request: LoginRequest) = withContext(Dispatchers.IO) { apiService.login(request) }
    suspend fun googleLogin(request: GoogleLoginRequest) = withContext(Dispatchers.IO) { apiService.googleLogin(request) }
    suspend fun getProfile(token: String) = withContext(Dispatchers.IO) { apiService.getProfile("Bearer $token") }
    suspend fun updateProfile(token: String, profile: UserProfile) = withContext(Dispatchers.IO) { apiService.updateProfile("Bearer $token", profile) }
    suspend fun registerPushToken(token: String, fcmToken: String) = withContext(Dispatchers.IO) {
        apiService.registerPushToken("Bearer $token", FcmTokenRequest(fcmToken))
    }

    suspend fun unregisterPushToken(token: String, fcmToken: String) = withContext(Dispatchers.IO) {
        apiService.unregisterPushToken("Bearer $token", FcmTokenRequest(fcmToken))
    }
}
