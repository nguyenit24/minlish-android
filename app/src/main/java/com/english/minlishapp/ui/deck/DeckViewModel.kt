package com.english.minlishapp.ui.deck

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.data.model.Word
import com.english.minlishapp.data.repository.DeckRepository
import com.english.minlishapp.data.repository.WordRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private const val TAG = "MinLishDeckViewModel"

class DeckViewModel(
    private val deckRepository: DeckRepository,
    private val wordRepository: WordRepository,
    private val context: Context
) : ViewModel() {

    private val _deckUiState = MutableStateFlow(DeckUiState())
    val deckUiState: StateFlow<DeckUiState> = _deckUiState

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPrefs = EncryptedSharedPreferences.create(
        context,
        "secure_minlish_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private fun getAuthToken(): String? {
        return sharedPrefs.getString("auth_jwt_token", null)
    }

    init {
        loadDecks()
    }

    fun loadDecks() {
        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val token = getAuthToken()
                val list = deckRepository.getDecks(token)
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    decks = list
                )
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi tải bộ từ vựng", e)
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Không thể tải danh sách bộ từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearNewlyCreatedDeckId() {
        _deckUiState.value = _deckUiState.value.copy(newlyCreatedDeckId = null)
    }

    fun createDeck(name: String, description: String, tags: List<String>) {
        if (name.isBlank()) {
            _deckUiState.value = _deckUiState.value.copy(errorMessage = "Tên bộ từ không được bỏ trống")
            return
        }
        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                val newDeck = deckRepository.createDeck(name, description, tags, token)
                val list = deckRepository.getDecks(token)
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    decks = list,
                    newlyCreatedDeckId = newDeck.id,
                    successMessage = "Tạo bộ từ vựng thành công!"
                )
                delay(1500)
                _deckUiState.value = _deckUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi tạo bộ từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun updateDeck(id: String, name: String, description: String, tags: List<String>) {
        if (name.isBlank()) {
            _deckUiState.value = _deckUiState.value.copy(errorMessage = "Tên bộ từ không được bỏ trống")
            return
        }
        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                deckRepository.updateDeck(id, name, description, tags, token)
                val list = deckRepository.getDecks(token)
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    decks = list,
                    successMessage = "Cập nhật bộ từ vựng thành công!"
                )
                delay(1500)
                _deckUiState.value = _deckUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi cập nhật bộ từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun deleteDeck(id: String) {
        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isLoading = true)
            try {
                val token = getAuthToken()
                deckRepository.deleteDeck(id, token)
                val list = deckRepository.getDecks(token)
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    decks = list,
                    successMessage = "Đã xóa bộ từ vựng"
                )
                delay(1500)
                _deckUiState.value = _deckUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                _deckUiState.value = _deckUiState.value.copy(
                    isLoading = false,
                    errorMessage = "Lỗi khi xóa bộ từ vựng: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearDeckMessages() {
        _deckUiState.value = _deckUiState.value.copy(errorMessage = null, successMessage = null)
    }

    // ==========================================
    // IMPORT / EXPORT OPERATIONS (SIMULATED)
    // ==========================================

    fun importFromCsv(deckId: String, csvContent: String, onSuccess: () -> Unit) {
        if (csvContent.isBlank()) {
            _deckUiState.value = _deckUiState.value.copy(errorMessage = "Dữ liệu CSV không được rỗng")
            return
        }

        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isImporting = true)
            try {
                val token = getAuthToken()
                val lines = csvContent.lines().map { it.trim() }.filter { it.isNotBlank() }

                if (lines.size <= 1) {
                    throw Exception("CSV chỉ chứa tiêu đề hoặc không đúng định dạng.")
                }

                val importedWordsList = mutableListOf<Word>()
                for (i in 1 until lines.size) {
                    val line = lines[i]
                    val columns = parseCsvLine(line)
                    if (columns.isNotEmpty()) {
                        val wordText = columns.getOrNull(0).orEmpty()
                        if (wordText.isBlank()) continue

                        val pronunciation = columns.getOrNull(1).orEmpty()
                        val meaning = columns.getOrNull(2).orEmpty().ifBlank { "Chưa có nghĩa" }
                        val descEn = columns.getOrNull(3).orEmpty()
                        val example = columns.getOrNull(4).orEmpty()
                        val collocation = columns.getOrNull(5).orEmpty()
                        val relatedWords = columns.getOrNull(6).orEmpty()
                        val note = columns.getOrNull(7).orEmpty()

                        importedWordsList.add(
                            Word(
                                id = "",
                                deckId = deckId,
                                word = wordText,
                                pronunciation = pronunciation,
                                meaning = meaning,
                                descriptionEn = descEn,
                                example = example,
                                collocation = collocation,
                                relatedWords = relatedWords,
                                note = note
                            )
                        )
                    }
                }

                if (importedWordsList.isEmpty()) {
                    throw Exception("Không thể parse được từ vựng nào hợp lệ.")
                }

                wordRepository.importWords(deckId, importedWordsList, token)
                val list = deckRepository.getDecks(token)

                _deckUiState.value = _deckUiState.value.copy(
                    isImporting = false,
                    decks = list,
                    successMessage = "Đã nhập thành công ${importedWordsList.size} từ vựng từ CSV!"
                )
                onSuccess()
                delay(2000)
                _deckUiState.value = _deckUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi import CSV", e)
                _deckUiState.value = _deckUiState.value.copy(
                    isImporting = false,
                    errorMessage = "Lỗi nhập CSV: ${e.localizedMessage}"
                )
            }
        }
    }

    fun exportDeckToCsv(deckId: String, onExportSuccess: (String, String) -> Unit) {
        viewModelScope.launch {
            _deckUiState.value = _deckUiState.value.copy(isExporting = true)
            try {
                val token = getAuthToken()
                val currentDeck = deckRepository.getDecks(token).firstOrNull { it.id == deckId }
                    ?: throw Exception("Không tìm thấy bộ từ vựng.")

                val wordsList = wordRepository.getWords(deckId, token)
                if (wordsList.isEmpty()) {
                    throw Exception("Bộ từ vựng hiện đang trống, không thể xuất file.")
                }

                val csvBuilder = java.lang.StringBuilder()
                csvBuilder.append("Word,Pronunciation,Meaning,DescriptionEn,Example,Collocation,RelatedWords,Note\n")

                for (w in wordsList) {
                    csvBuilder.append(escapeCsvField(w.word)).append(",")
                    csvBuilder.append(escapeCsvField(w.pronunciation)).append(",")
                    csvBuilder.append(escapeCsvField(w.meaning)).append(",")
                    csvBuilder.append(escapeCsvField(w.descriptionEn)).append(",")
                    csvBuilder.append(escapeCsvField(w.example)).append(",")
                    csvBuilder.append(escapeCsvField(w.collocation)).append(",")
                    csvBuilder.append(escapeCsvField(w.relatedWords)).append(",")
                    csvBuilder.append(escapeCsvField(w.note)).append("\n")
                }

                val csvString = csvBuilder.toString()
                _deckUiState.value = _deckUiState.value.copy(
                    isExporting = false,
                    successMessage = "Xuất dữ liệu thành công!"
                )

                onExportSuccess(currentDeck.name, csvString)

                delay(2000)
                _deckUiState.value = _deckUiState.value.copy(successMessage = null)
            } catch (e: Exception) {
                Log.e(TAG, "Lỗi export CSV", e)
                _deckUiState.value = _deckUiState.value.copy(
                    isExporting = false,
                    errorMessage = "Lỗi xuất bộ từ: ${e.localizedMessage}"
                )
            }
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var inQuotes = false
        var curVal = java.lang.StringBuilder()
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '\"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '\"') {
                    curVal.append('\"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (ch == ',' && !inQuotes) {
                result.add(curVal.toString().trim())
                curVal = java.lang.StringBuilder()
            } else {
                curVal.append(ch)
            }
            i++
        }
        result.add(curVal.toString().trim())
        return result
    }

    private fun escapeCsvField(field: String): String {
        val clean = field.replace("\"", "\"\"")
        return if (clean.contains(",") || clean.contains("\n") || clean.contains("\"")) {
            "\"$clean\""
        } else {
            clean
        }
    }
}
