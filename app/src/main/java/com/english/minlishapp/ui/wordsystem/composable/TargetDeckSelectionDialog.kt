package com.english.minlishapp.ui.wordsystem.composable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.english.minlishapp.data.model.Deck

@Composable
fun TargetDeckSelectionDialog(
    decks: List<Deck>,
    newlyCreatedDeckId: String?,
    isCloning: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedDeckId by remember(newlyCreatedDeckId, decks) {
        mutableStateOf(newlyCreatedDeckId ?: decks.firstOrNull()?.id ?: "")
    }
    val listState = rememberLazyListState()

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
