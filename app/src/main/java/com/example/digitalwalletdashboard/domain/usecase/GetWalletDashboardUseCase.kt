package com.example.digitalwalletdashboard.domain.usecase

import com.example.digitalwalletdashboard.domain.model.WalletDashboard
import com.example.digitalwalletdashboard.domain.repository.WalletRepository
import javax.inject.Inject

class GetWalletDashboardUseCase @Inject constructor(
    private val repository: WalletRepository
) {
    suspend operator fun invoke(
        scenario: DashboardScenario,
        forceRefresh: Boolean = false
    ): WalletDashboard = when (scenario) {
        DashboardScenario.Loaded -> repository.getDashboard(forceRefresh)
        DashboardScenario.Empty -> repository.getEmptyDashboard()
        DashboardScenario.Error -> repository.getErrorDashboard()
    }
}

enum class DashboardScenario {
    Loaded,
    Empty,
    Error
}
