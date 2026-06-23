package com.example.digitalwalletdashboard.domain.model

data class WalletDashboard(
    val wallet: Wallet,
    val children: List<ChildProfile>,
    val recentTransactions: List<WalletTransaction>
) {
    val isNewWallet: Boolean
        get() = children.isEmpty() && recentTransactions.isEmpty()
}
