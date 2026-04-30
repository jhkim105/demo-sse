# 요구사항

## 개요

가상의 주식 체결 데이터를 SSE로 실시간 스트리밍하는 프로토타입.
Nginx 로드밸런서 뒤에서 서버 인스턴스를 Scale-out 했을 때의 동작을 검증한다.

## 기술 스택

- Backend: Kotlin 1.9, Spring Boot 3.4 (WebFlux)
- Frontend: Vanilla HTML/JS
- Infra: Nginx, Docker, Docker Compose
- Build: Gradle (Kotlin DSL)

## 데이터 모델

`StockExecution` — symbol, price(BigDecimal), volume(Long), timestamp(Instant), serverId

## 핵심 로직

- 500ms 주기로 5개 종목(AAPL, GOOGL, MSFT, TSLA, AMZN) 중 랜덤 체결 데이터 생성
- `Sinks.many().multicast()` 기반 핫 브로드캐스팅 (autoCancel=false)
- 종목별 필터링 스트리밍: `GET /api/stocks/{symbol}/stream`
- 활성 연결 수 조회: `GET /api/stats/connections`

## 로깅

- 클라이언트 접속/해제 시 즉시 로그
- 5초 주기 Heartbeat (활성 연결 수)
- Stats API 호출 시 연결 수 로그

## 검증 목표

1. Nginx-Spring Boot 간 SSE 연결 유지 (proxy_read_timeout 86400s)
2. 다수 동시 접속 시 리소스 정리 확인
3. (향후) Redis Pub/Sub로 인스턴스 간 이벤트 공유
