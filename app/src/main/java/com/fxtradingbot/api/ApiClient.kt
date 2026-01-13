package com.fxtradingbot.api

import com.fxtradingbot.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class FXTradingBotApiClient(
    private val baseUrl: String = "http://10.0.2.2:8000",
    private val httpClient: HttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // Market endpoints
    suspend fun getMarketHistory(
        symbol: String,
        timeframe: String,
        count: Int = 1000
    ): MarketHistoryResponse {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/market/history/$symbol/$timeframe") {
            parameter("count", count)
        }
        return json.decodeFromString(response.bodyAsText())
    }

    // Account endpoints
    suspend fun getAccountSummary(): AccountSummary {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/account/summary")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun getOpenPositions(): List<Position> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/account/positions")
        return json.decodeFromString(response.bodyAsText())
    }

    // Analysis endpoints
    suspend fun getAnalysis(symbol: String): AnalysisResult {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/analysis/$symbol")
        return json.decodeFromString(response.bodyAsText())
    }

    // Positions endpoints
    suspend fun getPositions(): List<Position> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/positions/")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun closePosition(positionId: Long): Map<String, Any> {
        val response: HttpResponse = httpClient.delete("$baseUrl/api/v1/positions/$positionId")
        return json.decodeFromString(response.bodyAsText())
    }

    // Signals endpoints
    suspend fun getSignals(): List<Signal> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/signals/")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun getSymbolSignals(symbol: String): List<Signal> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/signals/$symbol")
        return json.decodeFromString(response.bodyAsText())
    }

    // Trade endpoints
    suspend fun calculateLot(request: LotCalculationRequest): LotCalculationResult {
        val response: HttpResponse = httpClient.post("$baseUrl/api/v1/trade/calculate-lot") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun executeTrade(request: TradeExecutionRequest): TradeExecutionResult {
        val response: HttpResponse = httpClient.post("$baseUrl/api/v1/trade/execute") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return json.decodeFromString(response.bodyAsText())
    }

    // History endpoints
    suspend fun getTradeHistory(
        symbol: String? = null,
        days: Int = 7,
        limit: Int = 100
    ): List<TradeHistory> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/history/trades") {
            symbol?.let { parameter("symbol", it) }
            parameter("days", days)
            parameter("limit", limit)
        }
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun getSymbolTradeHistory(
        symbol: String,
        days: Int = 7,
        limit: Int = 100
    ): List<TradeHistory> {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/history/trades/$symbol") {
            parameter("days", days)
            parameter("limit", limit)
        }
        return json.decodeFromString(response.bodyAsText())
    }

    // Autotrade endpoints
    suspend fun startAutoTrade(): Map<String, Any> {
        val response: HttpResponse = httpClient.post("$baseUrl/api/v1/autotrade/start")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun stopAutoTrade(): Map<String, Any> {
        val response: HttpResponse = httpClient.post("$baseUrl/api/v1/autotrade/stop")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun getAutoTradeStatus(): AutoTradeStatus {
        val response: HttpResponse = httpClient.get("$baseUrl/api/v1/autotrade/status")
        return json.decodeFromString(response.bodyAsText())
    }

    suspend fun updateAutoTradeSettings(settings: AutoTradeSettings): AutoTradeSettings {
        val response: HttpResponse = httpClient.put("$baseUrl/api/v1/autotrade/settings") {
            contentType(ContentType.Application.Json)
            setBody(settings)
        }
        return json.decodeFromString(response.bodyAsText())
    }
}