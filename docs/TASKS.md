# 작업 목록

## Phase 1: 기반 설정 및 단일 서버 구현

- [x] Spring Boot 프로젝트 초기화 (Kotlin + WebFlux, Gradle)
- [x] StockExecution 데이터 클래스 생성
- [x] StockExecutionProducer 구현 (500ms 주기 랜덤 체결 데이터 생성)
- [x] SSE Controller 구현 (`/api/stocks/{symbol}/stream`)
- [x] 클라이언트 HTML 생성 (`client/index.html`)

## Phase 2: 인프라 구성

- [x] Dockerfile 작성
- [x] Nginx 설정 (least_conn, SSE proxy 설정)
- [x] Docker Compose 구성 (app1, app2, nginx)
- [x] 로드밸런싱 분배 및 스트리밍 동작 검증

## Phase 3: 확장 (미완료)

- [ ] Redis Pub/Sub를 활용한 다중 인스턴스 간 이벤트 공유
