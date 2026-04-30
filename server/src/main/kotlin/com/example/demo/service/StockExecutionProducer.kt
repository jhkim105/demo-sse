package com.example.demo.service

import com.example.demo.model.StockExecution
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Sinks
import java.math.BigDecimal
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger
import jakarta.annotation.PostConstruct
import kotlin.random.Random

@Service
class StockExecutionProducer {
    private val logger = LoggerFactory.getLogger(StockExecutionProducer::class.java)

    // 여러 클라이언트에게 브로드캐스팅하기 위한 Sinks 설정 (autoCancel 방지)
    private val sink = Sinks.many().multicast().onBackpressureBuffer<StockExecution>(256, false)

    // 실제 클라이언트 접속 수 추적
    private val activeConnections = AtomicInteger(0)

    private val symbols = listOf("AAPL", "GOOGL", "MSFT", "TSLA", "AMZN")

    @PostConstruct
    fun init() {
        // 500ms 마다 가상의 체결 데이터를 생성
        Flux.interval(Duration.ofMillis(500))
            .map { createRandomExecution() }
            .doOnNext { execution ->
                sink.tryEmitNext(execution)
            }
            .subscribe()
    }

    private fun createRandomExecution(): StockExecution {
        val symbol = symbols.random()
        val priceBase = when (symbol) {
            "AAPL" -> 150.0
            "GOOGL" -> 140.0
            "MSFT" -> 300.0
            "TSLA" -> 200.0
            "AMZN" -> 180.0
            else -> 100.0
        }
        val priceOffset = Random.nextDouble(-5.0, 5.0)
        
        return StockExecution(
            symbol = symbol,
            price = BigDecimal(priceBase + priceOffset).setScale(2, java.math.RoundingMode.HALF_UP),
            volume = Random.nextLong(10, 1000)
        )
    }

    // 신규 연결 및 해제 시 로깅 추가 (+ 특정 종목만 필터링)
    fun getExecutionsStream(targetSymbol: String): Flux<StockExecution> {
        return sink.asFlux()
            .filter { it.symbol == targetSymbol } // 요청한 종목 식별 기호만 전송!
            .doOnSubscribe {
                val count = activeConnections.incrementAndGet()
                logger.info("✅ 신규 클라이언트 접속됨! [종목: $targetSymbol] (현재 총 연결: $count)")
            }
            .doFinally { signalType ->
                val count = activeConnections.decrementAndGet()
                logger.info("❌ 클라이언트 접속 해제됨! [종목: $targetSymbol] (현재 총 연결: $count, 사유: {})", signalType)
            }
    }

    // 현재 활성 연결 수 반환 (StatsController 에서 호출)
    fun getActiveConnectionCount(): Int {
        val count = activeConnections.get()
        logger.info("📡 getActiveConnectionCount() 호출됨 - 현재 활성 연결 수: $count")
        return count
    }

    // 매 5초마다 현재 구독중인 커넥션 수 로깅
    @Scheduled(fixedRate = 5000)
    fun logSubscriberCount() {
        logger.info("📊 [Heartbeat] 현재 접속 중인 클라이언트 수: ${activeConnections.get()}")
    }
}
