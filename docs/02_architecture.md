# 아키텍처

## 구성

```
Client --> Nginx (least_conn) --> App1 (Spring Boot)
                              --> App2 (Spring Boot)
```

Nginx는 정적 파일도 서빙한다 (`client/` -> `/usr/share/nginx/html`).

## Nginx 설정

- `least_conn` 로드밸런싱
- `proxy_http_version 1.1`, `Connection ""` (keepalive)
- `proxy_buffering off` (SSE 즉시 전달)
- `proxy_read_timeout 86400s`
- `/internal/app1/`, `/internal/app2/` 로 개별 인스턴스 직접 접근 가능

## 애플리케이션 구조

```
controller/
  StockSseController    GET /api/stocks/{symbol}/stream
  StatsController       GET /api/stats/connections

service/
  StockExecutionProducer  500ms 주기 데이터 생성, Sinks.multicast 브로드캐스트

model/
  StockExecution  (symbol, price, volume, timestamp, serverId)
```
