package com.english.minlishapp.ui.deck

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.saveable.rememberSaveable
import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.ui.deck.composable.DeckItemCard
import com.english.minlishapp.ui.deck.composable.DeckUpsertDialog
import com.english.minlishapp.ui.deck.composable.ImportCsvDialog
import com.english.minlishapp.ui.composable.MessageBanner
import com.english.minlishapp.ui.composable.BannerState
import com.english.minlishapp.ui.composable.BannerType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckListScreen(
    viewModel: DeckViewModel,
    onDeckClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.deckUiState.collectAsState()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var showUpsertDialog by remember { mutableStateOf(false) }
    var selectedDeckForEdit by remember { mutableStateOf<Deck?>(null) }

    var showImportDialog by remember { mutableStateOf(false) }
    var targetDeckForImport by remember { mutableStateOf<Deck?>(null) }

    var exportedCsvText by rememberSaveable { mutableStateOf("") }
    var exportedDeckName by rememberSaveable { mutableStateOf("") }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { outputStream ->
                    outputStream.write(exportedCsvText.toByteArray(Charsets.UTF_8))
                    Toast.makeText(context, "Xuất file CSV thành công!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Lỗi lưu file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }

    var bannerCounter by remember { mutableIntStateOf(0) }
    var bannerState by remember { mutableStateOf<BannerState?>(null) }

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.SUCCESS)
            viewModel.clearDeckMessages()
        }
        uiState.errorMessage?.let {
            bannerCounter += 1
            bannerState = BannerState(bannerCounter, it, BannerType.ERROR)
            viewModel.clearDeckMessages()
        }
    }

    LaunchedEffect(bannerState?.id) {
        val currentId = bannerState?.id ?: return@LaunchedEffect
        kotlinx.coroutines.delay(4000)
        if (bannerState?.id == currentId) {
            bannerState = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadDecks()
    }

    LaunchedEffect(uiState.newlyCreatedDeckId, uiState.decks, searchQuery) {
        uiState.newlyCreatedDeckId?.let { deckId ->
            val filteredDecks = uiState.decks.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true) ||
                        it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
            }
            val index = filteredDecks.indexOfFirst { it.id == deckId }
            if (index != -1) {
                listState.animateScrollToItem(index)
            }
            viewModel.clearNewlyCreatedDeckId()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Bộ Từ Vựng Của Bạn",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.loadDecks() }) {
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
                        selectedDeckForEdit = null
                        showUpsertDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Deck")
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
                    placeholder = { Text("Tìm kiếm bộ từ vựng...") },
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

                val filteredDecks = uiState.decks.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            it.description.contains(searchQuery, ignoreCase = true) ||
                            it.tags.any { tag -> tag.contains(searchQuery, ignoreCase = true) }
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (filteredDecks.isEmpty()) {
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
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Không tìm thấy bộ từ vựng phù hợp" else "Chưa có bộ từ vựng nào!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Hãy thử tìm kiếm với từ khóa khác" else "Tạo bộ từ vựng mới của bạn và bắt đầu học ngay nhé.",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (searchQuery.isEmpty()) {
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(onClick = {
                                    selectedDeckForEdit = null
                                    showUpsertDialog = true
                                }) {
                                    Text("Tạo bộ từ vựng đầu tiên")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredDecks) { deck ->
                            DeckItemCard(
                                deck = deck,
                                onClick = { onDeckClick(deck.id) },
                                onEdit = {
                                    selectedDeckForEdit = deck
                                    showUpsertDialog = true
                                },
                                onDelete = { viewModel.deleteDeck(deck.id) },
                                onImportCsv = {
                                    targetDeckForImport = deck
                                    showImportDialog = true
                                },
                                onExportCsv = {
                                     viewModel.exportDeckToCsv(deck.id) { name, csv ->
                                         exportedDeckName = name
                                         exportedCsvText = csv
                                         createDocumentLauncher.launch("$name.csv")
                                     }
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
        DeckUpsertDialog(
            deck = selectedDeckForEdit,
            onDismiss = { showUpsertDialog = false },
            onConfirm = { name, desc, tags ->
                if (selectedDeckForEdit == null) {
                    viewModel.createDeck(name, desc, tags)
                } else {
                    viewModel.updateDeck(selectedDeckForEdit!!.id, name, desc, tags)
                }
                showUpsertDialog = false
            }
        )
    }

    if (showImportDialog && targetDeckForImport != null) {
        ImportCsvDialog(
            deckName = targetDeckForImport!!.name,
            isImporting = uiState.isImporting,
            onDismiss = {
                if (!uiState.isImporting) {
                    showImportDialog = false
                    targetDeckForImport = null
                }
            },
            onConfirm = { csv ->
                viewModel.importFromCsv(targetDeckForImport!!.id, csv) {
                    showImportDialog = false
                    targetDeckForImport = null
                }
            }
        )
    }


}
