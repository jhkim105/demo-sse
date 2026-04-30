# 📝 요구사항 정의 (Requirements)

## 1. 개요
가상의 주식 체결(Trade Execution) 데이터를 백엔드에서 생성하고, 이를 SSE(Server-Sent Events)를 이용해 프론트엔드로 실시간 푸시하는 프로토타입.
최종적으로 Nginx 로드밸런서를 앞에 두고 서버 인스턴스를 확장(Scale-out) 시켰을 때의 영향도와 프로덕션 운영 요소를 검증한다.

## 2. 기술 스택
* **Backend**: Kotlin 1.9, Spring Boot 3.4 (반응형 스트림 처리에 유리한 Spring WebFlux 적용)
* **Frontend**: Vanilla HTML / JS (EventSource 연결 디버깅용)
* **Infra**: Nginx (`least_conn` 로드밸런싱), Docker, Docker Compose
* **Build Tool**: Gradle (Kotlin DSL)

## 3. 핵심 비즈니스 로직
* **주식 체결 데이터 모델 (`StockExecution`)**
  * 필드: `symbol`(종목코드), `price`(체결가, BigDecimal), `volume`(체결량, Long), `timestamp`(체결시간, Instant), `serverId`(데이터 생성 서버 식별자)
* **체결 데이터 Produce (Mocking)**
  * `StockExecutionProducer` 서비스가 `Flux.interval(500ms)` 기반으로 5개 종목(`AAPL`, `GOOGL`, `MSFT`, `TSLA`, `AMZN`) 중 랜덤으로 체결 데이터를 생성한다.
  * `Sinks.many().multicast().onBackpressureBuffer(256, false)` 구조로 여러 구독자에게 핫 브로드캐스팅.
* **SSE 스트리밍**
  * `GET /api/stocks/{symbol}/stream` — 특정 종목을 구독한 클라이언트에게 해당 종목의 체결 데이터만 필터링하여 SSE 포맷으로 스트리밍.
* **접속 통계 API**
  * `GET /api/stats/connections` — 현재 인스턴스의 활성 SSE 연결 수, 서버 ID, 타임스탬프를 JSON으로 반환.

## 4. 관측성 (Observability)
1. **접속/해제 감지 로깅**: 클라이언트가 SSE 구독을 시작하거나 연결이 해제될 때 종목 정보와 함께 즉시 로그 기록.
2. **Heartbeat 모니터링**: `@Scheduled(fixedRate=5000)`으로 5초마다 현재 활성 연결 수를 로그에 출력.
3. **Stats API 호출 로깅**: `getActiveConnectionCount()` 호출 시 현재 활성 연결 수를 info 로그로 기록.

## 5. 프로덕션 검증 목표 (Non-Functional Requirements)
1. **Connection 타임아웃 방지**: Nginx와 Spring Boot 사이의 SSE Connection 유지 설정 최적화 (`proxy_read_timeout 86400s`).
2. **동시성 및 자원 관리**: 다수의 클라이언트가 접속했을 때 쓰레드/메모리릭 없이 커넥션(Flux Sink)들이 잘 정리되는지 테스트.
3. **스케일 아웃 (향후 확장 고려)**: 
   * 인스턴스가 여러 대일 때(로드밸런싱), 특정 종목의 체결 정보가 모든 인스턴스에 접속한 클라이언트에게 동일하게 브로드캐스팅 되기 위한 구조 고민 (예: Redis Pub/Sub 활용 등). 현재 단계에서는 우선 Nginx 분산 접속 테스트를 목표로 함.
