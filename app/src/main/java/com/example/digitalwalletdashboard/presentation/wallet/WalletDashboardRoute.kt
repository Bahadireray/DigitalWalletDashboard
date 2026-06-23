package com.example.digitalwalletdashboard.presentation.wallet

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.digitalwalletdashboard.core.ui.components.CollectUiMessages

@Composable
fun WalletDashboardRoute(
    viewModel: WalletDashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    CollectUiMessages(
        messages = viewModel.messages,
        snackbarHostState = snackbarHostState
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        WalletDashboardScreen(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            contentPadding = innerPadding
        )
    }
}
