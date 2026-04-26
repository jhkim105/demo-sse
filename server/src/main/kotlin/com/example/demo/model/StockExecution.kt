package com.example.demo.model

import java.math.BigDecimal
import java.time.Instant

data class StockExecution(
    val symbol: String,
    val price: BigDecimal,
    val volume: Long,
    val timestamp: Instant = Instant.now(),
    val serverId: String = System.getenv("HOSTNAME") ?: "local-pc"
)
