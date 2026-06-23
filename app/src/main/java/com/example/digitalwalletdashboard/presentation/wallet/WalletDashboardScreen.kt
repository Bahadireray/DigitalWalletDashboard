package com.example.digitalwalletdashboard.presentation.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.digitalwalletdashboard.R
import com.example.digitalwalletdashboard.core.ui.AppColors
import com.example.digitalwalletdashboard.core.ui.Dimens
import com.example.digitalwalletdashboard.core.ui.UiText
import com.example.digitalwalletdashboard.core.ui.components.AppTopBar
import com.example.digitalwalletdashboard.core.ui.components.ErrorScreen
import com.example.digitalwalletdashboard.core.ui.components.LoadingIndicator
import com.example.digitalwalletdashboard.core.ui.state.UiLoadState
import com.example.digitalwalletdashboard.core.util.MoneyFormatter
import com.example.digitalwalletdashboard.core.util.formatTransactionDate
import com.example.digitalwalletdashboard.domain.model.ChildProfile
import com.example.digitalwalletdashboard.domain.model.TransactionStatus
import com.example.digitalwalletdashboard.domain.model.TransactionType
import com.example.digitalwalletdashboard.domain.model.Wallet
import com.example.digitalwalletdashboard.domain.model.WalletDashboard
import com.example.digitalwalletdashboard.domain.model.WalletTransaction
import com.example.digitalwalletdashboard.domain.usecase.DashboardScenario
import com.example.digitalwalletdashboard.ui.theme.DigitalWalletDashboardTheme
import java.math.BigDecimal

@Composable
fun WalletDashboardScreen(
    uiState: WalletDashboardUiState,
    onEvent: (WalletDashboardUiEvent) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(contentPadding)
    ) {
        AppTopBar(title = stringResource(R.string.wallet_title))

        when (val state = uiState.dashboardState) {
            UiLoadState.Loading -> LoadingIndicator()
            is UiLoadState.Error -> ErrorScreen(
                message = state.message,
                onRetry = { onEvent(WalletDashboardUiEvent.Retry) }
            )

            is UiLoadState.Success -> WalletDashboardLoadedContent(
                dashboard = state.data,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun WalletDashboardLoadedContent(
    dashboard: WalletDashboard,
    onEvent: (WalletDashboardUiEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Dimens.ScreenPadding,
            top = Dimens.SectionSpacing,
            end = Dimens.ScreenPadding,
            bottom = Dimens.XLargeSpacing
        ),
        verticalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)
    ) {
        item(key = "balance") {
            BalanceCard(
                wallet = dashboard.wallet,
                onTopUp = { onEvent(WalletDashboardUiEvent.TopUpClick) }
            )
        }

        item(key = "children") {
            ChildrenSection(children = dashboard.children)
        }

        item(key = "transactions_header") {
            Text(
                text = stringResource(R.string.recent_transactions),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (dashboard.recentTransactions.isEmpty()) {
            item(key = "empty_transactions") {
                EmptyTransactionsCard(
                    title = if (dashboard.isNewWallet) {
                        stringResource(R.string.empty_dashboard_title)
                    } else {
                        stringResource(R.string.empty_transactions_title)
                    },
                    body = if (dashboard.isNewWallet) {
                        stringResource(R.string.empty_dashboard_body)
                    } else {
                        stringResource(R.string.empty_transactions_body)
                    }
                )
            }
        } else {
            items(
                items = dashboard.recentTransactions,
                key = { transaction -> transaction.id }
            ) { transaction ->
                TransactionRow(transaction = transaction)
            }
        }
    }
}

@Composable
private fun BalanceCard(
    wallet: Wallet,
    onTopUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.BalanceCardHeight),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(Dimens.CardPadding)
        ) {
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text(
                    text = stringResource(R.string.available_balance),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(Dimens.SmallSpacing))
                Text(
                    text = MoneyFormatter.formatTry(wallet.balance),
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(Dimens.SmallSpacing))
                AssistChip(
                    onClick = {},
                    label = { Text(wallet.currency) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null
                        )
                    }
                )
            }

            Button(
                onClick = onTopUp,
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
                Text(text = stringResource(R.string.top_up))
            }
        }
    }
}

@Composable
private fun ChildrenSection(
    children: List<ChildProfile>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.linked_children),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(Dimens.SectionSpacing))

        if (children.isEmpty()) {
            EmptyChildCard()
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SectionSpacing)) {
                items(
                    items = children,
                    key = { child -> child.id }
                ) { child ->
                    ChildCard(child = child)
                }
            }
        }
    }
}

