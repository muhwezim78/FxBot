package com.fxtradingbot.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fxtradingbot.ui.screens.*
import com.fxtradingbot.ui.theme.FxTradingBotTheme
import com.fxtradingbot.api.FXTradingBotApiClient
import com.fxtradingbot.repository.TradingBotRepository
import com.fxtradingbot.createHttpClient

class MainActivity : ComponentActivity() {
    private lateinit var content: () -> Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FxTradingBotTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val httpClient = createHttpClient()
                    val apiClient = FXTradingBotApiClient(httpClient = httpClient)
                    val repository = TradingBotRepository(apiClient)
                    TradingBotApp(repository)
                }
            }
        }
    }
}

@Composable
fun TradingBotApp(repository: TradingBotRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(navController = navController, repository = repository)
        }
        composable("account") {
            AccountScreen(navController = navController)
        }
        composable("positions") {
            PositionsScreen(navController = navController)
        }
        composable("market") {
            MarketScreen(navController = navController)
        }
        composable("signals") {
            SignalsScreen(navController = navController)
        }
        composable("trades") {
            TradeHistoryScreen(navController = navController)
        }
        composable("autotrade") {
            AutoTradeScreen(navController = navController)
        }
        composable("settings") {
            SettingsScreen(navController = navController)
        }
    }
}