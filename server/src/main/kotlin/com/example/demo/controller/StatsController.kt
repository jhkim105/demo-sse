package com.example.demo.controller

import com.example.demo.service.StockExecutionProducer
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/stats")
@CrossOrigin(origins = ["*"])
class StatsController(
    private val producer: StockExecutionProducer
) {

    @GetMapping("/connections")
    fun getConnections(): Map<String, Any> {
        return mapOf(
            "serverId" to (System.getenv("HOSTNAME") ?: "local"),
            "activeConnections" to producer.getActiveConnectionCount(),
            "timestamp" to System.currentTimeMillis()
        )
    }
}
