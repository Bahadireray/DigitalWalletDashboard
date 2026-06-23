package com.example.digitalwalletdashboard.domain.model

import java.math.BigDecimal

data class WalletTransaction(
    val id: String,
    val type: TransactionType,
    val category: String,
    val description: String,
    val amount: BigDecimal,
    val currency: String,
    val date: String,
    val childId: String?,
    val status: TransactionStatus
)

enum class TransactionType {
    Income,
    Expense
}

enum class TransactionStatus {
    Completed,
    Pending,
    Failed
}
