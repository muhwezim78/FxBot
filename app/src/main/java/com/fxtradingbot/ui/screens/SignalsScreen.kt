package com.fxtradingbot.ui.screens

import androidx.compose.foundation.layout.*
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
fun SignalsScreen(navController: NavController) {
    var signals by remember { mutableStateOf<List<TradingSignal>>(emptyList()) }
    var filteredSignals by remember { mutableStateOf<List<TradingSignal>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }

    val filters = listOf("ALL", "BUY", "SELL", "STRONG", "A", "B", "C")

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            delay(1500) // Simulate API call
            signals = generateSampleSignals()
            filteredSignals = signals
            isLoading = false
        }
    }

    LaunchedEffect(selectedFilter, searchQuery, signals) {
        filteredSignals = signals.filter { signal ->
            val matchesFilter = when (selectedFilter) {
                "ALL" -> true
                "BUY" -> signal.type.contains("BUY", ignoreCase = true)
                "SELL" -> signal.type.contains("SELL", ignoreCase = true)
                "STRONG" -> signal.strength >= 0.8
                else -> signal.grade == selectedFilter
            }

            val matchesSearch = searchQuery.isEmpty() ||
                    signal.symbol.contains(searchQuery, ignoreCase = true) ||
                    signal.type.contains(searchQuery, ignoreCase = true)

            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trading Signals") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Refresh */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Auto trade setup */ },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "Auto Trade") },
                text = { Text("Auto Trade") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filter and Search
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Search
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search symbols...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filter Chips
                    Text("Filter:", fontWeight = FontWeight.Medium)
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
                }
            }

            // Signals List
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (filteredSignals.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "No signals",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No signals found", fontSize = 18.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(filteredSignals) { signal ->
                        SignalCard(signal = signal)
                    }
                }
            }
        }
    }
}

@Composable
fun SignalCard(signal: TradingSignal) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (signal.type) {
                "STRONG_BUY" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                "BUY" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                "STRONG_SELL" -> Color(0xFFF44336).copy(alpha = 0.2f)
                "SELL" -> Color(0xFFF44336).copy(alpha = 0.1f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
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
                        signal.symbol,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "${signal.type.replace("_", " ")} • ${signal.timeframe}",
                        fontSize = 12.sp
                    )
                }

                // Grade Badge
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when (signal.grade) {
                        "A" -> Color.Green
                        "B" -> Color(0xFFFF9800)
                        "C" -> Color.Yellow
                        else -> Color.Gray
                    }
                ) {
                    Text(
                        signal.grade,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Signal Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SignalDetail("Strength", "${(signal.strength * 100).toInt()}%")
                SignalDetail("Price", signal.price.format(5))
                SignalDetail("Time", signal.time)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { /* View Details */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Details")
                }

                Button(
                    onClick = { /* Execute Trade */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (signal.type) {
                            "BUY", "STRONG_BUY" -> Color.Green
                            "SELL", "STRONG_SELL" -> Color.Red
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                ) {
                    Text(if (signal.type.contains("BUY")) "BUY" else "SELL")
                }
            }

            // Suggested SL/TP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SignalSuggestion("SL", signal.slSuggestion)
                SignalSuggestion("TP", signal.tpSuggestion)
            }
        }
    }
}

@Composable
fun SignalDetail(label: String, value: String) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SignalSuggestion(type: String, value: Double?) {
    Column {
        Text(type, fontSize = 12.sp, color = Color.Gray)
        Text(
            value?.format(5) ?: "N/A",
            fontWeight = FontWeight.Medium,
            color = if (value != null) MaterialTheme.colorScheme.primary else Color.Gray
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

// Generate sample signals
fun generateSampleSignals(): List<TradingSignal> {
    return listOf(
        TradingSignal("EURUSD", "H1", "STRONG_BUY", 0.92, "A", 1.0850, 1.0820, 1.0900, "10:30"),
        TradingSignal("GBPUSD", "H4", "BUY", 0.78, "B", 1.2700, 1.2675, 1.2775, "09:15"),
        TradingSignal("USDJPY", "D1", "STRONG_SELL", 0.88, "A", 148.50, 149.00, 147.00, "Yesterday"),
        TradingSignal("AUDUSD", "H1", "SELL", 0.65, "C", 0.6580, 0.6600, 0.6550, "11:45"),
        TradingSignal("XAUUSD", "H4", "BUY", 0.85, "B", 1980.0, 1970.0, 2000.0, "08:20"),
        TradingSignal("USDCAD", "D1", "STRONG_BUY", 0.95, "A", 1.3500, 1.3475, 1.3600, "Yesterday"),
        TradingSignal("EURGBP", "H1", "SELL", 0.72, "B", 0.8540, 0.8560, 0.8500, "12:10"),
        TradingSignal("EURJPY", "H4", "BUY", 0.81, "B", 161.20, 160.80, 162.50, "07:45")
    )
}

data class TradingSignal(
    val symbol: String,
    val timeframe: String,
    val type: String,
    val strength: Double,
    val grade: String,
    val price: Double,
    val slSuggestion: Double?,
    val tpSuggestion: Double?,
    val time: String
)