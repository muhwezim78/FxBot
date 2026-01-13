package com.fxtradingbot.service

import com.fxtradingbot.model.*
import com.fxtradingbot.repository.TradingBotRepository
import kotlinx.coroutines.*
import java.time.LocalDateTime
import kotlin.math.abs

class TradingService(private val repository: TradingBotRepository) {

    private var monitoringJob: Job? = null
    private var isMonitoring = false

    // Risk Management Service
    suspend fun calculatePositionSizeWithRiskManagement(
        symbol: String,
        signalStrength: Double,
        accountBalance: Double
    ): Double {
        // Get account info
        val accountInfo = repository.getAccountInfo()

        // Calculate risk based on signal strength
        val baseRiskPercent = when {
            signalStrength >= 0.9 -> 2.0
            signalStrength >= 0.7 -> 1.5
            signalStrength >= 0.5 -> 1.0
            else -> 0.5
        }

        // Adjust for current drawdown
        val equityRatio = accountInfo.equity / accountInfo.balance
        val riskMultiplier = when {
            equityRatio < 0.9 -> 0.5  // Reduce risk during drawdown
            equityRatio < 0.95 -> 0.75
            else -> 1.0
        }

        val finalRiskPercent = baseRiskPercent * riskMultiplier

        // For demonstration, using fixed stop loss
        val stopLossPips = 20.0

        val lotCalculation = repository.calculateOptimalLotSize(
            symbol = symbol,
            stopLossPips = stopLossPips,
            riskPercent = finalRiskPercent
        )

        return lotCalculation.calculated_lot
    }

    // Signal Processing Service
    suspend fun processSignal(signal: Signal): TradeExecutionRequest? {
        // Check if we already have a position for this symbol
        val positions = repository.getAllPositions()
        val existingPosition = positions.find { it.symbol == signal.symbol }

        if (existingPosition != null) {
            println("Already have position for ${signal.symbol}, skipping")
            return null
        }

        // Get account info for risk calculation
        val accountInfo = repository.getAccountInfo()

        // Calculate position size
        val lotSize = calculatePositionSizeWithRiskManagement(
            symbol = signal.symbol,
            signalStrength = signal.strength,
            accountBalance = accountInfo.balance
        )

        // Determine action based on signal type
        val action = when (signal.signal_type) {
            "buy", "strong_buy" -> "buy"
            "sell", "strong_sell" -> "sell"
            else -> return null
        }

        // Use suggested stop loss and take profit if available
        val slPips = signal.sl_suggestion ?: 20.0
        val tpPips = signal.tp_suggestion ?: 40.0

        return TradeExecutionRequest(
            symbol = signal.symbol,
            action = action,
            lot_size = lotSize,
            sl_pips = slPips,
            tp_pips = tpPips
        )
    }

    // Market Monitoring Service
    fun startMarketMonitoring(
        symbols: List<String> = listOf("EURUSD", "GBPUSD", "USDJPY"),
        interval: Long = 60000 // 1 minute
    ) {
        if (isMonitoring) {
            println("Market monitoring is already running")
            return
        }

        isMonitoring = true
        monitoringJob = CoroutineScope(Dispatchers.IO).launch {
            while (isActive && isMonitoring) {
                try {
                    monitorMarkets(symbols)
                    delay(interval)
                } catch (e: Exception) {
                    println("Error in market monitoring: ${e.message}")
                    delay(5000) // Wait 5 seconds before retry
                }
            }
        }

        println("Market monitoring started for symbols: $symbols")
    }

    fun stopMarketMonitoring() {
        isMonitoring = false
        monitoringJob?.cancel()
        monitoringJob = null
        println("Market monitoring stopped")
    }

    private suspend fun monitorMarkets(symbols: List<String>) {
        val timestamp = LocalDateTime.now()
        println("\n=== Market Monitoring - $timestamp ===")

        // Check account status
        val accountInfo = repository.getAccountInfo()
        println("Account Equity: ${accountInfo.equity}, Balance: ${accountInfo.balance}")

        // Check positions
        val positions = repository.getAllPositions()
        if (positions.isNotEmpty()) {
            println("\nOpen Positions:")
            positions.forEach { position ->
                val pnlPercent = ((position.current_price - position.entry_price) / position.entry_price * 100)
                println("  ${position.symbol}: ${position.type} @ ${position.entry_price}, " +
                        "Current: ${position.current_price}, P&L: ${position.profit} (${"%.2f".format(pnlPercent)}%)")
            }
        }

        // Check signals for each symbol
        for (symbol in symbols) {
            try {
                val signals = repository.getSignalsForSymbol(symbol)
                val strongSignals = signals.filter { it.strength >= 0.7 && it.grade in listOf("A", "B") }

                if (strongSignals.isNotEmpty()) {
                    println("\nStrong signals for $symbol:")
                    strongSignals.forEach { signal ->
                        println("  ${signal.signal_type.uppercase()} - Strength: ${signal.strength}, " +
                                "Grade: ${signal.grade}, Price: ${signal.price}")
                    }
                }
            } catch (e: Exception) {
                println("Error checking signals for $symbol: ${e.message}")
            }
        }

        // Check auto-trade status
        try {
            val autoTradeStatus = repository.getAutoTradeInfo()
            if (autoTradeStatus.is_running) {
                println("\nAuto-trading ACTIVE - Trades today: ${autoTradeStatus.total_trades_today}, " +
                        "Daily P&L: ${autoTradeStatus.daily_profit}")
            }
        } catch (e: Exception) {
            // Auto-trade might not be enabled
        }
    }

