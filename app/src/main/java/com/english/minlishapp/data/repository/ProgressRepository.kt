package com.english.minlishapp.data.repository

import com.english.minlishapp.data.model.DashboardStats
import com.english.minlishapp.data.model.DailyActivity
import com.english.minlishapp.data.model.RetentionPoint

class ProgressRepository {

    fun getMockDashboardStats(): DashboardStats {
        return DashboardStats(
            wordsLearned = 154,
            currentStreak = 6,
            accuracyPercentage = 88,
            estimatedLevel = "Intermediate"
        )
    }

    fun getMockDailyActivity(): List<DailyActivity> {
        return listOf(
            DailyActivity("T2", 12),
            DailyActivity("T3", 25),
            DailyActivity("T4", 8),
            DailyActivity("T5", 30),
            DailyActivity("T6", 18),
            DailyActivity("T7", 45),
            DailyActivity("CN", 15)
        )
    }

    fun getMockRetentionRate(): List<RetentionPoint> {
        return listOf(
            RetentionPoint("Tuần 1", 95f),
            RetentionPoint("Tuần 2", 89f),
            RetentionPoint("Tuần 3", 84f),
            RetentionPoint("Tuần 4", 81f)
        )
    }

    fun getMockPreviousWeeklyActivity(): List<DailyActivity> {
        return listOf(
            DailyActivity("T2", 20),
            DailyActivity("T3", 10),
            DailyActivity("T4", 15),
            DailyActivity("T5", 22),
            DailyActivity("T6", 30),
            DailyActivity("T7", 25),
            DailyActivity("CN", 40)
        )
    }
}