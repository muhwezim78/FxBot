package com.fxtradingbot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoTradeScreen(navController: NavController) {
    var autoTradeStatus by remember { mutableStateOf(AutoTradeStatus()) }
    var isAutoTrading by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var settings by remember { mutableStateOf(AutoTradeSettings()) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        // Load initial data
        coroutineScope.launch {
            delay(1000)
            autoTradeStatus = AutoTradeStatus(
                isRunning = false,
                totalTradesToday = 12,
                profitableTrades = 8,
                losingTrades = 4,
                totalProfit = 450.50,
                dailyProfit = 120.75,
                dailyLoss = 25.50,
                activePositions = 3,
                maxDailyLossReached = false
            )
            settings = UIAutoTradeSettings(
                maxTradesPerDay = 20,
                maxRiskPerTrade = 2.0,
                symbols = listOf("EURUSD", "GBPUSD", "USDJPY"),
                minGrade = "B",
                maxDailyLoss = 500.0,
                enabledTimeframes = listOf("H1", "H4")
            )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Auto Trading") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            )
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Status Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (autoTradeStatus.isRunning)
                        Color(0xFF4CAF50).copy(alpha = 0.2f)
                    else Color(0xFFF44336).copy(alpha = 0.2f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (autoTradeStatus.isRunning) "AUTO TRADING ACTIVE" else "AUTO TRADING INACTIVE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (autoTradeStatus.isRunning) Color.Green else Color.Red
                            )
                            Text(
                                if (autoTradeStatus.isRunning) "System is actively trading" else "System is paused",
                                fontSize = 12.sp
                            )

                        Switch(
                            checked = isAutoTrading,
                            onCheckedChange = {
                                isAutoTrading = it
                                isLoading = true
                                coroutineScope.launch {
                                    delay(1000) // Simulate API call
                                    autoTradeStatus = autoTradeStatus.copy(isRunning = it)
                                    isLoading = false
                        )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Performance Metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PerformanceMetric("Today", "${autoTradeStatus.totalTradesToday}")
                        PerformanceMetric("Profit", "+$${autoTradeStatus.dailyProfit}")
                        PerformanceMetric("Loss", "-$${autoTradeStatus.dailyLoss}")
                        PerformanceMetric("Active", "${autoTradeStatus.activePositions}")

            // Settings Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Max Trades Per Day
                    SettingItem(
                        icon = Icons.Default.Speed,
                        title = "Max Trades Per Day",
                        value = "${settings.maxTradesPerDay}",
                        onEdit = { /* Edit dialog */ }
                    )

                    // Max Risk Per Trade
                    SettingItem(
                        icon = Icons.Default.Warning,
                        title = "Max Risk Per Trade",
                        value = "${settings.maxRiskPerTrade}%",
                        onEdit = { /* Edit dialog */ }
                    )

                    // Minimum Grade
                    SettingItem(
                        icon = Icons.Default.Grade,
                        title = "Minimum Grade",
                        value = settings.minGrade,
                        onEdit = { /* Edit dialog */ }
                    )

                    // Max Daily Loss
                    SettingItem(
                        icon = Icons.Default.AttachMoney,
                        title = "Max Daily Loss",
                        value = "$${settings.maxDailyLoss}",
                        onEdit = { /* Edit dialog */ }
                    )

                    // Symbols
                    SettingItem(
                        icon = Icons.Default.List,
                        title = "Trading Symbols",
                        value = settings.symbols.joinToString(", "),
                        onEdit = { /* Edit dialog */ }
                    )

                    // Timeframes
                    SettingItem(
                        icon = Icons.Default.Schedule,
                        title = "Enabled Timeframes",
                        value = settings.enabledTimeframes.joinToString(", "),
                        onEdit = { /* Edit dialog */ }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { /* Save settings */ },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save Settings")

            // Recent Activity
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recent Activity", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulate activity log
                    listOf(
                        "10:30 - BUY EURUSD @ 1.0850 (Auto)",
                        "09:45 - SELL GBPUSD @ 1.2710 (Auto)",
                        "08:20 - BUY XAUUSD @ 1975.0 (Auto)",
                        "Yesterday - Closed USDJPY +$45.50"
                    ).forEach { log ->
                        ActivityLogItem(log)

            // Statistics Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Statistics", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    val winRate = if (autoTradeStatus.totalTradesToday > 0) {
                        (autoTradeStatus.profitableTrades.toDouble() / autoTradeStatus.totalTradesToday) * 100
                    } else 0.0

                    StatItem("Total Trades Today", "${autoTradeStatus.totalTradesToday}")
                    StatItem("Profitable Trades", "${autoTradeStatus.profitableTrades}")
                    StatItem("Losing Trades", "${autoTradeStatus.losingTrades}")
                    StatItem("Win Rate", "${winRate.format(1)}%")
                    StatItem("Total Profit", "+$${autoTradeStatus.totalProfit}")



@Composable
fun SettingItem(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, onEdit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = title, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title)
                Text(value, fontSize = 12.sp, color = Color.Gray)
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = "Edit")

@Composable
fun ActivityLogItem(log: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .align(Alignment.CenterVertically)
                .background(Color.Gray, shape = MaterialTheme.shapes.small)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(log, fontSize = 14.sp)

@Composable
fun StatItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value, fontWeight = FontWeight.Medium)

// Data classes
data class AutoTradeStatus(
    val isRunning: Boolean = false,
    val totalTradesToday: Int = 0,
    val profitableTrades: Int = 0,
    val losingTrades: Int = 0,
    val totalProfit: Double = 0.0,
    val dailyProfit: Double = 0.0,
    val dailyLoss: Double = 0.0,
    val activePositions: Int = 0,
    val maxDailyLossReached: Boolean = false
)

data class UIAutoTradeSettings(
    val maxTradesPerDay: Int = 10,
    val maxRiskPerTrade: Double = 1.0,
    val symbols: List<String> = emptyList(),
    val minGrade: String = "B",
    val maxDailyLoss: Double = 200.0,
    val enabledTimeframes: List<String> = listOf("H1", "H4")
)
