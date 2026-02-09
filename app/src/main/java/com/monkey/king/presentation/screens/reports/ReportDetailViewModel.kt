package com.monkey.king.presentation.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.repository.MonkeyTestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportDetailViewModel @Inject constructor(
    private val testRepository: MonkeyTestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportDetailUiState())
    val uiState: StateFlow<ReportDetailUiState> = _uiState.asStateFlow()

    fun load(reportId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val report = testRepository.getTestById(reportId)
                if (report == null) {
                    _uiState.update { it.copy(isLoading = false, error = "报告不存在") }
                } else {
                    _uiState.update { it.copy(isLoading = false, report = report) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}

data class ReportDetailUiState(
    val isLoading: Boolean = true,
    val report: MonkeyTestEntity? = null,
    val error: String? = null
)
