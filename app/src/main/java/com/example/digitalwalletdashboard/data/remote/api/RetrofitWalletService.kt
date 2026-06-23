package com.example.digitalwalletdashboard.data.remote.api

import com.example.digitalwalletdashboard.data.remote.dto.WalletDashboardDto
import retrofit2.http.GET

interface RetrofitWalletService {
    @GET("wallet/dashboard")
    suspend fun getDashboard(): WalletDashboardDto
}
