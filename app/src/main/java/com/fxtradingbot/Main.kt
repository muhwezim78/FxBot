package com.fxtradingbot

import com.fxtradingbot.api.FXTradingBotApiClient
import com.fxtradingbot.model.*
import com.fxtradingbot.repository.TradingBotRepository
import com.fxtradingbot.service.TradingService
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.*
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import kotlin.math.abs

fun createHttpClient(): HttpClient {
    return HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.HEADERS
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30000
            connectTimeoutMillis = 30000
            socketTimeoutMillis = 30000
        }
    }
}

suspend fun demoBasicOperations(repository: TradingBotRepository) {
    println("=== FX Trading Bot Demo ===\n")

    // 1. Get account information
    println("1. Account Information:")
    try {
        val accountInfo = repository.getAccountInfo()
        println("   Balance: ${accountInfo.balance}")
        println("   Equity: ${accountInfo.equity}")
        println("   Margin: ${accountInfo.margin}")
        println("   Free Margin: ${accountInfo.free_margin}")
        println("   Margin Level: ${accountInfo.margin_level}%")
    } catch (e: Exception) {
        println("   Error fetching account info: ${e.message}")
    }

    // 2. Get open positions
    println("\n2. Open Positions:")
    try {
        val positions = repository.getAllPositions()
        if (positions.isEmpty()) {
            println("   No open positions")
        } else {
            positions.forEach { position ->
                println("   ${position.symbol}: ${position.type} - Volume: ${position.volume}, " +
                        "P&L: ${position.profit}")
            }
        }
    } catch (e: Exception) {
        println("   Error fetching positions: ${e.message}")
    }

    // 3. Get market data
    println("\n3. Market Data:")
    try {
        val marketData = repository.fetchMarketData("EURUSD", "H1")
        println("   EURUSD H1 - ${marketData.close.size} candles loaded")
        if (marketData.close.isNotEmpty()) {
            println("   Last price: ${marketData.close.last()}")
        }
    } catch (e: Exception) {
        println("   Error fetching market data: ${e.message}")
    }

    // 4. Get signals
    println("\n4. Trading Signals:")
    try {
        val signals = repository.getLatestSignals()
        if (signals.isEmpty()) {
            println("   No signals available")
        } else {
            val strongSignals = signals.filter { it.strength >= 0.7 }
            println("   Total signals: ${signals.size}")
            println("   Strong signals (strength >= 0.7): ${strongSignals.size}")
            strongSignals.take(3).forEach { signal ->
                println("   - ${signal.symbol}: ${signal.signal_type} (${signal.grade}) " +
                        "at ${signal.price}")
            }
        }
    } catch (e: Exception) {
        println("   Error fetching signals: ${e.message}")
    }

    // 5. Calculate lot size
    println("\n5. Lot Size Calculation:")
    try {
        val lotCalculation = repository.calculateOptimalLotSize(
            symbol = "EURUSD",
            stopLossPips = 20.0,
            riskPercent = 1.0
        )
        println("   Symbol: ${lotCalculation.symbol}")
        println("   Calculated Lot: ${lotCalculation.calculated_lot}")
        println("   Risk Amount: ${lotCalculation.risk_amount}")
        println("   Pip Value: ${lotCalculation.pip_value}")
    } catch (e: Exception) {
        println("   Error calculating lot size: ${e.message}")
    }

    // 6. Get trade history
    println("\n6. Recent Trade History:")
    try {
        val trades = repository.getRecentTrades(days = 3, limit = 5)
        if (trades.isEmpty()) {
            println("   No recent trades")
        } else {
            println("   Last 5 trades:")
            trades.forEach { trade ->
                val result = if (trade.profit > 0) "WIN" else "LOSS"
                println("   - ${trade.symbol}: ${trade.type} - P&L: ${trade.profit} ($result)")
            }
        }
    } catch (e: Exception) {
        println("   Error fetching trade history: ${e.message}")
    }

    // 7. Get performance metrics
    println("\n7. Performance Metrics:")
    try {
        val metrics = repository.getPerformanceMetrics(days = 7)
        println("   Total Trades: ${metrics["total_trades"]}")
        println("   Win Rate: ${"%.1f".format(metrics["win_rate"])}%")
        println("   Total Profit: ${metrics["total_profit"]}")
        println("   Profit Factor: ${"%.2f".format(metrics["profit_factor"])}")
    } catch (e: Exception) {
        println("   Error calculating metrics: ${e.message}")
    }

    // 8. Auto-trade status
    println("\n8. Auto-trade Status:")
    try {
        val autoTradeStatus = repository.getAutoTradeInfo()
        println("   Auto-trading: ${if (autoTradeStatus.is_running) "ACTIVE" else "INACTIVE"}")
        if (autoTradeStatus.is_running) {
            println("   Trades Today: ${autoTradeStatus.total_trades_today}")
            println("   Daily P&L: ${autoTradeStatus.daily_profit}")
        }
    } catch (e: Exception) {
        println("   Auto-trade not available: ${e.message}")
    }
}

