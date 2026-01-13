package com.fxtradingbot.extensions

fun Double.formatCurrency(): String = "$${"%.2f".format(this)}"
fun Double.format(decimalPlaces: Int): String = "%.${decimalPlaces}f".format(this)