    // Portfolio Analysis Service
    suspend fun analyzePortfolio(): Map<String, Any> {
        val positions = repository.getAllPositions()
        val accountInfo = repository.getAccountInfo()
        val recentTrades = repository.getRecentTrades(days = 7)

        val totalExposure = positions.sumOf { it.volume }
        val totalProfit = positions.sumOf { it.profit }
        val marginUsed = positions.sumOf {
            // Simplified margin calculation
            it.volume * 1000 // Assuming 1000 units per lot
        }

        val marginUtilization = if (accountInfo.margin > 0) {
            (marginUsed / accountInfo.margin) * 100
        } else 0.0

        val symbolExposure = positions.groupBy { it.symbol }
            .mapValues { (_, positions) -> positions.sumOf { it.volume } }

        val winRate = if (recentTrades.isNotEmpty()) {
            val winningTrades = recentTrades.count { it.profit > 0 }
            (winningTrades.toDouble() / recentTrades.size) * 100
        } else 0.0

        return mapOf<String, Any>(
            "total_positions" to positions.size,
            "total_exposure" to totalExposure,
            "total_profit" to totalProfit,
            "margin_utilization" to marginUtilization,
            "symbol_exposure" to symbolExposure,
            "recent_win_rate" to winRate,
            "account_health" to when {
                marginUtilization > 80 -> "HIGH_RISK"
                marginUtilization > 50 -> "MODERATE_RISK"
                else -> "HEALTHY"
            }
        )
    }

    // Enhanced portfolio analysis with better margin calculation
    suspend fun analyzePortfolioDetailed(): PortfolioAnalysis {
        val positions = repository.getAllPositions()
        val accountInfo = repository.getAccountInfo()
        val recentTrades = repository.getRecentTrades(days = 7)

        val totalExposure = positions.sumOf { it.volume }
        val totalProfit = positions.sumOf { it.profit }

        // More accurate margin calculation (simplified)
        val marginUsed = positions.sumOf { position ->
            // Very simplified margin calculation - adjust based on your broker's requirements
            position.volume * 100000 * 0.01 // 1% margin for forex
        }

        val marginUtilization = if (accountInfo.margin > 0) {
            (marginUsed / accountInfo.margin) * 100
        } else 0.0

        val symbolExposure = positions.groupBy { it.symbol }
            .mapValues { (_, positions) ->
                positions.sumOf { it.volume } to positions.sumOf { it.profit }
            }

        val winRate = if (recentTrades.isNotEmpty()) {
            val winningTrades = recentTrades.count { it.profit > 0 }
            (winningTrades.toDouble() / recentTrades.size) * 100
        } else 0.0

        // Calculate position risk metrics
        val positionRisks = positions.associate { position ->
            val risk = if (position.sl != null) {
                // Calculate risk in pips
                val stopDistance = abs(position.entry_price - position.sl)
                stopDistance * if (position.symbol.contains("JPY")) 100.0 else 10000.0
            } else 0.0

            position.symbol to risk
        }

        return PortfolioAnalysis(
            totalPositions = positions.size,
            totalExposure = totalExposure,
            totalProfit = totalProfit,
            marginUtilization = marginUtilization,
            symbolExposure = symbolExposure.mapValues { it.value.first },
            symbolProfits = symbolExposure.mapValues { it.value.second },
            recentWinRate = winRate,
            accountHealth = when {
                marginUtilization > 80 -> "HIGH_RISK"
                marginUtilization > 50 -> "MODERATE_RISK"
                else -> "HEALTHY"
            },
            positionRisks = positionRisks,
            currentEquity = accountInfo.equity,
            freeMargin = accountInfo.free_margin
        )
    }
}

// Data class for detailed portfolio analysis
data class PortfolioAnalysis(
    val totalPositions: Int,
    val totalExposure: Double,
    val totalProfit: Double,
    val marginUtilization: Double,
    val symbolExposure: Map<String, Double>,
    val symbolProfits: Map<String, Double>,
    val recentWinRate: Double,
    val accountHealth: String,
    val positionRisks: Map<String, Double>,
    val currentEquity: Double,
    val freeMargin: Double
)