package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.*
import com.english.minlishapp.data.network.SystemDeckApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SystemDeckRepository(
    private val apiService: SystemDeckApiService
) {
    suspend fun getSystemDecks(token: String? = null): List<SystemDeck> = withContext(Dispatchers.IO) {
        val response = apiService.getSystemDecks("Bearer $token")
        if (response.isSuccessful) {
            return@withContext response.body() ?: emptyList()
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể tải danh sách bộ từ vựng hệ thống")
        }
    }

    suspend fun getSystemDeckWords(systemDeckId: String, token: String? = null): List<SystemWord> = withContext(Dispatchers.IO) {
        val response = apiService.getSystemDeckWords("Bearer $token", systemDeckId)
        if (response.isSuccessful) {
            return@withContext response.body() ?: emptyList()
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể tải danh sách từ vựng hệ thống")
        }
    }

    suspend fun cloneSystemDeck(systemDeckId: String, token: String? = null): CloneDeckResponse = withContext(Dispatchers.IO) {
        val response = apiService.cloneSystemDeck("Bearer $token", systemDeckId)
        if (response.isSuccessful && response.body() != null) {
            return@withContext response.body()!!
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể sao chép bộ từ vựng hệ thống")
        }
    }

    suspend fun cloneSystemWords(targetDeckId: String, systemWordIds: List<String>, token: String? = null): CloneWordsResponse = withContext(Dispatchers.IO) {
        val request = CloneWordsRequest(targetDeckId, systemWordIds)
        val response = apiService.cloneSystemWords("Bearer $token", request)
        if (response.isSuccessful && response.body() != null) {
            return@withContext response.body()!!
        } else {
            throw Exception(response.errorBody()?.string() ?: "Không thể nhập các từ vựng hệ thống đã chọn")
        }
    }
}
