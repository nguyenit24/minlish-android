package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.CloneDeckResponse
import com.english.minlishapp.data.model.CloneWordsRequest
import com.english.minlishapp.data.model.CloneWordsResponse
import com.english.minlishapp.data.model.SystemDeck
import com.english.minlishapp.data.model.SystemWord
import com.english.minlishapp.data.network.SystemDeckApiService
import retrofit2.Response

class SystemDeckRepository(
    private val apiService: SystemDeckApiService
) {
    suspend fun getSystemDecks(token: String? = null): Response<List<SystemDeck>> =
        apiService.getSystemDecks("Bearer $token")

    suspend fun getSystemDeckWords(systemDeckId: String, token: String? = null): Response<List<SystemWord>> =
        apiService.getSystemDeckWords("Bearer $token", systemDeckId)

    suspend fun cloneSystemDeck(systemDeckId: String, token: String? = null): Response<CloneDeckResponse> =
        apiService.cloneSystemDeck("Bearer $token", systemDeckId)

    suspend fun cloneSystemWords(targetDeckId: String, systemWordIds: List<String>, token: String? = null): Response<CloneWordsResponse> {
        val request = CloneWordsRequest(targetDeckId, systemWordIds)
        return apiService.cloneSystemWords("Bearer $token", request)
    }
}

