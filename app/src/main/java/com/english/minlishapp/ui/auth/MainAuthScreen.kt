package com.english.minlishapp.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private enum class AuthScreen {
    LOGIN,
    REGISTER,
    PROFILE,
    MAIN
}

private val LevelOptions = listOf("A1", "A2", "B1", "B2", "C1", "C2")

@Suppress("unused")
@Composable
fun MainAuthScreen(
    viewModel: AuthViewModel,
    onGoogleSignInClick: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
    val authState by viewModel.authState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }

    var profileName by remember { mutableStateOf("") }
    var learningGoal by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("A1") }
    var goToMainAfterProfileSave by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.Success -> {
                snackbarHostState.showSnackbar(state.message ?: "Thao tác thành công")
                val profile = state.userData.profile
                profileName = profile?.name.orEmpty()
                learningGoal = profile?.learningGoal.orEmpty()
                level = profile?.level?.ifBlank { "A1" } ?: "A1"
                password = ""
                name = ""
                currentScreen = if (goToMainAfterProfileSave) AuthScreen.MAIN else AuthScreen.PROFILE
                goToMainAfterProfileSave = false
            }

            is AuthState.Info -> {
                snackbarHostState.showSnackbar(state.message)
                currentScreen = AuthScreen.LOGIN
                password = ""
                name = ""
            }

            is AuthState.Error -> {
                snackbarHostState.showSnackbar(state.errorMsg)
            }

            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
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
                        text = "MinLish",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when (currentScreen) {
                            AuthScreen.LOGIN -> "Đăng nhập để tiếp tục học tiếng Anh"
                            AuthScreen.REGISTER -> "Tạo tài khoản mới trong vài giây"
                            AuthScreen.PROFILE -> "Hoàn thiện hồ sơ học tập"
                            AuthScreen.MAIN -> "Chào mừng bạn đến với màn hình chính"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    when (currentScreen) {
                        AuthScreen.LOGIN -> {
                            AuthInputField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email"
                            )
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

                            TextButton(onClick = { currentScreen = AuthScreen.REGISTER }) {
                                Text("Chưa có tài khoản? Đăng ký ngay")
                            }
                        }

                        AuthScreen.REGISTER -> {
                            AuthInputField(
                                value = name,
                                onValueChange = { name = it },
                                label = "Họ và tên"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(
                                value = email,
                                onValueChange = { email = it },
                                label = "Email"
                            )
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

                            TextButton(onClick = { currentScreen = AuthScreen.LOGIN }) {
                                Text("Đã có tài khoản? Quay lại đăng nhập")
                            }
                        }

                        AuthScreen.PROFILE -> {
                            AuthInputField(
                                value = profileName,
                                onValueChange = { profileName = it },
                                label = "Tên hiển thị"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            AuthInputField(
                                value = learningGoal,
                                onValueChange = { learningGoal = it },
                                label = "Mục tiêu học (IELTS, giao tiếp...)"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LevelSelectorField(
                                selectedLevel = level,
                                onLevelSelected = { level = it }
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    goToMainAfterProfileSave = true
                                    viewModel.updateProfile(
                                        profileName.trim(),
                                        learningGoal.trim(),
                                        level.trim(),
                                        true,
                                        true,
                                        "08:00"
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = authState !is AuthState.Loading
                            ) {
                                Text("Lưu hồ sơ và vào màn hình chính")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = { currentScreen = AuthScreen.MAIN }) {
                                Text("Bỏ qua và vào màn hình chính")
                            }

                            TextButton(onClick = { currentScreen = AuthScreen.LOGIN }) {
                                Text("Đăng xuất tài khoản")
                            }
                        }

                        AuthScreen.MAIN -> {
                            Text(
                                text = "Bạn đã vào màn hình chính của MinLish",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ở đây bạn có thể đặt dashboard, bài học, tiến trình học, hoặc các chức năng chính sau này.",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            StatusMessageCard(
                                message = "Xin chào ${profileName.ifBlank { email }}",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedButton(
                                onClick = { currentScreen = AuthScreen.PROFILE },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Quay lại hồ sơ")
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(onClick = { currentScreen = AuthScreen.LOGIN }) {
                                Text("Đăng xuất tài khoản")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (authState) {
                        is AuthState.Loading -> CircularProgressIndicator()
                        is AuthState.Success -> StatusMessageCard(
                            message = (authState as AuthState.Success).message ?: "Thành công",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        is AuthState.Info -> StatusMessageCard(
                            message = (authState as AuthState.Info).message,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        is AuthState.Error -> StatusMessageCard(
                            message = (authState as AuthState.Error).errorMsg,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                        else -> Spacer(modifier = Modifier.height(1.dp))
                    }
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
private fun StatusMessageCard(
    message: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}
