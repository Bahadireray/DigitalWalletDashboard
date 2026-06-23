package com.example.digitalwalletdashboard.data.mapper

import com.example.digitalwalletdashboard.data.remote.dto.ChildDto
import com.example.digitalwalletdashboard.data.remote.dto.TransactionDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDashboardDto
import com.example.digitalwalletdashboard.data.remote.dto.WalletDto
import com.example.digitalwalletdashboard.domain.model.TransactionStatus
import com.example.digitalwalletdashboard.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class WalletMapperTest {

    @Test
    fun `toDomain maps wallet dashboard dto to domain model`() {
        val dto = createLoadedDashboardDto()

        val result = dto.toDomain()

        assertEquals("wal_29a1f3c8", result.wallet.id)
        assertEquals("TRY", result.wallet.currency)
        assertEquals(BigDecimal("1250.75"), result.wallet.balance)
        assertEquals("2025-09-15T10:30:00Z", result.wallet.createdAt)

        assertEquals(1, result.children.size)
        assertEquals("child_001", result.children.first().id)
        assertEquals("Elif", result.children.first().firstName)
        assertEquals("Yılmaz", result.children.first().lastName)
        assertEquals("Elif Yılmaz", result.children.first().fullName)
        assertEquals("EY", result.children.first().initials)
        assertEquals(BigDecimal("340.00"), result.children.first().walletBalance)

        assertEquals(2, result.recentTransactions.size)
        assertFalse(result.isNewWallet)
    }

    @Test
    fun `toDomain maps income transaction correctly`() {
        val dto = createLoadedDashboardDto()

        val result = dto.toDomain()

        val incomeTransaction = result.recentTransactions.first {
            it.id == "txn_income"
        }

        assertEquals(TransactionType.Income, incomeTransaction.type)
        assertEquals(TransactionStatus.Completed, incomeTransaction.status)
        assertEquals(BigDecimal("500.00"), incomeTransaction.amount)
        assertEquals("Wallet Top-Up", incomeTransaction.description)
        assertEquals(null, incomeTransaction.childId)
    }

    @Test
    fun `toDomain maps expense transaction correctly`() {
        val dto = createLoadedDashboardDto()

        val result = dto.toDomain()

        val expenseTransaction = result.recentTransactions.first {
            it.id == "txn_expense"
        }

        assertEquals(TransactionType.Expense, expenseTransaction.type)
        assertEquals(TransactionStatus.Pending, expenseTransaction.status)
        assertEquals(BigDecimal("-45.00"), expenseTransaction.amount)
        assertEquals("School Cafeteria — Elif", expenseTransaction.description)
        assertEquals("child_001", expenseTransaction.childId)
    }

    @Test
    fun `toDomain maps empty dashboard as new wallet`() {
        val dto = WalletDashboardDto(
            wallet = WalletDto(
                id = "wal_new_user_01",
                currency = "TRY",
                balance = BigDecimal("0.00"),
                createdAt = "2026-03-30T08:00:00Z"
            ),
            children = emptyList(),
            recentTransactions = emptyList()
        )

        val result = dto.toDomain()

        assertTrue(result.children.isEmpty())
        assertTrue(result.recentTransactions.isEmpty())
        assertTrue(result.isNewWallet)
        assertEquals(BigDecimal("0.00"), result.wallet.balance)
    }

    @Test
    fun `toDomain maps unknown transaction type as expense by default`() {
        val dto = createDashboardWithTransaction(
            type = "unknown_type",
            status = "completed"
        )

        val result = dto.toDomain()

        assertEquals(
            TransactionType.Expense,
            result.recentTransactions.first().type
        )
    }

    @Test
    fun `toDomain maps unknown transaction status as completed by default`() {
        val dto = createDashboardWithTransaction(
            type = "income",
            status = "unknown_status"
        )

        val result = dto.toDomain()

        assertEquals(
            TransactionStatus.Completed,
            result.recentTransactions.first().status
        )
    }

    private fun createLoadedDashboardDto(): WalletDashboardDto {
        return WalletDashboardDto(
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
                )
            ),
            recentTransactions = listOf(
                TransactionDto(
                    id = "txn_income",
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
                    id = "txn_expense",
                    type = "expense",
                    category = "cafeteria",
                    description = "School Cafeteria — Elif",
                    amount = BigDecimal("-45.00"),
                    currency = "TRY",
                    date = "2026-03-28T12:35:00Z",
                    childId = "child_001",
                    status = "pending"
                )
            )
        )
    }

    private fun createDashboardWithTransaction(
        type: String,
        status: String
    ): WalletDashboardDto {
        return WalletDashboardDto(
            wallet = WalletDto(
                id = "wal_test",
                currency = "TRY",
                balance = BigDecimal("100.00"),
                createdAt = "2026-03-30T08:00:00Z"
            ),
            children = emptyList(),
            recentTransactions = listOf(
                TransactionDto(
                    id = "txn_test",
                    type = type,
                    category = "test",
                    description = "Test Transaction",
                    amount = BigDecimal("10.00"),
                    currency = "TRY",
                    date = "2026-03-30T08:30:00Z",
                    childId = null,
                    status = status
                )
            )
        )
    }
}