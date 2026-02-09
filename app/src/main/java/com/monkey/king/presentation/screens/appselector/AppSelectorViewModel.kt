package com.monkey.king.presentation.screens.appselector

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monkey.king.data.models.InstalledApp
import com.monkey.king.domain.usecase.GetInstalledAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSelectorViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppSelectorUiState())
    val uiState: StateFlow<AppSelectorUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadApps()
    }

    fun loadApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val apps = getInstalledAppsUseCase(includeSystemApps = _uiState.value.showSystemApps)
                _uiState.update {
                    it.copy(
                        allApps = apps,
                        filteredApps = filterApps(apps, _searchQuery.value),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load apps"
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.update {
            it.copy(filteredApps = filterApps(it.allApps, query))
        }
    }

    fun toggleSystemApps(show: Boolean) {
        _uiState.update { it.copy(showSystemApps = show) }
        loadApps()
    }

    private fun filterApps(apps: List<InstalledApp>, query: String): List<InstalledApp> {
        if (query.isBlank()) return apps
        return apps.filter {
            it.appName.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
        }
    }
}

data class AppSelectorUiState(
    val allApps: List<InstalledApp> = emptyList(),
    val filteredApps: List<InstalledApp> = emptyList(),
    val showSystemApps: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)
