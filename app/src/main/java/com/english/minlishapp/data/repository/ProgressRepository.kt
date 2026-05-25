package com.english.minlishapp.data.repository

import com.english.minlishapp.data.network.ProgressApiService
import com.english.minlishapp.data.network.ProgressNetworkResponse
import retrofit2.Response

class ProgressRepository(private val apiService: ProgressApiService) {

    suspend fun fetchRemoteProgress(token: String, weeksAgo: Int): Response<ProgressNetworkResponse> {
        return apiService.getRealProgress("Bearer $token", weeksAgo)
    }
}