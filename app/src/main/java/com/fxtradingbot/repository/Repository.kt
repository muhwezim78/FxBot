package com.fxtradingbot.repository

import com.fxtradingbot.api.FXTradingBotApiClient
import com.fxtradingbot.model.*
import kotlin.math.abs

class TradingBotRepository(private val apiClient: FXTradingBotApiClient) {

    // Market Data
    suspend fun fetchMarketData(symbol: String, timeframe: String): MarketHistoryResponse {
        return apiClient.getMarketHistory(symbol, timeframe)
    }

    // Account Management
    suspend fun getAccountInfo(): AccountSummary {
        return apiClient.getAccountSummary()
    }

    suspend fun getAllPositions(): List<Position> {
        return apiClient.getPositions()
    }

    suspend fun closePosition(positionId: Long): Boolean {
        val result = apiClient.closePosition(positionId)
        return result["success"] as? Boolean ?: false
    }

    // Analysis
    suspend fun analyzeSymbol(symbol: String): AnalysisResult {
        return apiClient.getAnalysis(symbol)
    }

    // Signals
    suspend fun getLatestSignals(): List<Signal> {
        return apiClient.getSignals()
    }

    suspend fun getSignalsForSymbol(symbol: String): List<Signal> {
        return apiClient.getSymbolSignals(symbol)
    }

    suspend fun getStrongSignals(minGrade: String = "B"): List<Signal> {
        val allSignals = getLatestSignals()
        return allSignals.filter { signal ->
            val gradeValue = when (signal.grade) {
                "A" -> 4
                "B" -> 3
                "C" -> 2
                "D" -> 1
                else -> 0
            }
            val minGradeValue = when (minGrade) {
                "A" -> 4
                "B" -> 3
                "C" -> 2
                "D" -> 1
                else -> 0
            }
            gradeValue >= minGradeValue && signal.strength >= 0.7
        }
    }

    // Trade Execution
    suspend fun calculateOptimalLotSize(
        symbol: String,
        stopLossPips: Double,
        riskPercent: Double = 1.0
    ): LotCalculationResult {
        val request = LotCalculationRequest(symbol, stopLossPips, riskPercent)
        return apiClient.calculateLot(request)
    }

    suspend fun executeMarketOrder(
        symbol: String,
        action: String,
        lotSize: Double,
        stopLossPips: Double? = null,
        takeProfitPips: Double? = null
    ): TradeExecutionResult {
        val request = TradeExecutionRequest(
            symbol = symbol,
            action = action,
            lot_size = lotSize,
            sl_pips = stopLossPips,
            tp_pips = takeProfitPips
        )
        return apiClient.executeTrade(request)
    }

    // Trade History
    suspend fun getRecentTrades(days: Int = 7, limit: Int = 100): List<TradeHistory> {
        return apiClient.getTradeHistory(days = days, limit = limit)
    }

    suspend fun getSymbolTrades(symbol: String, days: Int = 7): List<TradeHistory> {
        return apiClient.getSymbolTradeHistory(symbol, days = days)
    }

    suspend fun getPerformanceMetrics(days: Int = 30): Map<String, Any> {
        val trades = getRecentTrades(days = days, limit = 1000)

        val profitableTrades = trades.filter { it.profit > 0 }
        val losingTrades = trades.filter { it.profit <= 0 }

        val totalProfit = trades.sumOf { it.profit }
        val winRate = if (trades.isNotEmpty()) {
            profitableTrades.size.toDouble() / trades.size.toDouble() * 100
        } else 0.0

        val averageWin = if (profitableTrades.isNotEmpty()) {
            profitableTrades.sumOf { it.profit } / profitableTrades.size
        } else 0.0

        val averageLoss = if (losingTrades.isNotEmpty()) {
            losingTrades.sumOf { it.profit } / losingTrades.size
        } else 0.0

        val profitFactor = if (averageLoss != 0.0) {
            averageWin / abs(averageLoss)
        } else Double.POSITIVE_INFINITY

        // Create a map with explicit type casting
        return mapOf<String, Any>(
            "total_trades" to trades.size,
            "profitable_trades" to profitableTrades.size,
            "losing_trades" to losingTrades.size,
            "total_profit" to totalProfit,
            "win_rate" to winRate,
            "average_win" to averageWin,
            "average_loss" to averageLoss,
            "profit_factor" to profitFactor,
            "largest_win" to (profitableTrades.maxByOrNull { it.profit }?.profit ?: 0.0),
            "largest_loss" to (losingTrades.minByOrNull { it.profit }?.profit ?: 0.0)
        )
    }

    // Alternative: Return a typed data class instead
    suspend fun getPerformanceMetricsV2(days: Int = 30): PerformanceMetrics {
        val trades = getRecentTrades(days = days, limit = 1000)

        val profitableTrades = trades.filter { it.profit > 0 }
        val losingTrades = trades.filter { it.profit <= 0 }

        val totalProfit = trades.sumOf { it.profit }
        val winRate = if (trades.isNotEmpty()) {
            profitableTrades.size.toDouble() / trades.size.toDouble() * 100
        } else 0.0

        val averageWin = if (profitableTrades.isNotEmpty()) {
            profitableTrades.sumOf { it.profit } / profitableTrades.size
        } else 0.0

        val averageLoss = if (losingTrades.isNotEmpty()) {
            losingTrades.sumOf { it.profit } / losingTrades.size
        } else 0.0

        val profitFactor = if (averageLoss != 0.0) {
            averageWin / abs(averageLoss)
        } else Double.POSITIVE_INFINITY

        return PerformanceMetrics(
            totalTrades = trades.size,
            profitableTrades = profitableTrades.size,
            losingTrades = losingTrades.size,
            totalProfit = totalProfit,
            winRate = winRate,
            averageWin = averageWin,
            averageLoss = averageLoss,
            profitFactor = profitFactor,
            largestWin = profitableTrades.maxByOrNull { it.profit }?.profit ?: 0.0,
            largestLoss = losingTrades.minByOrNull { it.profit }?.profit ?: 0.0
        )
    }

    // Autotrade Management
    suspend fun startAutoTrading(): Boolean {
        val result = apiClient.startAutoTrade()
        return result["success"] as? Boolean ?: false
    }

    suspend fun stopAutoTrading(): Boolean {
        val result = apiClient.stopAutoTrade()
        return result["success"] as? Boolean ?: false
    }

    suspend fun getAutoTradeInfo(): AutoTradeStatus {
        return apiClient.getAutoTradeStatus()
    }

    suspend fun updateAutoTradeConfiguration(settings: AutoTradeSettings): AutoTradeSettings {
        return apiClient.updateAutoTradeSettings(settings)
    }
}

// Data class for performance metrics
data class PerformanceMetrics(
    val totalTrades: Int,
    val profitableTrades: Int,
    val losingTrades: Int,
    val totalProfit: Double,
    val winRate: Double,
    val averageWin: Double,
    val averageLoss: Double,
    val profitFactor: Double,
    val largestWin: Double,
    val largestLoss: Double
)