@Composable
private fun ChildCard(
    child: ChildProfile,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(Dimens.ChildCardWidth),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.CardPadding)
        ) {
            AvatarPlaceholder(initials = child.initials)
            Spacer(Modifier.height(Dimens.SectionSpacing))
            Text(
                text = child.fullName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = child.grade,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(Dimens.SectionSpacing))
            Text(
                text = MoneyFormatter.formatTry(child.walletBalance),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun EmptyChildCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ChildCare,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(Dimens.SmallSpacing))
            Text(
                text = stringResource(R.string.empty_dashboard_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AvatarPlaceholder(
    initials: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(Dimens.AvatarSize)
            .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .height(Dimens.AvatarSize)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = MaterialTheme.shapes.medium
                )
                .padding(horizontal = Dimens.SectionSpacing),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TransactionRow(
    transaction: WalletTransaction,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.CardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isIncome = transaction.type == TransactionType.Income
            val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
            val iconBackground =
                if (isIncome) AppColors.Success.copy(alpha = 0.12f) else AppColors.Expense.copy(
                    alpha = 0.12f
                )
            val iconColor = if (isIncome) AppColors.Success else AppColors.Expense

            Box(
                modifier = Modifier
                    .height(Dimens.TransactionIconSize)
                    .background(iconBackground, MaterialTheme.shapes.medium)
                    .padding(horizontal = Dimens.MediumSpacing),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Dimens.SectionSpacing)
            ) {
                Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = transaction.date.formatTransactionDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = MoneyFormatter.formatSignedTry(transaction.amount),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (isIncome) AppColors.Success else AppColors.Expense,
                    maxLines = 1
                )
                Text(
                    text = transaction.status.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyTransactionsCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(Dimens.CardPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(Dimens.SectionSpacing))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(Dimens.SmallSpacing))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WalletDashboardLoadedPreview() {
    DigitalWalletDashboardTheme {
        WalletDashboardScreen(
            uiState = WalletDashboardUiState(
                scenario = DashboardScenario.Loaded,
                dashboardState = UiLoadState.Success(sampleDashboard)
            ),
            onEvent = {},
            contentPadding = PaddingValues()
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WalletDashboardEmptyPreview() {
    DigitalWalletDashboardTheme {
        WalletDashboardScreen(
            uiState = WalletDashboardUiState(
                scenario = DashboardScenario.Empty,
                dashboardState = UiLoadState.Success(
                    sampleDashboard.copy(
                        children = emptyList(),
                        recentTransactions = emptyList()
                    )
                )
            ),
            onEvent = {},
            contentPadding = PaddingValues()
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WalletDashboardErrorPreview() {
    DigitalWalletDashboardTheme {
        WalletDashboardScreen(
            uiState = WalletDashboardUiState(
                scenario = DashboardScenario.Error,
                dashboardState = UiLoadState.Error(UiText.Dynamic("Unable to load wallet dashboard. Please try again."))
            ),
            onEvent = {},
            contentPadding = PaddingValues()
        )
    }
}

private val sampleDashboard = WalletDashboard(
    wallet = Wallet(
        id = "wal_29a1f3c8",
        currency = "TRY",
        balance = BigDecimal("1250.75"),
        createdAt = "2025-09-15T10:30:00Z"
    ),
    children = listOf(
        ChildProfile(
            "child_001",
            "Elif",
            "Yılmaz",
            null,
            12,
            "7th Grade",
            BigDecimal("340.00"),
            "Bahçeşehir Koleji"
        ),
        ChildProfile(
            "child_002",
            "Can",
            "Yılmaz",
            null,
            9,
            "4th Grade",
            BigDecimal("125.50"),
            "Bahçeşehir Koleji"
        )
    ),
    recentTransactions = listOf(
        WalletTransaction(
            "txn_a001",
            TransactionType.Expense,
            "cafeteria",
            "School Cafeteria — Elif",
            BigDecimal("-45.00"),
            "TRY",
            "2026-03-28T12:35:00Z",
            "child_001",
            TransactionStatus.Completed
        ),
        WalletTransaction(
            "txn_a002",
            TransactionType.Income,
            "topup",
            "Wallet Top-Up",
            BigDecimal("500.00"),
            "TRY",
            "2026-03-27T09:15:00Z",
            null,
            TransactionStatus.Completed
        )
    )
)
