package com.fxtradingbot.ui.screens

import com.fxtradingbot.model.AccountSummary
import com.fxtradingbot.model.Position
import com.fxtradingbot.repository.TradingBotRepository

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, repository: TradingBotRepository) {
    val coroutineScope = rememberCoroutineScope()
    var accountInfo by remember { mutableStateOf<AccountSummary?>(null) }
    var positions by remember { mutableStateOf<List<Position>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            accountInfo = repository.getAccountInfo()
            positions = repository.getAllPositions()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FX Trading Bot") },
                actions = {
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            BottomNavigationBar(navController)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {`r`n                        CircularProgressIndicator()`r`n                    }
                } else {
                    // Account Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Account Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Balance", "${accountInfo?.balance?.formatCurrency()}")
                            InfoRow("Equity", "${accountInfo?.equity?.formatCurrency()}")
                            InfoRow("Margin", "${accountInfo?.margin?.formatCurrency()}")
                            InfoRow("Free Margin", "${accountInfo?.free_margin?.formatCurrency()}")
                            InfoRow("Margin Level", "${accountInfo?.margin_level?.toDecimal(2)}%")
                        }
                    }
                }
            }

            item {
                // Quick Actions
                Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        icon = Icons.Default.ShowChart,
                        label = "Market",
                        onClick = { navController.navigate("market") }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Notifications,
                        label = "Signals",
                        onClick = { navController.navigate("signals") }
                    )
                    QuickActionButton(
                        icon = Icons.Default.AutoAwesome,
                        label = "Auto Trade",
                        onClick = { navController.navigate("autotrade") }
                    )
                }
            }

            item {
                // Open Positions
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Open Positions (${positions.size})", fontWeight = FontWeight.Bold)
                            TextButton(onClick = { navController.navigate("positions") }) {
                                Text("View All")
                            }
                        }

                        positions.take(3).forEach { position ->
                            PositionItem(position = position)
                        }

                        if (positions.isEmpty()) {
                            Text("No open positions", modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            item {
                // Performance Summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Today's Performance", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PerformanceMetrics("Trades", "5")
                            PerformanceMetrics("Win Rate", "60%")
                            PerformanceMetrics("P&L", "+$250")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun QuickActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.weight(1f),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 12.sp)
        }
    }
}

@Composable
fun PositionItem(position: Position) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (position.profit >= 0) Color(0xFF4CAF50).copy(alpha = 0.2f)
            else Color(0xFFF44336).copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(position.symbol, fontWeight = FontWeight.Bold)
                Text("${position.type} ${position.volume} @ ${position.entry_price}")
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${position.current_price}", fontWeight = FontWeight.Medium)
                Text(
                    "${if (position.profit >= 0) "+" else ""}$${position.profit}",
                    color = if (position.profit >= 0) Color.Green else Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PerformanceMetrics(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
            label = { Text("Dashboard") },
            selected = true,
            onClick = { navController.navigate("dashboard") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccountBalance, contentDescription = "Account") },
            label = { Text("Account") },
            onClick = { navController.navigate("account") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.ShowChart, contentDescription = "Market") },
            label = { Text("Market") },
            onClick = { navController.navigate("market") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Trades") },
            label = { Text("Trades") },
            onClick = { navController.navigate("trades") }
        )
    }
}
//fun Double.format(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)
fun Double.toDecimal(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)
