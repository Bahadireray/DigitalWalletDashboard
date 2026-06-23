package com.example.digitalwalletdashboard.presentation.wallet

sealed interface WalletDashboardUiEvent {
    data object Retry : WalletDashboardUiEvent
    data object TopUpClick : WalletDashboardUiEvent
}