suspend fun demoAutoTradingScenario(service: TradingService, repository: TradingBotRepository) {
    println("\n=== Auto-trading Scenario ===")

    // Start market monitoring
    println("Starting market monitoring...")
    service.startMarketMonitoring(
        symbols = listOf("EURUSD", "GBPUSD", "USDJPY"),
        interval = 30000 // 30 seconds
    )

    delay(90000) // Monitor for 90 seconds

    println("\nStopping market monitoring...")
    service.stopMarketMonitoring()

    // Show portfolio analysis
    println("\nPortfolio Analysis:")
    val portfolio = service.analyzePortfolio()
    portfolio.forEach { (key, value) ->
        println("   $key: $value")
    }
}

fun main() = runBlocking {
    // Initialize HTTP client
    val httpClient = createHttpClient()

    // Initialize API client (update baseUrl as needed)
    val apiClient = FXTradingBotApiClient(
        baseUrl = "http://localhost:8000", // Update with your actual API URL
        httpClient = httpClient
    )

    // Initialize repository and service
    val repository = TradingBotRepository(apiClient)
    val tradingService = TradingService(repository)

    try {
        // Demo basic operations
        demoBasicOperations(repository)

        // Uncomment to run auto-trading scenario
        // demoAutoTradingScenario(tradingService, repository)

        // Example: Process strong signals
        println("\n=== Processing Strong Signals ===")
        val strongSignals = repository.getStrongSignals(minGrade = "B")

        if (strongSignals.isNotEmpty()) {
            println("Found ${strongSignals.size} strong signals")

            for (signal in strongSignals.take(2)) { // Process only 2 signals for demo
                println("\nProcessing signal for ${signal.symbol}:")
                println("  Type: ${signal.signal_type}")
                println("  Strength: ${signal.strength}")
                println("  Grade: ${signal.grade}")
                println("  Price: ${signal.price}")

                val tradeRequest = tradingService.processSignal(signal)
                if (tradeRequest != null) {
                    println("  Calculated lot size: ${tradeRequest.lot_size}")

                    // Uncomment to actually execute the trade
                    // val result = repository.executeMarketOrder(
                    //     symbol = tradeRequest.symbol,
                    //     action = tradeRequest.action,
                    //     lotSize = tradeRequest.lot_size,
                    //     stopLossPips = tradeRequest.sl_pips,
                    //     takeProfitPips = tradeRequest.tp_pips
                    // )
                    // println("  Trade executed: ${result.order_id}")
                }
            }
        } else {
            println("No strong signals found")
        }

    } catch (e: Exception) {
        println("Error in main application: ${e.message}")
        e.printStackTrace()
    } finally {
        // Cleanup
        httpClient.close()
        println("\nApplication finished")
    }
}