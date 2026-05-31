package com.english.minlishapp.ui.wordsystem

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.english.minlishapp.data.model.SystemWord
import com.english.minlishapp.ui.deck.DeckViewModel
import com.english.minlishapp.ui.wordsystem.composable.SystemWordItemCard
import com.english.minlishapp.ui.wordsystem.composable.TargetDeckSelectionDialog
import java.util.Locale
import com.english.minlishapp.ui.composable.MessageBanner
import com.english.minlishapp.ui.composable.BannerState
import com.english.minlishapp.ui.composable.BannerType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordSystemWordsScreen(
    systemDeckId: String,
    systemDeckViewModel: WordSystemViewModel,
    deckViewModel: DeckViewModel,
    onBack: () -> Unit
) {
    val uiState by systemDeckViewModel.uiState.collectAsState()
    val deckUiState by deckViewModel.deckUiState.collectAsState()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    val selectedWordIds = remember { mutableStateListOf<String>() }
    var showDeckSelectionDialog by remember { mutableStateOf(false) }

    var bannerCounter by remember { mutableIntStateOf(0) }
    var bannerState by remember { mutableStateOf<BannerState?>(null) }

    // TextToSpeech setup
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var isDisposed = false
        var ttsRef: TextToSpeech? = null
        try {
            ttsRef = TextToSpeech(context) { status ->
                if (!isDisposed && status == TextToSpeech.SUCCESS) {
                    try {
                        ttsRef?.language = Locale.US
                    } catch (e: Exception) {
                        android.util.Log.e("TTS", "Error setting language", e)
                    }
                }
            }
            tts = ttsRef
        } catch (e: Exception) {
            android.util.Log.e("TTS", "Error initializing TextToSpeech", e)
        }

        onDispose {
            isDisposed = true
            try {
                ttsRef?.stop()
                ttsRef?.shutdown()
            } catch (e: Exception) {
                android.util.Log.e("TTS", "Error shutting down TTS", e)
            }
            tts = null
        }
    }

    LaunchedEffect(systemDeckId) {
        systemDeckViewModel.loadSystemDeckWords(systemDeckId)
        deckViewModel.loadDecks() // Load personal decks to be ready for selection
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.SUCCESS)
            systemDeckViewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.ERROR)
            systemDeckViewModel.clearMessages()
        }
    }

    LaunchedEffect(bannerState?.id) {
        val currentId = bannerState?.id ?: return@LaunchedEffect
        kotlinx.coroutines.delay(4000)
        if (bannerState?.id == currentId) {
            bannerState = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = uiState.selectedSystemDeck?.name ?: "Chi Tiết Bộ Hệ Thống",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = uiState.selectedSystemDeck?.description?.ifBlank { "Bộ từ vựng chính thức từ MinLish" } ?: "Học tiếng Anh thông minh",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { systemDeckViewModel.loadSystemDeckWords(systemDeckId) }) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Làm mới")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                if (selectedWordIds.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Đã chọn ${selectedWordIds.size} từ vựng",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = { showDeckSelectionDialog = true }
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nhập từ đã chọn")
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Search Bar & Action Buttons
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm kiếm trong bộ hệ thống...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    )
                )

                // Clone Full Deck Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lưu toàn bộ bộ thẻ này?",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Sao chép toàn bộ bộ thẻ hệ thống này vào danh sách bộ thẻ cá nhân của bạn.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                systemDeckViewModel.cloneSystemDeck(systemDeckId) {
                                    deckViewModel.loadDecks() // Refresh decks
                                }
                            },
                            enabled = !uiState.isActionLoading
                        ) {
                            if (uiState.isActionLoading && selectedWordIds.isEmpty()) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sao chép bộ")
                            }
                        }
                    }
                }

                val filteredWords = uiState.systemWords.filter {
                    it.word.contains(searchQuery, ignoreCase = true) ||
                            it.meaning.contains(searchQuery, ignoreCase = true) ||
                            it.descriptionEn.contains(searchQuery, ignoreCase = true)
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (filteredWords.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Book,
                                contentDescription = null,
                                modifier = Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Không có từ vựng nào!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredWords) { word ->
                            val isChecked = selectedWordIds.contains(word.id)
                            SystemWordItemCard(
                                word = word,
                                isChecked = isChecked,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        selectedWordIds.add(word.id)
                                    } else {
                                        selectedWordIds.remove(word.id)
                                    }
                                },
                                onPlayPronunciation = {
                                    tts?.speak(
                                        word.word,
                                        TextToSpeech.QUEUE_FLUSH,
                                        null,
                                        word.id
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }

        androidx.compose.animation.AnimatedVisibility(
            visible = bannerState != null,
            enter = androidx.compose.animation.slideInHorizontally(
                initialOffsetX = { it }
            ) + androidx.compose.animation.fadeIn(),
            exit = androidx.compose.animation.slideOutHorizontally(
                targetOffsetX = { it }
            ) + androidx.compose.animation.fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 16.dp)
                .widthIn(max = 300.dp)
        ) {
            bannerState?.let { banner ->
                MessageBanner(
                    message = banner.message,
                    type = banner.type
                )
            }
        }
    }

    if (showDeckSelectionDialog) {
        TargetDeckSelectionDialog(
            decks = deckUiState.decks,
            newlyCreatedDeckId = deckUiState.newlyCreatedDeckId,
            isCloning = uiState.isActionLoading,
            onDismiss = {
                if (!uiState.isActionLoading) {
                    showDeckSelectionDialog = false
                }
            },
            onConfirm = { targetDeckId ->
                systemDeckViewModel.cloneSystemWords(targetDeckId, selectedWordIds) {
                    selectedWordIds.clear()
                    deckViewModel.loadDecks() // Refresh
                    showDeckSelectionDialog = false
                }
            }
        )
    }
}
