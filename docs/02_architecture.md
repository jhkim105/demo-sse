# 🏗️ 아키텍처 흐름도 (Architecture)

## 1. 시스템 컴포넌트 구조

Docker Compose로 구성된 논리적 아키텍처입니다.

```mermaid
graph TD
    Client1[브라우저 1] -->|SSE| Nginx["Nginx LB (least_conn)"]
    Client2[브라우저 2] -->|SSE| Nginx
    Nginx -->|/api/| App1["App1 (sse_app1)"]
    Nginx -->|/api/| App2["App2 (sse_app2)"]
    Nginx -->|/internal/app1/| App1
    Nginx -->|/internal/app2/| App2
    Nginx -->|정적파일| HTML["client/ HTML/JS"]
    App1 --> Producer1[StockExecutionProducer]
    App2 --> Producer2[StockExecutionProducer]
```

## 2. Nginx 역할
* **로드밸런싱**: `least_conn` — 활성 연결이 적은 서버에 우선 배정
* `proxy_http_version 1.1` + `Connection ""` (SSE keepalive)
* `proxy_buffering off` (즉각 스트리밍)
* `proxy_read_timeout 86400s` (24시간 장시간 연결)
* `keepalive 32` (upstream keepalive)
* **정적 파일 서빙**: `client/` → `/usr/share/nginx/html`
* **개별 인스턴스 직접 조회**: `/internal/app1/`, `/internal/app2/`

## 3. 애플리케이션 컴포넌트 계층

```text
controller/
├── StockSseController    GET /api/stocks/{symbol}/stream (SSE)
└── StatsController       GET /api/stats/connections      (JSON)

service/
└── StockExecutionProducer
    - Flux.interval(500ms) Mock 데이터 생성
    - Sinks.many().multicast() 핫 브로드캐스트
    - AtomicInteger 활성 연결 수 추적
    - @Scheduled(5s) Heartbeat 로깅

model/
└── StockExecution  (symbol, price, volume, timestamp, serverId)
```

* **StockSseController**: 종목 심볼을 PathVariable로 받아 해당 종목 스트림만 필터링 반환. CORS 전체 허용.
* **StatsController**: 활성 SSE 연결 수, 서버 ID(HOSTNAME), 타임스탬프를 JSON 반환.
* **StockExecutionProducer**: 5개 종목(`AAPL`, `GOOGL`, `MSFT`, `TSLA`, `AMZN`) 중 랜덤 체결 데이터 생성. `autoCancel=false`로 클라이언트 해제 시에도 파이프라인 유지. 접속/해제 시 `doOnSubscribe`/`doFinally`로 즉시 로깅.
* **StockExecution**: `symbol`, `price`(BigDecimal), `volume`(Long), `timestamp`(Instant), `serverId`(HOSTNAME) data class.
