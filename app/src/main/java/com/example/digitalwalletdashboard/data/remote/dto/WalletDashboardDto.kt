package com.example.digitalwalletdashboard.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class WalletDashboardDto(
    val wallet: WalletDto,
    val children: List<ChildDto>,
    @SerializedName("recent_transactions")
    val recentTransactions: List<TransactionDto>
)

data class WalletDto(
    val id: String,
    val currency: String,
    val balance: BigDecimal,
    @SerializedName("created_at")
    val createdAt: String
)

data class ChildDto(
    val id: String,
    @SerializedName("first_name")
    val firstName: String,
    @SerializedName("last_name")
    val lastName: String,
    @SerializedName("avatar_url")
    val avatarUrl: String?,
    val age: Int,
    val grade: String,
    @SerializedName("wallet_balance")
    val walletBalance: BigDecimal,
    @SerializedName("school_name")
    val schoolName: String
)

data class TransactionDto(
    val id: String,
    val type: String,
    val category: String,
    val description: String,
    val amount: BigDecimal,
    val currency: String,
    val date: String,
    @SerializedName("child_id")
    val childId: String?,
    val status: String
)