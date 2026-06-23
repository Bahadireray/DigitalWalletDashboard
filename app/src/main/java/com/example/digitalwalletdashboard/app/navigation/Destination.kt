package com.example.digitalwalletdashboard.app.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Destination {
    @Serializable
    data object Wallet : Destination()

    @Serializable
    data object Activity : Destination()

    @Serializable
    data object Profile : Destination()
}
