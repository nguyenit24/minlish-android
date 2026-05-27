package com.english.minlishapp.ui.auth

import android.content.Context
import android.util.Log
import androidx.core.content.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.work.WorkManager
import com.english.minlishapp.data.model.*
import com.english.minlishapp.data.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val TAG = "MinLishAuthViewModel"
private const val LEGACY_DAILY_WORK_NAME = "minlish_daily_reminder_work"

class AuthViewModel(
    private val repository: AuthRepository,
    private val appContext: Context
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val masterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        appContext,
        "secure_minlish_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private fun extractErrorMessage(defaultMsg: String, throwable: Throwable? = null): String {
        val details = throwable?.localizedMessage?.takeIf { it.isNotBlank() }
        return if (details == null) defaultMsg else "$defaultMsg: $details"
    }

    private fun extractBackendMessage(errorBody: String?, fallback: String): String {
        val raw = errorBody?.trim().orEmpty()
        if (raw.isBlank()) return fallback

        return try {
            val json = JSONObject(raw)
            json.optString("message")
                .takeIf { it.isNotBlank() }
                ?: raw
        } catch (_: Exception) {
            raw
        }
    }

    fun reportAuthError(message: String) {
        _authState.value = AuthState.Error(message)
    }

    fun restoreSessionIfPossible() {
        viewModelScope.launch {
            val token = sharedPrefs.getString("auth_jwt_token", null)
            if (token.isNullOrBlank()) return@launch

            try {
                val res = repository.getProfile(token)
                if (res.isSuccessful && res.body() != null) {
                    registerDevicePushToken(token)
                    _authState.value = AuthState.Restored(res.body()!!)
                } else if (res.code() == 401 || res.code() == 403) {
                    sharedPrefs.edit { remove("auth_jwt_token") }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Không thể khôi phục phiên đăng nhập", e)
            }
        }
    }


    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            Log.d(TAG, "register called: email=$email, name=$name")
            try {
                val res = repository.register(RegisterRequest(email, password, name))
                Log.d(TAG, "register response: isSuccessful=${res.isSuccessful}, code=${res.code()}")
                if (res.isSuccessful) {
                    _authState.value = AuthState.Info("Đăng ký thành công! Mời bạn đăng nhập.")
                } else {
                    val errorMsg = res.errorBody()?.string() ?: "Không thể đăng ký tài khoản"
                    Log.e(TAG, "register failed: $errorMsg")
                    _authState.value = AuthState.Error(
                        extractBackendMessage(errorMsg, "Không thể đăng ký tài khoản")
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi register", e)
                _authState.value = AuthState.Error(extractErrorMessage("Không thể kết nối đến máy chủ", e))
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            Log.d(TAG, "login called: email=$email")
            try {
                val res = repository.login(LoginRequest(email, password))
                Log.d(TAG, "login response: isSuccessful=${res.isSuccessful}, code=${res.code()}")
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    Log.d(TAG, "Login thành công")
                    sharedPrefs.edit { putString("auth_jwt_token", body.token) }
                    // Stop legacy local reminders; notifications are now driven by Firebase push from BE.
                    WorkManager.getInstance(appContext).cancelUniqueWork(LEGACY_DAILY_WORK_NAME)
                    registerDevicePushToken(body.token)
                    _authState.value = AuthState.Success(body.user, "Đăng nhập thành công!")
                } else {
                    val errorMsg = res.errorBody()?.string() ?: "Email hoặc mật khẩu chưa đúng"
                    Log.e(TAG, "login failed: $errorMsg")
                    _authState.value = AuthState.Error(
                        extractBackendMessage(errorMsg, "Email hoặc mật khẩu chưa đúng")
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi login", e)
                _authState.value = AuthState.Error(extractErrorMessage("Lỗi kết nối mạng", e))
            }
        }
    }

    fun loginWithGoogle(email: String, name: String, googleId: String, idToken: String?) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            Log.d(TAG, "loginWithGoogle called: email=$email, name=$name, idToken=${idToken?.take(20)}...")
            try {
                Log.d(TAG, "Gọi repository.googleLogin()...")
                val res = repository.googleLogin(GoogleLoginRequest(email, name, googleId, idToken))
                Log.d(TAG, "Nhận response: isSuccessful=${res.isSuccessful}, code=${res.code()}")

                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    Log.d(TAG, "Google login thành công, token=${body.token.take(20)}...")
                    sharedPrefs.edit { putString("auth_jwt_token", body.token) }
                    // Stop legacy local reminders; notifications are now driven by Firebase push from BE.
                    WorkManager.getInstance(appContext).cancelUniqueWork(LEGACY_DAILY_WORK_NAME)
                    registerDevicePushToken(body.token)
                    _authState.value = AuthState.Success(body.user, "Đăng nhập bằng Google thành công!")
                } else {
                    val errorMsg = res.errorBody()?.string() ?: "Xác thực Google với máy chủ thất bại"
                    Log.e(TAG, "Google login failed: $errorMsg")
                    _authState.value = AuthState.Error(
                        extractBackendMessage(errorMsg, "Xác thực Google với máy chủ thất bại")
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi Google login", e)
                _authState.value = AuthState.Error(extractErrorMessage("Không thể đăng nhập Google", e))
            }
        }
    }

    fun updateProfile(
        name: String,
        learningGoal: String,
        level: String,
        emailReminderEnabled: Boolean,
        pushReminderEnabled: Boolean,
        reminderTime: String
    ) {
        viewModelScope.launch {
            val token = sharedPrefs.getString("auth_jwt_token", null)
            if (token.isNullOrEmpty()) {
                _authState.value = AuthState.Error("Phiên làm việc hết hạn, hãy đăng nhập lại!")
                return@launch
            }
            _authState.value = AuthState.Loading
            try {
                val profile = UserProfile(
                    name = name,
                    learningGoal = learningGoal,
                    level = level,
                    emailReminderEnabled = emailReminderEnabled,
                    pushReminderEnabled = pushReminderEnabled,
                    reminderTime = reminderTime
                )
                val updateRes = repository.updateProfile(token, profile)
                if (updateRes.isSuccessful) {
                    val getProfileRes = repository.getProfile(token)
                    if (getProfileRes.isSuccessful && getProfileRes.body() != null) {
                        _authState.value = AuthState.Success(getProfileRes.body()!!, "Cập nhật thông tin hồ sơ thành công!")
                    } else {
                        _authState.value = AuthState.Error(
                            extractBackendMessage(
                                getProfileRes.errorBody()?.string(),
                                "Đã lưu hồ sơ nhưng không tải lại được dữ liệu mới"
                            )
                        )
                    }
                } else {
                    _authState.value = AuthState.Error(
                        extractBackendMessage(updateRes.errorBody()?.string(), "Không thể lưu thông tin hồ sơ mới")
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(extractErrorMessage("Lỗi hệ thống", e))
            }
        }
    }

    private fun registerDevicePushToken(authToken: String) {
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { fcmToken ->
                if (fcmToken.isNullOrBlank()) return@addOnSuccessListener
                viewModelScope.launch {
                    try {
                        repository.registerPushToken(authToken, fcmToken)
                    } catch (e: Exception) {
                        Log.e(TAG, "Lưu FCM token thất bại", e)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Không lấy được FCM token", e)
            }
    }

    fun logout() {
        val authToken = sharedPrefs.getString("auth_jwt_token", null)
        if (!authToken.isNullOrBlank()) {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { fcmToken ->
                    if (fcmToken.isNullOrBlank()) return@addOnSuccessListener
                    viewModelScope.launch {
                        try {
                            repository.unregisterPushToken(authToken, fcmToken)
                        } catch (e: Exception) {
                            Log.e(TAG, "Gỡ FCM token khi logout thất bại", e)
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Không lấy được FCM token khi logout", e)
                }
        }

        sharedPrefs.edit { remove("auth_jwt_token") }
    }
}
