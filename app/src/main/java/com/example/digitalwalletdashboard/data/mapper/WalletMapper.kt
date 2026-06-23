package com.example.digitalwalletdashboard.data.mapper

import com.example.digitalwalletdashboard.data.remote.dto.ChildDto
import com.example.digitalwalletdashboard.data.remote.dto.TransactionDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDashboardDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDto
import com.example.digitalwalletdashboard.domain.model.ChildProfile
import com.example.digitalwalletdashboard.domain.model.TransactionStatus
import com.example.digitalwalletdashboard.domain.model.TransactionType
import com.example.digitalwalletdashboard.domain.model.Wallet
import com.example.digitalwalletdashboard.domain.model.WalletDashboard
import com.example.digitalwalletdashboard.domain.model.WalletTransaction

fun WalletDashboardDto.toDomain(): WalletDashboard = WalletDashboard(
    wallet = wallet.toDomain(),
    children = children.map { child -> child.toDomain() },
    recentTransactions = recentTransactions.map { transaction -> transaction.toDomain() }
)

private fun WalletDto.toDomain(): Wallet = Wallet(
    id = id,
    currency = currency,
    balance = balance,
    createdAt = createdAt
)

private fun ChildDto.toDomain(): ChildProfile = ChildProfile(
    id = id,
    firstName = firstName,
    lastName = lastName,
    avatarUrl = avatarUrl,
    age = age,
    grade = grade,
    walletBalance = walletBalance,
    schoolName = schoolName
)

private fun TransactionDto.toDomain(): WalletTransaction = WalletTransaction(
    id = id,
    type = type.toTransactionType(),
    category = category,
    description = description,
    amount = amount,
    currency = currency,
    date = date,
    childId = childId,
    status = status.toTransactionStatus()
)

private fun String.toTransactionType(): TransactionType = when (lowercase()) {
    "income" -> TransactionType.Income
    "expense" -> TransactionType.Expense
    else -> TransactionType.Expense
}

private fun String.toTransactionStatus(): TransactionStatus = when (lowercase()) {
    "pending" -> TransactionStatus.Pending
    "failed" -> TransactionStatus.Failed
    "completed" -> TransactionStatus.Completed
    else -> TransactionStatus.Completed
}