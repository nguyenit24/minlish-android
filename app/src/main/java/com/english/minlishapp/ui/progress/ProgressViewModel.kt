package com.english.minlishapp.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.english.minlishapp.data.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProgressViewModel(private val repository: ProgressRepository) : ViewModel() {

    private val _progressState = MutableStateFlow<ProgressState>(ProgressState.Idle)
    val progressState: StateFlow<ProgressState> = _progressState

    fun loadProgressData(token: String, weeksAgo: Int = 0) {
        if (token.isBlank()) {
            _progressState.value = ProgressState.Error("Phiên đăng nhập hết hạn!")
            return
        }

        viewModelScope.launch {
            _progressState.value = ProgressState.Loading
            try {
                val res = repository.fetchRemoteProgress(token, weeksAgo)
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    _progressState.value = ProgressState.Success(
                        stats = body.stats,
                        dailyActivity = body.currentWeekActivity,
                        previousWeekActivity = body.previousWeekActivity,
                        retentionRate = body.retentionRate
                    )
                } else {
                    _progressState.value = ProgressState.Error("Không thể lấy dữ liệu từ máy chủ")
                }
            } catch (e: Exception) {
                _progressState.value = ProgressState.Error("Lỗi kết nối mạng: ${e.localizedMessage}")
            }
        }
    }
}