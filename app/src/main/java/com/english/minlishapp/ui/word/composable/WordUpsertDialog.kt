package com.english.minlishapp.ui.word.composable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.english.minlishapp.data.model.Word

@Composable
fun WordUpsertDialog(
    word: Word?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String, String) -> Unit
) {
    var wordTxt by remember { mutableStateOf(word?.word.orEmpty()) }
    var pronunciation by remember { mutableStateOf(word?.pronunciation.orEmpty()) }
    var meaning by remember { mutableStateOf(word?.meaning.orEmpty()) }
    var descriptionEn by remember { mutableStateOf(word?.descriptionEn.orEmpty()) }
    var example by remember { mutableStateOf(word?.example.orEmpty()) }
    var collocation by remember { mutableStateOf(word?.collocation.orEmpty()) }
    var relatedWords by remember { mutableStateOf(word?.relatedWords.orEmpty()) }
    var note by remember { mutableStateOf(word?.note.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (word == null) "Thêm Từ Vựng Mới" else "Chỉnh Sửa Từ Vựng",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = wordTxt,
                    onValueChange = { wordTxt = it },
                    label = { Text("Từ vựng *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = pronunciation,
                    onValueChange = { pronunciation = it },
                    label = { Text("Phiên âm IPA") },
                    placeholder = { Text("Ví dụ: /ˈmɪtɪɡeɪt/") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("Ý nghĩa *") },
                    placeholder = { Text("Nghĩa tiếng Việt") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = descriptionEn,
                    onValueChange = { descriptionEn = it },
                    label = { Text("Định nghĩa (tiếng Anh)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text("Ví dụ minh họa") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )

                OutlinedTextField(
                    value = collocation,
                    onValueChange = { collocation = it },
                    label = { Text("Collocation (Cụm từ liên quan)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                OutlinedTextField(
                    value = relatedWords,
                    onValueChange = { relatedWords = it },
                    label = { Text("Từ liên quan (Đồng / Trái nghĩa)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú cá nhân / Mẹo nhớ") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        wordTxt.trim(),
                        pronunciation.trim(),
                        meaning.trim(),
                        descriptionEn.trim(),
                        example.trim(),
                        collocation.trim(),
                        relatedWords.trim(),
                        note.trim()
                    )
                },
                enabled = wordTxt.isNotBlank() && meaning.isNotBlank()
            ) {
                Text(if (word == null) "Thêm mới" else "Lưu thay đổi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
