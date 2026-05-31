package com.english.minlishapp.data.model

import com.google.gson.annotations.SerializedName

// Định nghĩa Hồ sơ người dùng
data class UserProfile(
    @SerializedName("name") val name: String? = null,
    @SerializedName("learningGoal") val learningGoal: String? = null,
    @SerializedName("level") val level: String? = null,
    @SerializedName("emailReminderEnabled") val emailReminderEnabled: Boolean? = false,
    @SerializedName("pushReminderEnabled") val pushReminderEnabled: Boolean? = true,
    @SerializedName("reminderTime") val reminderTime: String? = "08:00"
)

data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val email: String, val password: String, val name: String)
data class GoogleLoginRequest(
    val email: String,
    val name: String,
    val googleId: String,
    val idToken: String? = null
)

data class UserData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("_id") val mongoId: String? = null,
    @SerializedName("email") val email: String? = null,
    @SerializedName("profile") val profile: UserProfile? = null
)

data class AuthResponse(
    val token: String,
    val role: String,
    val user: UserData
)

data class FcmTokenRequest(
    val token: String
)

