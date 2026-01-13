package com.fxtradingbot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeHistoryScreen(navController: NavController) {
    var trades by remember { mutableStateOf<List<TradeHistory>>(emptyList()) }
    var filteredTrades by remember { mutableStateOf<List<TradeHistory>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedSymbol by remember { mutableStateOf("ALL") }
    var dateRange by remember { mutableStateOf("LAST_7_DAYS") }

    val filters = listOf("ALL", "PROFITABLE", "LOSING")
    val symbols = listOf("ALL", "EURUSD", "GBPUSD", "USDJPY", "XAUUSD", "AUDUSD")
    val dateRanges = listOf("TODAY", "YESTERDAY", "LAST_7_DAYS", "LAST_30_DAYS", "CUSTOM")

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            delay(1500)
            trades = generateSampleTradeHistory()
            filteredTrades = trades
            isLoading = false
        }
    }

    LaunchedEffect(selectedFilter, selectedSymbol, dateRange, trades) {
        filteredTrades = trades.filter { trade ->
            val matchesFilter = when (selectedFilter) {
                "ALL" -> true
                "PROFITABLE" -> trade.profit > 0
                "LOSING" -> trade.profit <= 0
                else -> true
            }

            val matchesSymbol = selectedSymbol == "ALL" || trade.symbol == selectedSymbol

            val matchesDateRange = when (dateRange) {
                "TODAY" -> trade.exitDate == LocalDate.now().format(DateTimeFormatter.ISO_DATE)
                "YESTERDAY" -> trade.exitDate == LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE)
                "LAST_7_DAYS" -> true // Simplified - would check date range
                "LAST_30_DAYS" -> true // Simplified - would check date range
                else -> true
            }

            matchesFilter && matchesSymbol && matchesDateRange
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trade History") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Export */ }) {
                        Icon(Icons.Default.Download, contentDescription = "Export")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filters Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Result Filter
                    Text("Result:", fontWeight = FontWeight.Medium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        filters.forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter) }
                            )
                        }
                    }

                    // Symbol Filter
                    Text("Symbol:", fontWeight = FontWeight.Medium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        symbols.forEach { symbol ->
                            FilterChip(
                                selected = selectedSymbol == symbol,
                                onClick = { selectedSymbol = symbol },
                                label = { Text(symbol) }
                            )
                        }
                    }

                    // Date Range Filter
                    Text("Date Range:", fontWeight = FontWeight.Medium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        dateRanges.forEach { range ->
                            FilterChip(
                                selected = dateRange == range,
                                onClick = { dateRange = range },
                                label = { Text(range.replace("_", " ")) }
                            )
                        }
                    }
                }
            }

            // Summary Stats
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TradeStat("Total Trades", "${filteredTrades.size}")
                    val totalProfit = filteredTrades.sumOf { it.profit }
                    TradeStat(
                        "Total P&L",
                        "${if (totalProfit >= 0) "+" else ""}$${"%.2f".format(totalProfit)}",
                        color = if (totalProfit >= 0) Color.Green else Color.Red
                    )
                    val winRate = if (filteredTrades.isNotEmpty()) {
                        (filteredTrades.count { it.profit > 0 }.toDouble() / filteredTrades.size) * 100
                    } else 0.0
                    TradeStat("Win Rate", "${"%.1f".format(winRate)}%")
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredTrades.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.List,
                            contentDescription = "No trades",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No trades found", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Try adjusting your filters")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(filteredTrades) { trade ->
                        TradeHistoryItem(trade = trade)
                    }
                }
            }
        }
    }
}

@Composable
fun TradeHistoryItem(trade: TradeHistory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (trade.profit > 0)
                Color(0xFF4CAF50).copy(alpha = 0.1f)
            else Color(0xFFF44336).copy(alpha = 0.1f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "${trade.symbol} • ${trade.type}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "ID: ${trade.positionId} • ${trade.volume} lot",
                        fontSize = 12.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${if (trade.profit > 0) "+" else ""}$${"%.2f".format(trade.profit)}",
                        fontWeight = FontWeight.Bold,
                        color = if (trade.profit > 0) Color.Green else Color.Red
                    )
                    Text(
                        trade.exitDate,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Trade Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TradeDetail("Entry", trade.entryPrice.toDec(5))
                TradeDetail("Exit", trade.exitPrice.toDec(5))
                TradeDetail("Duration", "${trade.durationMinutes} min")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Additional Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TradeDetail("Commission", "$${"%.2f".format(trade.commission)}")
                TradeDetail("Swap", "$${"%.2f".format(trade.swap)}")
                TradeDetail(
                    "SL/TP",
                    "${trade.stopLoss?.toDec(5) ?: "N/A"}/${trade.takeProfit?.toDec(5) ?: "N/A"}"
                )
            }

            // Comment
            trade.comment?.let { comment ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Comment: $comment",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun TradeDetail(label: String, value: String) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun TradeStat(label: String, value: String, color: Color = Color.Unspecified) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp)
        Text(
            value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = color
        )
    }
}

@Composable
fun FilterChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) {
    InputChip(
        selected = selected,
        onClick = onClick,
        label = label,
        colors = InputChipDefaults.inputChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White
        )
    )
}

data class TradeHistory(
    val positionId: Long,
    val symbol: String,
    val type: String,
    val volume: Double,
    val entryPrice: Double,
    val exitPrice: Double,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double,
    val commission: Double,
    val swap: Double,
    val entryDate: String,
    val exitDate: String,
    val durationMinutes: Long,
    val comment: String?
)

// Generate sample trade history
fun generateSampleTradeHistory(): List<TradeHistory> {
    return listOf(
        TradeHistory(1001, "EURUSD", "BUY", 0.1, 1.0820, 1.0850, 1.0800, 1.0870, 30.0, 1.5, 0.2, "2024-01-15", "2024-01-15", 180, "Scalping trade"),
        TradeHistory(1002, "GBPUSD", "SELL", 0.05, 1.2720, 1.2680, 1.2750, 1.2650, 20.0, 0.8, 0.1, "2024-01-14", "2024-01-14", 240, "Swing trade"),
        TradeHistory(1003, "XAUUSD", "BUY", 0.02, 1975.0, 1985.0, 1965.0, 1995.0, 20.0, 2.0, 0.0, "2024-01-13", "2024-01-13", 360, "Gold hedge"),
        TradeHistory(1004, "USDJPY", "BUY", 0.08, 148.00, 147.80, 147.50, 148.50, -16.0, 1.2, 0.1, "2024-01-12", "2024-01-12", 120, "Breakout failed"),
        TradeHistory(1005, "AUDUSD", "SELL", 0.1, 0.6600, 0.6580, 0.6620, 0.6570, 20.0, 1.0, 0.2, "2024-01-11", "2024-01-11", 90, "News trade"),
        TradeHistory(1006, "EURUSD", "BUY", 0.15, 1.0800, 1.0830, 1.0780, 1.0850, 45.0, 2.3, 0.3, "2024-01-10", "2024-01-10", 200, null),
        TradeHistory(1007, "GBPUSD", "BUY", 0.07, 1.2650, 1.2670, 1.2620, 1.2700, 14.0, 1.1, 0.1, "2024-01-09", "2024-01-09", 150, "Retest trade")
    )
}

//fun Double.format(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)
fun Double.toDec(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)