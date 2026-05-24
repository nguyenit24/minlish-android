package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.data.network.DeckApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class DeckRepository(
    private val apiService: DeckApiService
) {
    suspend fun getDecks(token: String? = null): List<Deck> = withContext(Dispatchers.IO) {
        val response = apiService.getDecks("Bearer $token")
        if (response.isSuccessful) {
            return@withContext response.body() ?: emptyList()
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể tải danh sách bộ từ vựng")
        }
    }

    suspend fun createDeck(name: String, description: String, tags: List<String>, token: String? = null): Deck =
        withContext(Dispatchers.IO) {
            val newDeck = Deck(
                id = UUID.randomUUID().toString(),
                name = name,
                description = description,
                tags = tags,
                createdAt = System.currentTimeMillis(),
                wordCount = 0
            )

            val response = apiService.createDeck("Bearer $token", newDeck)
            if (response.isSuccessful && response.body() != null) {
                return@withContext response.body()!!
            } else {
                throw Exception(response.errorBody()?.string() ?: "Không thể tạo bộ từ mới")
            }
        }

    suspend fun updateDeck(id: String, name: String, description: String, tags: List<String>, token: String? = null): Deck =
        withContext(Dispatchers.IO) {
            val updatedDeck = Deck(
                id = id,
                name = name,
                description = description,
                tags = tags,
                createdAt = System.currentTimeMillis(),
                wordCount = 0
            )
            val response = apiService.updateDeck("Bearer $token", id, updatedDeck)
            if (response.isSuccessful && response.body() != null) {
                return@withContext response.body()!!
            } else {
                throw Exception(response.errorBody()?.string() ?: "Không thể cập nhật bộ từ")
            }
        }

    suspend fun deleteDeck(id: String, token: String? = null): Boolean =
        withContext(Dispatchers.IO) {
            val response = apiService.deleteDeck("Bearer $token", id)
            return@withContext response.isSuccessful
        }
}