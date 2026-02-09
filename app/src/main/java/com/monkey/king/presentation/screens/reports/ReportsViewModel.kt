package com.monkey.king.presentation.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.repository.MonkeyTestRepository
import com.monkey.king.data.repository.TestStatistics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val testRepository: MonkeyTestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        loadReports()
        loadStatistics()
    }

    private fun loadReports() {
        viewModelScope.launch {
            testRepository.getAllTests()
                .catch { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
                .collect { reports ->
                    _uiState.update { it.copy(reports = reports, isLoading = false) }
                }
        }
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val stats = testRepository.getStatistics()
                _uiState.update { it.copy(statistics = stats) }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteReport(report: MonkeyTestEntity) {
        viewModelScope.launch {
            try {
                testRepository.deleteTest(report)
                loadStatistics()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        loadReports()
        loadStatistics()
    }
}

data class ReportsUiState(
    val reports: List<MonkeyTestEntity> = emptyList(),
    val statistics: TestStatistics? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
