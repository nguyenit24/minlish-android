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
import java.util.Locale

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
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            systemDeckViewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            systemDeckViewModel.clearMessages()
        }
    }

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
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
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

@Composable
fun SystemWordItemCard(
    word: SystemWord,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onPlayPronunciation: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { isExpanded = !isExpanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                        )
                    )
                )
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Checkbox
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = onCheckedChange
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = word.word,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onPlayPronunciation,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Pronounce",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (word.pronunciation.isNotBlank()) {
                        Text(
                            text = word.pronunciation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.padding(start = 48.dp)) {
                Text(
                    text = word.meaning,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    if (word.descriptionEn.isNotBlank()) {
                        SystemDetailSection(label = "Định nghĩa (English):", content = word.descriptionEn)
                    }

                    if (word.example.isNotBlank()) {
                        SystemDetailSection(
                            label = "Ví dụ minh họa:",
                            content = word.example,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.tertiary)
                        )
                    }

                    if (word.collocation.isNotBlank()) {
                        SystemDetailSection(label = "Collocations (Kết hợp từ):", content = word.collocation)
                    }

                    if (word.relatedWords.isNotBlank()) {
                        SystemDetailSection(label = "Từ liên quan (Đồng/Trái nghĩa):", content = word.relatedWords)
                    }

                    if (word.note.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Ghi chú hệ thống:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = word.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemDetailSection(
    label: String,
    content: String,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.bodyMedium
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = content,
            style = textStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TargetDeckSelectionDialog(
    decks: List<com.english.minlishapp.data.model.Deck>,
    newlyCreatedDeckId: String?,
    isCloning: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedDeckId by remember(newlyCreatedDeckId, decks) {
        mutableStateOf(newlyCreatedDeckId ?: decks.firstOrNull()?.id ?: "")
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(newlyCreatedDeckId, decks) {
        newlyCreatedDeckId?.let { deckId ->
            val index = decks.indexOfFirst { it.id == deckId }
            if (index != -1) {
                listState.animateScrollToItem(index)
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isCloning) onDismiss() },
        title = {
            Text("Chọn bộ từ vựng cá nhân", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Vui lòng chọn một bộ từ vựng của bạn để thêm các từ đã chọn:")
                if (decks.isEmpty()) {
                    Text(
                        text = "Không tìm thấy bộ từ vựng cá nhân nào. Hãy tạo một bộ từ vựng trước.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(decks) { deck ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isCloning) { selectedDeckId = deck.id }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (selectedDeckId == deck.id),
                                    onClick = { selectedDeckId = deck.id },
                                    enabled = !isCloning
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(deck.name, fontWeight = FontWeight.SemiBold)
                                    if (deck.description.isNotBlank()) {
                                        Text(
                                            text = deck.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedDeckId) },
                enabled = selectedDeckId.isNotBlank() && !isCloning
            ) {
                if (isCloning) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Nhập từ vựng")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isCloning
            ) {
                Text("Hủy")
            }
        }
    )
}
