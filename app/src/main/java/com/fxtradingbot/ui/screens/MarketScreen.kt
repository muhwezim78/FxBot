package com.fxtradingbot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun MarketScreen(navController: NavController) {
    var selectedSymbol by remember { mutableStateOf("EURUSD") }
    var selectedTimeframe by remember { mutableStateOf("H1") }
    var marketData by remember { mutableStateOf<List<MarketData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }

    val symbols = listOf("EURUSD", "GBPUSD", "USDJPY", "AUDUSD", "USDCAD", "XAUUSD")
    val timeframes = listOf("M1", "M5", "M15", "H1", "H4", "D1")

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedSymbol, selectedTimeframe) {
        isLoading = true
        // Simulate API call
        coroutineScope.launch {
            delay(1000)
            marketData = generateMarketData(selectedSymbol)
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Market Data") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            // Symbol and Timeframe Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Symbol Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = selectedSymbol,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Symbol") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            symbols.forEach { symbol ->
                                DropdownMenuItem(
                                    text = { Text(symbol) },
                                    onClick = {
                                        selectedSymbol = symbol
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Timeframe Dropdown
                Box(modifier = Modifier.weight(1f)) {
                    var expanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        TextField(
                            value = selectedTimeframe,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Timeframe") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            timeframes.forEach { tf ->
                                DropdownMenuItem(
                                    text = { Text(tf) },
                                    onClick = {
                                        selectedTimeframe = tf
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Market Data Display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "$selectedSymbol - $selectedTimeframe",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        // Price Summary
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PriceInfo("Open", marketData.firstOrNull()?.open ?: 0.0)
                            PriceInfo("High", marketData.maxOfOrNull { it.high } ?: 0.0)
                            PriceInfo("Low", marketData.minOfOrNull { it.low } ?: 0.0)
                            PriceInfo("Close", marketData.lastOrNull()?.close ?: 0.0)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Candlestick List (simplified)
                        Text("Recent Candles", fontWeight = FontWeight.Bold)
                        LazyColumn(
                            modifier = Modifier.height(300.dp)
                        ) {
                            items(marketData.take(20)) { candle ->
                                CandleItem(candle)
                            }
                        }
                    }
                }
            }

            // Quick Analysis
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Quick Analysis", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    val signal = analyzeMarketData(marketData)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            when (signal) {
                                "BUY" -> Icons.Default.ShowChart
                                "SELL" -> Icons.Default.ShowChart
                                else -> Icons.Default.ShowChart
                            },
                            contentDescription = "Signal",
                            tint = when (signal) {
                                "BUY" -> Color.Green
                                "SELL" -> Color.Red
                                else -> Color.Gray
                            }
                        )
                        Text("Signal: $signal", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun PriceInfo(label: String, value: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp)
        Text(value.format(5), fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CandleItem(candle: MarketData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(candle.time, fontSize = 12.sp)

        // Simplified candle visualization
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(candle.open.format(5), fontSize = 12.sp)
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(20.dp)
                    .background(
                        if (candle.close > candle.open) Color.Green
                        else Color.Red
                    )
            )
            Text(candle.close.format(5), fontSize = 12.sp)
        }

        val change = ((candle.close - candle.open) / candle.open * 100)
        Text(
            "${if (change >= 0) "+" else ""}${change.format(2)}%",
            color = if (change >= 0) Color.Green else Color.Red,
            fontSize = 12.sp
        )
    }
}

// Helper functions
fun analyzeMarketData(data: List<MarketData>): String {
    if (data.size < 2) return "NEUTRAL"
    val last = data.last()
    val prev = data[data.size - 2]
    return when {
        last.close > prev.close && last.close > last.open -> "BUY"
        last.close < prev.close && last.close < last.open -> "SELL"
        else -> "NEUTRAL"
    }
}

// Generate sample data
fun generateMarketData(symbol: String): List<MarketData> {
    val basePrice = when (symbol) {
        "EURUSD" -> 1.0850
        "GBPUSD" -> 1.2700
        "USDJPY" -> 148.50
        "AUDUSD" -> 0.6580
        "USDCAD" -> 1.3500
        "XAUUSD" -> 1980.0
        else -> 1.0000
    }

    return List(50) { i ->
        val open = basePrice + (Math.random() * 0.01 - 0.005)
        val close = open + (Math.random() * 0.02 - 0.01)
        val high = maxOf(open, close) + Math.random() * 0.005
        val low = minOf(open, close) - Math.random() * 0.005
        MarketData(
            time = "${i + 1}:00",
            open = open,
            high = high,
            low = low,
            close = close
        )
    }
}

data class MarketData(
    val time: String,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double
)