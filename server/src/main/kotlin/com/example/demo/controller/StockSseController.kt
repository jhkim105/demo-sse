package com.example.demo.controller

import com.example.demo.model.StockExecution
import com.example.demo.service.StockExecutionProducer
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = ["*"]) // 로컬 클라이언트 웹에서 붙기 쉽게 CORS 허용
class StockSseController(
    private val producer: StockExecutionProducer
) {

    @GetMapping(value = ["/{symbol}/stream"], produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamStockExecutions(@PathVariable symbol: String): Flux<StockExecution> {
        return producer.getExecutionsStream(symbol.uppercase())
    }
}
