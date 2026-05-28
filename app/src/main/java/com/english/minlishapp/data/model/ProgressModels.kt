package com.english.minlishapp.data.model

data class DashboardStats(
    val wordsLearned: Int,
    val totalWords: Int,
    val currentStreak: Int,
    val accuracyPercentage: Int,
    val estimatedLevel: String // Beginner / Intermediate / Advanced
)

data class DailyActivity(
    val dayOfWeek: String,
    val wordsCount: Int
)

