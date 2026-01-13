package com.fxtradingbot.ui.screens

import androidx.compose.foundation.layout.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    var apiUrl by remember { mutableStateOf("http://localhost:8000") }
    var apiKey by remember { mutableStateOf("") }
    var riskPercent by remember { mutableStateOf(1.0f) }
    var maxDailyLoss by remember { mutableStateOf(200.0f) }
    var darkTheme by remember { mutableStateOf(true) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var soundEnabled by remember { mutableStateOf(false) }
    var autoRefresh by remember { mutableStateOf(true) }
    var refreshInterval by remember { mutableStateOf(30) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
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
                .verticalScroll(rememberScrollState())
        ) {
            // API Settings
            SettingsSection(title = "API Configuration") {
                SettingsTextField(
                    label = "API URL",
                    value = apiUrl,
                    onValueChange = { apiUrl = it },
                    icon = Icons.Default.Link
                )
                SettingsTextField(
                    label = "API Key",
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    icon = Icons.Default.Key,
                    isPassword = true
                )
            }

            // Trading Settings
            SettingsSection(title = "Trading Settings") {
                SettingsSlider(
                    label = "Risk per Trade (%)",
                    value = riskPercent,
                    onValueChange = { riskPercent = it },
                    range = 0.1f..5f,
                    icon = Icons.Default.Warning
                )
                SettingsSlider(
                    label = "Max Daily Loss ($)",
                    value = maxDailyLoss,
                    onValueChange = { maxDailyLoss = it },
                    range = 50f..1000f,
                    icon = Icons.Default.AttachMoney
                )
            }

            // Display Settings
            SettingsSection(title = "Display Settings") {
                SettingsSwitch(
                    label = "Dark Theme",
                    checked = darkTheme,
                    onCheckedChange = { darkTheme = it },
                    icon = Icons.Default.DarkMode
                )
                SettingsSwitch(
                    label = "Auto Refresh",
                    checked = autoRefresh,
                    onCheckedChange = { autoRefresh = it },
                    icon = Icons.Default.Refresh
                )
                if (autoRefresh) {
                    SettingsSlider(
                        label = "Refresh Interval (seconds)",
                        value = refreshInterval.toFloat(),
                        onValueChange = { refreshInterval = it.toInt() },
                        range = 5f..120f,
                        icon = Icons.Default.Schedule
                    )
                }
            }

            // Notification Settings
            SettingsSection(title = "Notifications") {
                SettingsSwitch(
                    label = "Enable Notifications",
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it },
                    icon = Icons.Default.Notifications
                )
                if (notificationsEnabled) {
                    SettingsSwitch(
                        label = "Sound Alerts",
                        checked = soundEnabled,
                        onCheckedChange = { soundEnabled = it },
                        icon = Icons.Default.VolumeUp
                    )
                }
            }

            // Account Actions
            SettingsSection(title = "Account Actions") {
                SettingsButton(
                    label = "Clear Cache",
                    onClick = { /* Clear cache */ },
                    icon = Icons.Default.Delete,
                    color = Color.Red
                )
                SettingsButton(
                    label = "Reset to Defaults",
                    onClick = { /* Reset */ },
                    icon = Icons.Default.Restore,
                    color = Color(0xFFFF9800)
                )
                SettingsButton(
                    label = "Log Out",
                    onClick = { /* Log out */ },
                    icon = Icons.Default.Logout,
                    color = Color(0xFFF44336)
                )
            }

            // App Info
            SettingsSection(title = "App Information") {
                SettingsInfoItem(
                    label = "Version",
                    value = "1.0.0",
                    icon = Icons.Default.Info
                )
                SettingsInfoItem(
                    label = "Build Date",
                    value = "2024-01-15",
                    icon = Icons.Default.DateRange
                )
                SettingsInfoItem(
                    label = "Developer",
                    value = "FX Trading Team",
                    icon = Icons.Default.Person
                )
            }

            // Save Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { /* Save settings */ },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Settings")
                }
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
fun SettingsTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPassword: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation()
            else androidx.compose.ui.text.input.VisualTransformation.None
        )
    }
}

@Composable
fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SettingsSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = range,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("${"%.1f".format(value)}", minLines = 1)
        }
    }
}

@Composable
fun SettingsButton(
    label: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = MaterialTheme.colorScheme.primary
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color
        )
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
fun SettingsInfoItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label)
        }
        Text(value, fontWeight = FontWeight.Medium)
    }
}