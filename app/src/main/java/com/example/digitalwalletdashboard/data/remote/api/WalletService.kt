package com.example.digitalwalletdashboard.data.remote.api

import com.example.digitalwalletdashboard.data.remote.dto.WalletDashboardDto

interface WalletService {
    suspend fun getDashboard(): WalletDashboardDto
    suspend fun getEmptyDashboard(): WalletDashboardDto
    suspend fun getErrorDashboard(): WalletDashboardDto
}