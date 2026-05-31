package com.english.minlishapp.ui.word

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.english.minlishapp.data.model.Word
import com.english.minlishapp.ui.composable.MessageBanner
import com.english.minlishapp.ui.composable.BannerState
import com.english.minlishapp.ui.composable.BannerType
import com.english.minlishapp.ui.word.composable.WordItemCard
import com.english.minlishapp.ui.word.composable.WordUpsertDialog
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    deckId: String,
    viewModel: WordViewModel,
    onBack: () -> Unit,
    onStartFlashcard: () -> Unit
) {
    val uiState by viewModel.wordUiState.collectAsState()
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var showUpsertDialog by remember { mutableStateOf(false) }
    var selectedWordForEdit by remember { mutableStateOf<Word?>(null) }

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

    LaunchedEffect(deckId) {
        viewModel.loadWords(deckId)
    }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.SUCCESS)
            viewModel.clearWordMessages()
        }
        uiState.errorMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.ERROR)
            viewModel.clearWordMessages()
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
                                text = uiState.currentDeck?.name ?: "Danh Sách Từ Vựng",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = uiState.currentDeck?.description?.ifBlank { "Quản lý từ vựng của bộ" } ?: "Bộ từ học tập",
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
                        IconButton(onClick = onStartFlashcard) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = "Học Flashcard")
                        }
                        IconButton(onClick = { viewModel.loadWords(deckId) }) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        selectedWordForEdit = null
                        showUpsertDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Word")
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm kiếm từ vựng hoặc nghĩa...") },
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

                val filteredWords = uiState.words.filter {
                    it.word.contains(searchQuery, ignoreCase = true) ||
                            it.meaning.contains(searchQuery, ignoreCase = true) ||
                            it.descriptionEn.contains(searchQuery, ignoreCase = true) ||
                            it.note.contains(searchQuery, ignoreCase = true)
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
                                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Không tìm thấy từ vựng nào" else "Bộ từ này chưa có từ vựng!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Hãy thử tìm bằng từ khác hoặc xóa bộ lọc" else "Nhấp vào nút + bên dưới để thêm từ vựng học tập đầu tiên của bạn.",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                style = MaterialTheme.typography.bodyMedium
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
                            WordItemCard(
                                word = word,
                                onEdit = {
                                    selectedWordForEdit = word
                                    showUpsertDialog = true
                                },
                                onDelete = { viewModel.deleteWord(word.id, deckId) },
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

    if (showUpsertDialog) {
        WordUpsertDialog(
            word = selectedWordForEdit,
            onDismiss = { showUpsertDialog = false },
            onConfirm = { wordTxt, pron, mean, descEn, ex, colloc, relWords, note ->
                if (selectedWordForEdit == null) {
                    viewModel.addWord(deckId, wordTxt, pron, mean, descEn, ex, colloc, relWords, note)
                } else {
                    viewModel.updateWord(selectedWordForEdit!!.id, deckId, wordTxt, pron, mean, descEn, ex, colloc, relWords, note)
                }
                showUpsertDialog = false
            }
        )
    }
}
