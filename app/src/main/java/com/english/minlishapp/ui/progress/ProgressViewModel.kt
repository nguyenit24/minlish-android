package com.english.minlishapp.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.english.minlishapp.data.repository.ProgressRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProgressViewModel(private val repository: ProgressRepository) : ViewModel() {

    private val _progressState = MutableStateFlow<ProgressState>(ProgressState.Idle)
    val progressState: StateFlow<ProgressState> = _progressState

    fun loadProgressData() {
        viewModelScope.launch {
            _progressState.value = ProgressState.Loading
//            delay(1000)
            try {
                val stats = repository.getMockDashboardStats()
                val daily = repository.getMockDailyActivity()
                val retention = repository.getMockRetentionRate()
                _progressState.value = ProgressState.Success(stats, daily, retention)
            } catch (e: Exception) {
                _progressState.value = ProgressState.Error("Không thể tải tiến độ: ${e.localizedMessage}")
            }
        }
    }
}

