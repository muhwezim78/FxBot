package com.fxtradingbot.model

import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.JsonElement

@Serializable
data class HTTPValidationError(
    val detail: List<ValidationError> = emptyList()
)

@Serializable
data class ValidationError(
    val loc: List<String> = emptyList(),
    val msg: String = "",
    val type: String = ""
)

@Serializable
data class AutoTradeSettings(
    val max_trades_per_day: Int? = null,
    val max_risk_per_trade: Double? = null,
    val symbols: List<String>? = null,
    val min_grade: String? = null,
    val max_daily_loss: Double? = null,
    val enabled_timeframes: List<String>? = null
)

@Serializable
data class LotCalculationRequest(
    val symbol: String,
    val sl_pips: Double,
    val risk_percent: Double? = 1.0
)

@Serializable
data class TradeExecutionRequest(
    val symbol: String,
    val action: String,
    val lot_size: Double,
    val sl_pips: Double? = null,
    val tp_pips: Double? = null
)

// Response models
@Serializable
data class MarketHistoryResponse(
    val timestamp: List<Long> = emptyList(),
    val open: List<Double> = emptyList(),
    val high: List<Double> = emptyList(),
    val low: List<Double> = emptyList(),
    val close: List<Double> = emptyList(),
    val volume: List<Double>? = emptyList()
)

@Serializable
data class AccountSummary(
    val balance: Double,
    val equity: Double,
    val margin: Double,
    val free_margin: Double,
    val margin_level: Double,
    val currency: String,
    val leverage: Int,
    val account_number: String,
    val server: String
)

@Serializable
data class Position(
    val position_id: Long,
    val symbol: String,
    val type: String, // "buy" or "sell"
    val volume: Double,
    val entry_price: Double,
    val current_price: Double,
    val sl: Double?,
    val tp: Double?,
    val profit: Double,
    val swap: Double,
    val commission: Double,
    val open_time: String,
    val comment: String? = null
)

@Serializable
data class AnalysisResult(
    val symbol: String,
    val timeframe: String,
    val timestamp: String,
    val indicators: Map<String, JsonElement> = emptyMap(),
    val signal: String? = null,
    val confidence: Double? = null,
    val support: List<Double> = emptyList(),
    val resistance: List<Double> = emptyList(),
    val recommendation: String? = null
)

@Serializable
data class Signal(
    val symbol: String,
    val timeframe: String,
    val timestamp: String,
    val signal_type: String, // "buy", "sell", "strong_buy", "strong_sell"
    val strength: Double,
    val grade: String, // "A", "B", "C", "D"
    val indicators: Map<String, JsonElement> = emptyMap(),
    val price: Double,
    val sl_suggestion: Double? = null,
    val tp_suggestion: Double? = null
)

@Serializable
data class TradeHistory(
    val trade_id: Long,
    val position_id: Long,
    val symbol: String,
    val type: String,
    val volume: Double,
    val entry_price: Double,
    val exit_price: Double,
    val sl: Double? = null,
    val tp: Double? = null,
    val profit: Double,
    val commission: Double,
    val swap: Double,
    val entry_time: String,
    val exit_time: String,
    val duration_minutes: Long,
    val comment: String? = null
)

@Serializable
data class LotCalculationResult(
    val symbol: String,
    val calculated_lot: Double,
    val risk_amount: Double,
    val pip_value: Double,
    val stop_loss_distance: Double,
    val required_margin: Double? = null
)

@Serializable
data class TradeExecutionResult(
    val order_id: Long,
    val position_id: Long,
    val symbol: String,
    val action: String,
    val volume: Double,
    val price: Double,
    val sl: Double? = null,
    val tp: Double? = null,
    val commission: Double,
    val profit: Double,
    val timestamp: String,
    val status: String
)

@Serializable
data class AutoTradeStatus(
    val is_running: Boolean,
    val started_at: String? = null,
    val total_trades_today: Int,
    val profitable_trades: Int,
    val losing_trades: Int,
    val total_profit: Double,
    val daily_profit: Double,
    val daily_loss: Double,
    val active_positions: Int,
    val max_daily_loss_reached: Boolean,
    val settings: AutoTradeSettings,
    val last_signal_time: String? = null,
    val next_check_time: String? = null
)

// Generic response types for simple endpoints
@Serializable
data class SimpleResponse(
    val success: Boolean,
    val message: String? = null,
    val data: Map<String, JsonElement>? = null
)

@Serializable
data class ErrorResponse(
    val error: String,
    val details: Map<String, JsonElement>? = null
)

// For handling dynamic JSON values in indicators
typealias JsonObject = Map<String, JsonElement>