package com.example.digitalwalletdashboard.data.remote.mock

import com.example.digitalwalletdashboard.data.remote.api.WalletService
import com.example.digitalwalletdashboard.data.remote.dto.ChildDto
import com.example.digitalwalletdashboard.data.remote.dto.TransactionDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDashboardDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDto
import java.io.IOException
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.delay

class MockWalletService @Inject constructor() : WalletService {

    override suspend fun getDashboard(): WalletDashboardDto {
        delay(MOCK_DELAY_MS)
        return loadedDashboard
    }

    override suspend fun getEmptyDashboard(): WalletDashboardDto {
        delay(MOCK_DELAY_MS)
        return emptyDashboard
    }

    override suspend fun getErrorDashboard(): WalletDashboardDto {
        delay(MOCK_DELAY_MS)
        throw IOException("Unable to load wallet dashboard. Please try again.")
    }

    private companion object {
        const val MOCK_DELAY_MS = 450L

        val emptyDashboard = WalletDashboardDto(
            wallet = WalletDto(
                id = "wal_new_user_01",
                currency = "TRY",
                balance = BigDecimal("0.00"),
                createdAt = "2026-03-30T08:00:00Z"
            ),
            children = emptyList(),
            recentTransactions = emptyList()
        )

        val loadedDashboard = WalletDashboardDto(
            wallet = WalletDto(
                id = "wal_29a1f3c8",
                currency = "TRY",
                balance = BigDecimal("1250.75"),
                createdAt = "2025-09-15T10:30:00Z"
            ),
            children = listOf(
                ChildDto(
                    id = "child_001",
                    firstName = "Elif",
                    lastName = "Yılmaz",
                    avatarUrl = null,
                    age = 12,
                    grade = "7th Grade",
                    walletBalance = BigDecimal("340.00"),
                    schoolName = "Bahçeşehir Koleji"
                ),
                ChildDto(
                    id = "child_002",
                    firstName = "Can",
                    lastName = "Yılmaz",
                    avatarUrl = null,
                    age = 9,
                    grade = "4th Grade",
                    walletBalance = BigDecimal("125.50"),
                    schoolName = "Bahçeşehir Koleji"
                ),
                ChildDto(
                    id = "child_003",
                    firstName = "Zeynep",
                    lastName = "Yılmaz",
                    avatarUrl = null,
                    age = 15,
                    grade = "10th Grade",
                    walletBalance = BigDecimal("580.00"),
                    schoolName = "Doğa Koleji"
                )
            ),
            recentTransactions = listOf(
                TransactionDto(
                    id = "txn_a001",
                    type = "expense",
                    category = "cafeteria",
                    description = "School Cafeteria — Elif",
                    amount = BigDecimal("-45.00"),
                    currency = "TRY",
                    date = "2026-03-28T12:35:00Z",
                    childId = "child_001",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a002",
                    type = "income",
                    category = "topup",
                    description = "Wallet Top-Up",
                    amount = BigDecimal("500.00"),
                    currency = "TRY",
                    date = "2026-03-27T09:15:00Z",
                    childId = null,
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a003",
                    type = "expense",
                    category = "trip",
                    description = "Cappadocia School Trip — Can",
                    amount = BigDecimal("-1200.00"),
                    currency = "TRY",
                    date = "2026-03-25T16:00:00Z",
                    childId = "child_002",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a004",
                    type = "expense",
                    category = "cafeteria",
                    description = "School Cafeteria — Zeynep",
                    amount = BigDecimal("-32.50"),
                    currency = "TRY",
                    date = "2026-03-25T12:20:00Z",
                    childId = "child_003",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a005",
                    type = "expense",
                    category = "campus_store",
                    description = "Campus Bookstore — Elif",
                    amount = BigDecimal("-89.90"),
                    currency = "TRY",
                    date = "2026-03-24T14:10:00Z",
                    childId = "child_001",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a006",
                    type = "income",
                    category = "topup",
                    description = "Wallet Top-Up",
                    amount = BigDecimal("1000.00"),
                    currency = "TRY",
                    date = "2026-03-22T08:45:00Z",
                    childId = null,
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a007",
                    type = "expense",
                    category = "event",
                    description = "Science Fair Registration — Can",
                    amount = BigDecimal("-150.00"),
                    currency = "TRY",
                    date = "2026-03-20T10:30:00Z",
                    childId = "child_002",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a008",
                    type = "expense",
                    category = "cafeteria",
                    description = "School Cafeteria — Elif",
                    amount = BigDecimal("-38.00"),
                    currency = "TRY",
                    date = "2026-03-19T12:45:00Z",
                    childId = "child_001",
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a009",
                    type = "income",
                    category = "cashback",
                    description = "Cashback Reward — March",
                    amount = BigDecimal("25.00"),
                    currency = "TRY",
                    date = "2026-03-18T00:00:00Z",
                    childId = null,
                    status = "completed"
                ),
                TransactionDto(
                    id = "txn_a010",
                    type = "expense",
                    category = "trip",
                    description = "Visa Fee — Italy Trip — Zeynep",
                    amount = BigDecimal("-320.00"),
                    currency = "TRY",
                    date = "2026-03-15T11:00:00Z",
                    childId = "child_003",
                    status = "completed"
                )
            )
        )
    }
}