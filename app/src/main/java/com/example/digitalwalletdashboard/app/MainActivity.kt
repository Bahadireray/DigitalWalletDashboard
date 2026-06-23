package com.example.digitalwalletdashboard.app

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.digitalwalletdashboard.app.navigation.AppNavigation
import com.example.digitalwalletdashboard.ui.theme.DigitalWalletDashboardTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DigitalWalletDashboardTheme {
                AppNavigation()
            }
        }
    }
}
