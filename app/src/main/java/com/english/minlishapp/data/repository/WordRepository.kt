package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.Word
import com.english.minlishapp.data.network.WordApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class WordRepository(
    private val apiService: WordApiService
) {
    suspend fun getWords(deckId: String, token: String? = null): List<Word> =
        withContext(Dispatchers.IO) {
            val response = apiService.getWords("Bearer $token", deckId)
            if (response.isSuccessful) {
                return@withContext response.body() ?: emptyList()
            } else {
                throw Exception(response.errorBody()?.string() ?: "Không thể tải danh sách từ")
            }
        }

    suspend fun addWord(
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String,
        token: String? = null
    ): Word = withContext(Dispatchers.IO) {
        val newWord = Word(
            id = UUID.randomUUID().toString(),
            deckId = deckId,
            word = word,
            pronunciation = pronunciation,
            meaning = meaning,
            descriptionEn = descriptionEn,
            example = example,
            collocation = collocation,
            relatedWords = relatedWords,
            note = note,
            createdAt = System.currentTimeMillis()
        )

        val response = apiService.addWord("Bearer $token", newWord)
        if (response.isSuccessful && response.body() != null) {
            return@withContext response.body()!!
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể thêm từ mới")
        }
    }

    suspend fun updateWord(
        id: String,
        deckId: String,
        word: String,
        pronunciation: String,
        meaning: String,
        descriptionEn: String,
        example: String,
        collocation: String,
        relatedWords: String,
        note: String,
        token: String? = null
    ): Word = withContext(Dispatchers.IO) {
        val updatedWord = Word(
            id = id,
            deckId = deckId,
            word = word,
            pronunciation = pronunciation,
            meaning = meaning,
            descriptionEn = descriptionEn,
            example = example,
            collocation = collocation,
            relatedWords = relatedWords,
            note = note,
            createdAt = System.currentTimeMillis()
        )
        val response = apiService.updateWord("Bearer $token", id, updatedWord)
        if (response.isSuccessful && response.body() != null) {
            return@withContext response.body()!!
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể cập nhật từ vựng")
        }
    }

    suspend fun deleteWord(wordId: String, deckId: String, token: String?): Boolean =
        withContext(Dispatchers.IO) {
            val authHeader = "Bearer $token"
            val response = apiService.deleteWord(authHeader, wordId)
            return@withContext response.isSuccessful
        }

    suspend fun reviewWord(deckId: String, wordId: String, quality: Int, token: String?): Word? =
        withContext(Dispatchers.IO) {
            val authHeader = "Bearer $token"
            val response = apiService.reviewWord(authHeader, wordId, com.english.minlishapp.data.network.ReviewRequest(quality))
            if (response.isSuccessful) {
                return@withContext response.body()
            }
            return@withContext null
        }

    suspend fun importWords(deckId: String, newWords: List<Word>, token: String? = null): Boolean =
        withContext(Dispatchers.IO) {
            val wordsToInsert = newWords.map {
                it.copy(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    createdAt = System.currentTimeMillis()
                )
            }
            val response = apiService.importWords("Bearer $token", deckId, wordsToInsert)
            return@withContext response.isSuccessful
        }

    suspend fun getTodayWords(token: String?): com.english.minlishapp.data.network.DailyPlanResponse? =
        withContext(Dispatchers.IO) {
            val response = apiService.getTodayWords("Bearer $token")
            if (response.isSuccessful) {
                return@withContext response.body()
            }
            return@withContext null
        }
}