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
import com.fxtradingbot.model.Position

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PositionsScreen(navController: NavController) {
    var positions by remember { mutableStateOf<List<Position>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var totalProfit by remember { mutableStateOf(0.0) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        coroutineScope.launch {
            delay(1000) // Simulate API call
            // Using dummy data that matches the shared model structure
            positions = listOf(
                Position(1, "EURUSD", "BUY", 0.1, 1.0850, 1.0875, 1.0820, 1.0900, 25.0, 1.5, 0.0, "10:30 AM", "Scalping"),
                Position(2, "GBPUSD", "SELL", 0.05, 1.2700, 1.2680, 1.2725, 1.2675, 20.0, 0.8, 0.0, "09:45 AM", "Swing"),
                Position(3, "XAUUSD", "BUY", 0.02, 1980.0, 1985.0, 1970.0, 2000.0, 100.0, 2.0, 0.0, "08:20 AM", "Hedge"),
                Position(4, "USDJPY", "BUY", 0.08, 148.50, 148.75, 148.00, 149.00, 20.0, 1.2, 0.0, "Yesterday", null)
            )
            totalProfit = positions.sumOf { it.profit }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Open Positions") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Refresh */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = { /* Filter */ }) {
                        Icon(Icons.Default.List, contentDescription = "Filter")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("market") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Position")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Positions", fontSize = 12.sp)
                            Text("${positions.size}", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total P&L", fontSize = 12.sp)
                            Text(
                                "${if (totalProfit >= 0) "+" else ""}$${"%.2f".format(totalProfit)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = if (totalProfit >= 0) Color.Green else Color.Red
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (positions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.List, // Changed from Wallet to List to be safe
                            contentDescription = "No positions",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No open positions", fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Open your first position from the Market screen")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { navController.navigate("market") }) {
                            Text("Go to Market")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(positions) { position ->
                        PositionItem(position = position)
                    }
                }
            }
        }
    }
}

@Composable
fun PositionItem(position: Position) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (position.profit >= 0)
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
                        position.symbol,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "${position.type} • ${position.volume} lot",
                        fontSize = 12.sp
                    )
                }

                // Profit/Loss
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "${if (position.profit >= 0) "+" else ""}$${"%.2f".format(position.profit)}",
                        fontWeight = FontWeight.Bold,
                        color = if (position.profit >= 0) Color.Green else Color.Red
                    )
                    val changePercent = ((position.current_price - position.entry_price) / position.entry_price * 100)
                    Text(
                        "${if (changePercent >= 0) "+" else ""}${"%.2f".format(changePercent)}%",
                        fontSize = 12.sp,
                        color = if (changePercent >= 0) Color.Green else Color.Red
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PositionDetail("Entry", position.entry_price.forma(5))
                PositionDetail("Current", position.current_price.forma(5))
                PositionDetail("Open Time", position.open_time)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // SL/TP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PositionDetail(
                    "SL",
                    position.sl?.forma(5) ?: "N/A",
                    color = Color.Red
                )
                PositionDetail(
                    "TP",
                    position.tp?.forma(5) ?: "N/A",
                    color = Color.Green
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { /* Modify position */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Modify")
                }

                Button(
                    onClick = { /* Close position */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Close")
                }
            }

            // Comment
            position.comment?.let { comment ->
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
fun PositionDetail(label: String, value: String, color: Color = Color.Unspecified) {
    Column {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

//fun Double.format(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)
fun Double.forma(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)