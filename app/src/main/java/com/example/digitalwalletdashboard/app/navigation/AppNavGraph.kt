package com.example.digitalwalletdashboard.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.digitalwalletdashboard.presentation.placeholder.PlaceholderRoute
import com.example.digitalwalletdashboard.presentation.wallet.WalletDashboardRoute

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Wallet,
        modifier = modifier
    ) {
        composable<Destination.Wallet> {
            WalletDashboardRoute()
        }

        composable<Destination.Activity> {
            PlaceholderRoute()
        }

        composable<Destination.Profile> {
            PlaceholderRoute()
        }
    }
}
