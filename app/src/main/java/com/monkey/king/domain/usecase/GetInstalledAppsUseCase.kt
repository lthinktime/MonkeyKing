package com.monkey.king.domain.usecase

import com.monkey.king.data.models.InstalledApp
import com.monkey.king.data.repository.AppSelectorRepository
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val appSelectorRepository: AppSelectorRepository
) {
    suspend operator fun invoke(includeSystemApps: Boolean = false): List<InstalledApp> {
        return appSelectorRepository.getInstalledApps(includeSystemApps)
    }
}
