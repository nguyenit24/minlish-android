package com.english.minlishapp.data.network

import com.english.minlishapp.data.model.DailyActivity
import com.english.minlishapp.data.model.DashboardStats
import com.english.minlishapp.data.model.RetentionPoint
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

data class ProgressNetworkResponse(
    val stats: DashboardStats,
    val currentWeekActivity: List<DailyActivity>,
    val previousWeekActivity: List<DailyActivity>,
    val retentionRate: List<RetentionPoint>
)

interface ProgressApiService {
    @GET("api/progress")
    suspend fun getRealProgress(
        @Header("Authorization") token: String,
        @Query("weeksAgo") weeksAgo: Int
    ): Response<ProgressNetworkResponse>
}