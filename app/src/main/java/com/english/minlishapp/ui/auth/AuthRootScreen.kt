package com.english.minlishapp.ui.auth

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.work.WorkManager
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.english.minlishapp.ui.main.MainScreen
import com.english.minlishapp.ui.decksystem.DeckSystemScreen
import com.english.minlishapp.ui.deck.DeckScreen
import com.english.minlishapp.ui.deck.DeckViewModel
import com.english.minlishapp.ui.word.WordViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

private object AuthRoute {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile"
    const val MAIN = "main"
    const val PROGRESS = "progress"
    const val VOCABULARY_DECKS = "vocabulary_decks"
    const val VOCABULARY_WORDS = "vocabulary_words/{deckId}"
    const val FLASHCARD = "flashcard/{deckId}"
    const val SYSTEM_DECKS = "system_decks"
    const val SYSTEM_VOCABULARY_WORDS = "system_deck_words/{systemDeckId}"
}

private data class AuthBannerState(
    val id: Int,
    val message: String,
    val containerColor: Color,
    val contentColor: Color
)

private val LevelOptions = listOf("A1", "A2", "B1", "B2", "C1", "C2")
private const val LEGACY_DAILY_WORK_NAME = "minlish_daily_reminder_work"

@Composable
fun AuthRootScreen(
    viewModel: AuthViewModel,
    deckViewModel: DeckViewModel,
    wordViewModel: WordViewModel,
    deckSystemViewModel: com.english.minlishapp.ui.decksystem.DeckSystemViewModel,
    wordSystemViewModel: com.english.minlishapp.ui.wordsystem.WordSystemViewModel,
    onGoogleSignInClick: () -> Unit
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val authState by viewModel.authState.collectAsState()
    val successContainer = MaterialTheme.colorScheme.primaryContainer
    val successContent = MaterialTheme.colorScheme.onPrimaryContainer
    val infoContainer = MaterialTheme.colorScheme.secondaryContainer
    val infoContent = MaterialTheme.colorScheme.onSecondaryContainer
    val errorContainer = MaterialTheme.colorScheme.errorContainer
    val errorContent = MaterialTheme.colorScheme.onErrorContainer

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var accountEmail by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("") }
    var learningGoal by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("A1") }
    var emailReminderEnabled by remember { mutableStateOf(false) }
    var persistedEmailReminderEnabled by remember { mutableStateOf(false) }
    var pushReminderEnabled by remember { mutableStateOf(true) }
    var persistedPushReminderEnabled by remember { mutableStateOf(true) }
    var reminderTime by remember { mutableStateOf("08:00") }
    var persistedReminderTime by remember { mutableStateOf("08:00") }
    var goMainAfterProfileSave by remember { mutableStateOf(false) }
    var bannerCounter by remember { mutableStateOf(0) }
    var bannerState by remember { mutableStateOf<AuthBannerState?>(null) }
    var showUnsavedConfirm by remember { mutableStateOf(false) }
    var pendingProfileAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun showBanner(message: String, containerColor: Color, contentColor: Color) {
        bannerCounter += 1
        bannerState = AuthBannerState(
            id = bannerCounter,
            message = message,
            containerColor = containerColor,
            contentColor = contentColor
        )
    }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                showBanner(
                    message = state.message ?: "Thao tác thành công",
                    containerColor = successContainer,
                    contentColor = successContent
                )
                val profile = state.userData.profile
                accountEmail = state.userData.email.orEmpty()
                profileName = profile?.name.orEmpty()
                learningGoal = profile?.learningGoal.orEmpty()
                level = profile?.level?.ifBlank { "A1" } ?: "A1"
                emailReminderEnabled = profile?.emailReminderEnabled == true
                persistedEmailReminderEnabled = emailReminderEnabled
                pushReminderEnabled = profile?.pushReminderEnabled != false
                persistedPushReminderEnabled = pushReminderEnabled
                reminderTime = profile?.reminderTime?.ifBlank { "08:00" } ?: "08:00"
                persistedReminderTime = reminderTime
                password = ""
                name = ""

                if (goMainAfterProfileSave) {
                    navController.navigate(AuthRoute.MAIN) {
                        launchSingleTop = true
                    }
                    goMainAfterProfileSave = false
                } else {
                    navController.navigate(AuthRoute.PROFILE) {
                        launchSingleTop = true
                    }
                }
            }
            is AuthState.Restored -> {
                val profile = state.userData.profile
                accountEmail = state.userData.email.orEmpty()
                profileName = profile?.name.orEmpty()
                learningGoal = profile?.learningGoal.orEmpty()
                level = profile?.level?.ifBlank { "A1" } ?: "A1"
                emailReminderEnabled = profile?.emailReminderEnabled == true
                persistedEmailReminderEnabled = emailReminderEnabled
                pushReminderEnabled = profile?.pushReminderEnabled != false
                persistedPushReminderEnabled = pushReminderEnabled
                reminderTime = profile?.reminderTime?.ifBlank { "08:00" } ?: "08:00"
                persistedReminderTime = reminderTime
                navController.navigate(AuthRoute.MAIN) {
                    launchSingleTop = true
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                }
            }

            is AuthState.Info -> {
                showBanner(
                    message = state.message,
                    containerColor = infoContainer,
                    contentColor = infoContent
                )
                password = ""
                name = ""
                navController.navigate(AuthRoute.LOGIN) {
                    launchSingleTop = true
                }
            }

            is AuthState.Error -> showBanner(
                message = state.errorMsg,
                containerColor = errorContainer,
                contentColor = errorContent
            )
            else -> Unit
        }
    }

    LaunchedEffect(Unit) {
        viewModel.restoreSessionIfPossible()
    }

    LaunchedEffect(bannerState?.id) {
        val currentId = bannerState?.id ?: return@LaunchedEffect
        delay(5000)
        if (bannerState?.id == currentId) {
            bannerState = null
        }
    }

    fun profileHasUnsavedChanges(): Boolean {
        return emailReminderEnabled != persistedEmailReminderEnabled ||
            pushReminderEnabled != persistedPushReminderEnabled ||
            reminderTime != persistedReminderTime
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AuthRoute.LOGIN,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(AuthRoute.LOGIN) {
                    AuthFormCard(
                        title = "MinLish",
                        subtitle = "Đăng nhập để tiếp tục học tiếng Anh",
                        content = {
                            AuthInputField(value = email, onValueChange = { email = it }, label = "Email")
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Mật khẩu",
                                isPassword = true
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { viewModel.login(email.trim(), password) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = authState !is AuthState.Loading
                            ) {
                                Text("Đăng nhập")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = onGoogleSignInClick,
                                modifier = Modifier.fillMaxWidth(),
                                enabled = authState !is AuthState.Loading
                            ) {
                                Text("Đăng nhập bằng Google")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = { navController.navigate(AuthRoute.REGISTER) { launchSingleTop = true } }) {
                                Text("Chưa có tài khoản? Đăng ký ngay")
                            }
                        },
                        trailingState = authState
                    )
                }

                composable(AuthRoute.REGISTER) {
                    AuthFormCard(
                        title = "Tạo tài khoản",
                        subtitle = "Tạo tài khoản mới trong vài giây",
                        content = {
                            AuthInputField(value = name, onValueChange = { name = it }, label = "Họ và tên")
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(value = email, onValueChange = { email = it }, label = "Email")
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(
                                value = password,
                                onValueChange = { password = it },
                                label = "Mật khẩu",
                                isPassword = true
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { viewModel.register(email.trim(), password, name.trim()) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = authState !is AuthState.Loading
                            ) {
                                Text("Đăng ký")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = { navController.navigate(AuthRoute.LOGIN) { launchSingleTop = true } }) {
                                Text("Đã có tài khoản? Quay lại đăng nhập")
                            }
                        },
                        trailingState = authState
                    )
                }

                composable(AuthRoute.PROFILE) {
                    AuthFormCard(
                        title = "Hồ sơ người dùng",
                        subtitle = "Hoàn thiện hồ sơ học tập của bạn",
                        content = {
                            AuthInputField(value = profileName, onValueChange = { profileName = it }, label = "Tên hiển thị")
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(value = learningGoal, onValueChange = { learningGoal = it }, label = "Mục tiêu học (IELTS, giao tiếp...)")
                            Spacer(modifier = Modifier.height(12.dp))
                            LevelSelectorField(
                                selectedLevel = level,
                                onLevelSelected = { level = it }
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bật email nhắc học",
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = emailReminderEnabled,
                                    onCheckedChange = {
                                        emailReminderEnabled = it
                                        if (it) {
                                            val targetEmail = accountEmail.ifBlank { email }.ifBlank { "của bạn" }
                                            showBanner(
                                                message = "Đã bật email nhắc học. Hệ thống sẽ nhắc qua mail $targetEmail.",
                                                containerColor = infoContainer,
                                                contentColor = infoContent
                                            )
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bật push nhắc học",
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = pushReminderEnabled,
                                    onCheckedChange = {
                                        pushReminderEnabled = it
                                        if (it) {
                                            showBanner(
                                                message = "Đã bật push nhắc học. Hệ thống sẽ gửi thông báo vào giờ bạn đặt.",
                                                containerColor = infoContainer,
                                                contentColor = infoContent
                                            )
                                        }
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(
                                value = reminderTime,
                                onValueChange = { reminderTime = it },
                                label = "Giờ nhắc hằng ngày (HH:mm, VD 07:02)"
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = {
                                    val now = Calendar.getInstance()
                                    val parts = reminderTime.split(":")
                                    val defaultHour = parts.getOrNull(0)?.toIntOrNull()
                                        ?.coerceIn(0, 23) ?: now.get(Calendar.HOUR_OF_DAY)
                                    val defaultMinute = parts.getOrNull(1)?.toIntOrNull()
                                        ?.coerceIn(0, 59) ?: now.get(Calendar.MINUTE)

                                    TimePickerDialog(
                                        context,
                                        { _, hourOfDay, minute ->
                                            reminderTime = String.format("%02d:%02d", hourOfDay, minute)
                                        },
                                        defaultHour,
                                        defaultMinute,
                                        true
                                    ).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Chọn giờ bằng đồng hồ")
                            }
                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    goMainAfterProfileSave = true
                                    viewModel.updateProfile(
                                        profileName.trim(),
                                        learningGoal.trim(),
                                        level.trim(),
                                        emailReminderEnabled,
                                        pushReminderEnabled,
                                        reminderTime.trim()
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = authState !is AuthState.Loading
                            ) {
                                Text("Lưu hồ sơ và vào màn hình chính")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = {
                                val action = {
                                    emailReminderEnabled = persistedEmailReminderEnabled
                                    pushReminderEnabled = persistedPushReminderEnabled
                                    reminderTime = persistedReminderTime
                                    navController.navigate(AuthRoute.MAIN) { launchSingleTop = true }
                                }
                                if (profileHasUnsavedChanges()) {
                                    pendingProfileAction = action
                                    showUnsavedConfirm = true
                                } else {
                                    action()
                                }
                            }) {
                                Text("Bỏ qua và vào màn hình chính")
                            }

                            TextButton(onClick = {
                                val action = {
                                    viewModel.logout()
                                    WorkManager.getInstance(context).cancelUniqueWork(LEGACY_DAILY_WORK_NAME)
                                    emailReminderEnabled = persistedEmailReminderEnabled
                                    pushReminderEnabled = persistedPushReminderEnabled
                                    reminderTime = persistedReminderTime
                                    navController.navigate(AuthRoute.LOGIN) { launchSingleTop = true }
                                }
                                if (profileHasUnsavedChanges()) {
                                    pendingProfileAction = action
                                    showUnsavedConfirm = true
                                } else {
                                    action()
                                }
                            }) {
                                Text("Đăng xuất tài khoản")
                            }
                        },
                        trailingState = authState
                    )
                }

                composable(AuthRoute.MAIN) {
                    val uiState by wordViewModel.wordUiState.collectAsState()
                    LaunchedEffect(Unit) {
                        wordViewModel.loadTodayPlan()
                    }
                    MainScreen(
                        userName = profileName.ifBlank { email },
                        todayPlan = uiState.todayPlan,
                        onOpenProfile = { navController.navigate(AuthRoute.PROFILE) { launchSingleTop = true } },
                        onOpenProgress = { navController.navigate(AuthRoute.PROGRESS) { launchSingleTop = true } },
                        onOpenVocabulary = { navController.navigate(AuthRoute.VOCABULARY_DECKS) { launchSingleTop = true } },
                        onOpenSystemDecks = { navController.navigate(AuthRoute.SYSTEM_DECKS) { launchSingleTop = true } },
                        onStartTodayLesson = { navController.navigate("flashcard/today") { launchSingleTop = true } },
                        onLogout = {
                            viewModel.logout()
                            WorkManager.getInstance(context).cancelUniqueWork(LEGACY_DAILY_WORK_NAME)
                            email = ""
                            password = ""
                            name = ""
                            profileName = ""
                            learningGoal = ""
                            level = ""
                            emailReminderEnabled = false
                            persistedEmailReminderEnabled = false
                            pushReminderEnabled = true
                            persistedPushReminderEnabled = true
                            reminderTime = "08:00"
                            persistedReminderTime = "08:00"
                            navController.navigate(AuthRoute.LOGIN) {
                                launchSingleTop = true
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                            }
                        }
                    )
                }

                composable(AuthRoute.SYSTEM_DECKS) {
                    DeckSystemScreen(
                        viewModel = deckSystemViewModel,
                        onSystemDeckClick = { deckId ->
                            navController.navigate("system_deck_words/$deckId") { launchSingleTop = true }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AuthRoute.PROGRESS) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val masterKey = androidx.security.crypto.MasterKey.Builder(context)
                        .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM).build()
                    val sharedPrefs = androidx.security.crypto.EncryptedSharedPreferences.create(
                        context, "secure_minlish_prefs", masterKey,
                        androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                    )
                    val currentToken = remember { sharedPrefs.getString("auth_jwt_token", "").orEmpty() }

                    val progressRepo = remember { com.english.minlishapp.data.repository.ProgressRepository(com.english.minlishapp.data.network.RetrofitClient.progressApiService) }
                    val progressViewModel = remember { com.english.minlishapp.ui.progress.ProgressViewModel(progressRepo) }

                    com.english.minlishapp.ui.progress.ProgressDashboardScreen(
                        viewModel = progressViewModel,
                        authToken = currentToken,
                        onBackToMain = { navController.navigate(AuthRoute.MAIN) { launchSingleTop = true } }
                    )
                }

                composable(AuthRoute.VOCABULARY_DECKS) {
                    DeckScreen(
                        deckViewModel = deckViewModel,
                        wordViewModel = wordViewModel,
                        onBackToMain = { navController.popBackStack() },
                        onStartFlashcard = { deckId ->
                            navController.navigate("flashcard/$deckId") { launchSingleTop = true }
                        }
                    )
                }

                composable(
                    route = "system_deck_words/{systemDeckId}",
                    arguments = listOf(androidx.navigation.navArgument("systemDeckId") { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val systemDeckId = backStackEntry.arguments?.getString("systemDeckId").orEmpty()
                    com.english.minlishapp.ui.wordsystem.WordSystemWordsScreen(
                        systemDeckId = systemDeckId,
                        systemDeckViewModel = wordSystemViewModel,
                        deckViewModel = deckViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AuthRoute.FLASHCARD) { backStackEntry ->
                    val uiState by wordViewModel.wordUiState.collectAsState()
                    val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()

                    val wordsToLearn = if (deckId == "today") {
                        val plan = uiState.todayPlan
                        (plan?.newWords.orEmpty() + plan?.reviewWords.orEmpty() + plan?.completedToday.orEmpty()).sortedBy { it.id }
                    } else {
                        uiState.words
                    }
                    val deckName = if (deckId == "today") "Bài học hôm nay" else (uiState.currentDeck?.name ?: "Flashcard")

                    com.english.minlishapp.ui.flashcard.FlashcardScreen(
                        deckId = deckId,
                        words = wordsToLearn,
                        deckName = deckName,
                        onBack = { navController.popBackStack() },
                        onReview = { wordId, quality ->
                            val targetDeckId = if (deckId == "today") {
                                wordsToLearn.find { it.id == wordId }?.deckId ?: ""
                            } else {
                                deckId
                            }
                            wordViewModel.reviewWord(targetDeckId, wordId, quality) {}
                        }
                    )
                }
            }

            bannerState?.let { banner ->
                AuthMessageBanner(
                    message = banner.message,
                    containerColor = banner.containerColor,
                    contentColor = banner.contentColor,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 24.dp, end = 18.dp)
                        .widthIn(max = 280.dp)
                )
            }

            if (showUnsavedConfirm) {
                AlertDialog(
                    onDismissRequest = {
                        showUnsavedConfirm = false
                        pendingProfileAction = null
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    tonalElevation = 10.dp,
                    shape = MaterialTheme.shapes.large,
                    title = { Text("Chưa lưu thay đổi") },
                    text = { Text("Bạn còn các thao tác chưa được lưu. Bạn có chắc chắn muốn tiếp tục không?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val action = pendingProfileAction
                                showUnsavedConfirm = false
                                pendingProfileAction = null
                                action?.invoke()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Tiếp tục")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showUnsavedConfirm = false
                                pendingProfileAction = null
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text("Ở lại")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthFormCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
    trailingState: AuthState
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(20.dp))
                content()
                Spacer(modifier = Modifier.height(16.dp))

                when (trailingState) {
                    is AuthState.Loading -> CircularProgressIndicator()
                    else -> Spacer(modifier = Modifier.height(1.dp))
                }
            }
        }
    }
}

@Composable
private fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None
    )
}

@Composable
private fun LevelSelectorField(
    selectedLevel: String,
    onLevelSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Trình độ: ${selectedLevel.ifBlank { "A1" }}")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            LevelOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onLevelSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthMessageBanner(
    message: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}
