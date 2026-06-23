package com.example.digitalwalletdashboard.presentation.wallet

import com.example.digitalwalletdashboard.core.ui.state.UiLoadState
import com.example.digitalwalletdashboard.domain.model.WalletDashboard
import com.example.digitalwalletdashboard.domain.usecase.DashboardScenario

data class WalletDashboardUiState(
    val scenario: DashboardScenario = DashboardScenario.Loaded,
    val dashboardState: UiLoadState<WalletDashboard> = UiLoadState.Loading
)
