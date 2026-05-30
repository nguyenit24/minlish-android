package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.Deck
import com.english.minlishapp.data.model.DeleteDeckResponse
import com.english.minlishapp.data.network.DeckApiService
import java.util.UUID
import retrofit2.Response

class DeckRepository(
    private val apiService: DeckApiService
) {
    suspend fun getDecks(token: String? = null): Response<List<Deck>> =
        apiService.getDecks("Bearer $token")

    suspend fun createDeck(name: String, description: String, tags: List<String>, token: String? = null): Response<Deck> {
        val newDeck = Deck(
            id = UUID.randomUUID().toString(),
            name = name,
            description = description,
            tags = tags,
            createdAt = System.currentTimeMillis(),
            wordCount = 0
        )

        return apiService.createDeck("Bearer $token", newDeck)
    }

    suspend fun updateDeck(id: String, name: String, description: String, tags: List<String>, token: String? = null): Response<Deck> {
        val updatedDeck = Deck(
            id = id,
            name = name,
            description = description,
            tags = tags,
            createdAt = System.currentTimeMillis(),
            wordCount = 0
        )
        return apiService.updateDeck("Bearer $token", id, updatedDeck)
    }

    suspend fun deleteDeck(id: String, token: String? = null): Response<DeleteDeckResponse> {
        return apiService.deleteDeck("Bearer $token", id)
    }
}