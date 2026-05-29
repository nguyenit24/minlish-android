package com.english.minlishapp

import android.Manifest
import android.os.Bundle
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.credentials.CustomCredential
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.english.minlishapp.data.network.RetrofitClient
import com.english.minlishapp.data.repository.AuthRepository
import com.english.minlishapp.data.repository.DeckRepository
import com.english.minlishapp.data.repository.WordRepository
import com.english.minlishapp.ui.auth.AuthViewModel
import com.english.minlishapp.ui.auth.AuthRootScreen
import com.english.minlishapp.ui.theme.MinLishAppTheme
import com.english.minlishapp.ui.deck.DeckViewModel
import com.english.minlishapp.ui.word.WordViewModel
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

private const val TAG = "MinLishGoogleAuth"

class MainActivity : ComponentActivity() {
    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.d(TAG, "POST_NOTIFICATIONS granted=$granted")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        askNotificationPermissionIfNeeded()
        enableEdgeToEdge()

        val apiService = RetrofitClient.instance
        val repository = AuthRepository(apiService)
        val viewModel = AuthViewModel(repository, applicationContext)

        val deckApiService = RetrofitClient.deckApiService
        val wordApiService = RetrofitClient.wordApiService
        val systemDeckApiService = RetrofitClient.systemDeckApiService
        val deckRepository = DeckRepository(deckApiService)
        val wordRepository = WordRepository(wordApiService)
        val systemDeckRepository = com.english.minlishapp.data.repository.SystemDeckRepository(systemDeckApiService)
        val deckViewModel = DeckViewModel(deckRepository, wordRepository, applicationContext)
        val wordViewModel = WordViewModel(wordRepository, deckRepository, applicationContext)
        val deckSystemViewModel = com.english.minlishapp.ui.decksystem.DeckSystemViewModel(systemDeckRepository, applicationContext)
        val wordSystemViewModel = com.english.minlishapp.ui.wordsystem.WordSystemViewModel(systemDeckRepository, applicationContext)

        setContent {
            MinLishAppTheme {
                AuthRootScreen(
                    viewModel = viewModel,
                    deckViewModel = deckViewModel,
                    wordViewModel = wordViewModel,
                    deckSystemViewModel = deckSystemViewModel,
                    wordSystemViewModel = wordSystemViewModel,
                    onGoogleSignInClick = { triggerGoogleSignIn(viewModel) }
                )
            }
        }
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) return
        requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun triggerGoogleSignIn(viewModel: AuthViewModel) {
        val credentialManager = CredentialManager.create(this)
        val serverClientId = getString(R.string.google_server_client_id).trim()

        Log.d(TAG, "Bắt đầu Google Sign-In flow")

        if (serverClientId.isBlank()) {
            Log.e(TAG, "Thiếu Google Web Client ID")
            viewModel.reportAuthError("Thiếu Google Web Client ID. Hãy cấu hình trong `strings.xml`.")
            return
        }

        Log.d(TAG, "Google Client ID được cấu hình: ${serverClientId.take(20)}...")

        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(serverClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                Log.d(TAG, "Đang gọi credentialManager.getCredential()...")
                val result = credentialManager.getCredential(this@MainActivity, request)
                Log.d(TAG, "Nhận được credential response")
                val credential = result.credential

                Log.d(TAG, "Kiểm tra credential type: ${credential.javaClass.simpleName}")

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    Log.d(TAG, "Credential là Google ID Token, đang parse...")
                    try {
                        val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
                        Log.d(TAG, "Parse thành công")

                        val email = googleCredential.id
                        val displayName = googleCredential.displayName ?: "Google User"
                        val idToken = googleCredential.idToken
                        val googleId = googleCredential.id.ifBlank { email }

                        Log.d(TAG, "Google info: email=$email, name=$displayName, idToken=${idToken.take(20)}...")

                        viewModel.loginWithGoogle(
                            email = email,
                            name = displayName,
                            googleId = googleId,
                            idToken = idToken
                        )
                        Log.d(TAG, "Đã gọi viewModel.loginWithGoogle()")
                    } catch (parseEx: Exception) {
                        Log.e(TAG, "Lỗi parse Google credential", parseEx)
                        viewModel.reportAuthError("Lỗi parse Google credential: ${parseEx.localizedMessage}")
                    }
                } else {
                    Log.w(TAG, "Credential không phải Google ID Token, type=${credential.javaClass.simpleName}")
                    viewModel.reportAuthError("Không nhận được thông tin đăng nhập Google hợp lệ. Hãy thử lại hoặc kiểm tra tài khoản trên máy.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi Google Sign-In", e)
                val rawMessage = e.localizedMessage.orEmpty()
                Log.d(TAG, "Exception class: ${e.javaClass.simpleName}, message: $rawMessage")

                val friendlyMessage = when {
                    e.javaClass.simpleName.contains("Cancellation", ignoreCase = true) ||
                        rawMessage.contains("activity is cancelled by the user", ignoreCase = true) -> {
                        Log.d(TAG, "Người dùng hủy Google Sign-In hoặc cấu hình chưa đúng")
                        ""
                    }
                    rawMessage.contains("Developer console is not set up correctly", ignoreCase = true) ->
                        "Google chưa được cấu hình đúng: kiểm tra Web Client ID, SHA-1 và package name trong Google Cloud Console."
                    rawMessage.contains("No credentials available", ignoreCase = true) ->
                        "Không tìm thấy tài khoản Google hợp lệ trên thiết bị/emulator. Hãy đăng nhập Google trên máy hoặc dùng thiết bị có Google Play Services."
                    rawMessage.isNotBlank() ->
                        "Không thể đăng nhập Google: $rawMessage"
                    else ->
                        "Không thể đăng nhập Google. Hãy kiểm tra cấu hình Google Sign-In."
                }
                if (friendlyMessage.isNotBlank()) {
                    viewModel.reportAuthError(friendlyMessage)
                } else {
                    // Nếu lỗi cancellation, thử dùng debug mode
                    Log.d(TAG, "Gợi ý: Thử chế độ debug mock Google login để test backend")
                }
            }
        }
    }

}
