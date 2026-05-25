package com.english.minlishapp.ui.progress

import com.english.minlishapp.data.model.DashboardStats
import com.english.minlishapp.data.model.DailyActivity
import com.english.minlishapp.data.model.RetentionPoint

sealed class ProgressState {
    object Idle : ProgressState()
    object Loading : ProgressState()
    data class Error(val errorMsg: String) : ProgressState()
    data class Success(
        val stats: DashboardStats,
        val dailyActivity: List<DailyActivity>,
        val previousWeekActivity: List<DailyActivity>,
        val retentionRate: List<RetentionPoint>
    ) : ProgressState()
}