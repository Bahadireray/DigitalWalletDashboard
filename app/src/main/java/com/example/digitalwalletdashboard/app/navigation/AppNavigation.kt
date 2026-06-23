package com.example.digitalwalletdashboard.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.digitalwalletdashboard.R

private data class TopLevelNavItem(
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val destination: Destination
)

private val topLevelNavItems = listOf(
    TopLevelNavItem(
        labelRes = R.string.wallet,
        icon = Icons.Default.AccountBalanceWallet,
        destination = Destination.Wallet
    ),
    TopLevelNavItem(
        labelRes = R.string.activity,
        icon = Icons.Default.ReceiptLong,
        destination = Destination.Activity
    ),
    TopLevelNavItem(
        labelRes = R.string.profile,
        icon = Icons.Default.Person,
        destination = Destination.Profile
    )
)

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar {
                topLevelNavItems.forEach { item ->
                    val selected = when (item.destination) {
                        Destination.Wallet -> currentDestination?.hasRoute<Destination.Wallet>() == true
                        Destination.Activity -> currentDestination?.hasRoute<Destination.Activity>() == true
                        Destination.Profile -> currentDestination?.hasRoute<Destination.Profile>() == true
                    }

                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigateTopLevel(item.destination) },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = stringResource(item.labelRes)
                            )
                        },
                        label = { Text(text = stringResource(item.labelRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            navController = navController,
            modifier = Modifier.then(modifier).padding(innerPadding)
        )
    }
}

private fun NavHostController.navigateTopLevel(destination: Destination) {
    navigate(destination) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
