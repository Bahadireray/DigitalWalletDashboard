package com.example.digitalwalletdashboard.domain.repository

import com.example.digitalwalletdashboard.domain.model.WalletDashboard

interface WalletRepository {
    suspend fun getDashboard(forceRefresh: Boolean = false): WalletDashboard
    suspend fun getEmptyDashboard(): WalletDashboard
    suspend fun getErrorDashboard(): WalletDashboard
}
