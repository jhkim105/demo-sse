# 🏗️ 아키텍처 흐름도 (Architecture)

## 1. 시스템 컴포넌트 구조

단일 서버 검증을 지나, 최종 Docker Compose로 구성될 논리적 아키텍처입니다.

```mermaid
graph TD
    Client1[브라우저/클라이언트 1] -->|SSE Connection| Nginx[Nginx Load Balancer]
    Client2[브라우저/클라이언트 2] -->|SSE Connection| Nginx
    Client3[브라우저/클라이언트 3] -->|SSE Connection| Nginx

    Nginx -->|Proxy Pass| App1(Spring Boot App 1)
    Nginx -->|Proxy Pass| App2(Spring Boot App 2)

    subgraph "Application Layer (Kotlin/Spring)"
        App1 -- Generate/Mock --> ExecutionData1[체결 데이터]
        App2 -- Generate/Mock --> ExecutionData2[체결 데이터]
        ExecutionData1 -. Push .-> Client1
        ExecutionData2 -. Push .-> Client2
    end
```

## 2. Nginx 역할
* HTTP/1.1 사용 강제 (SSE 연결 유지를 위해 `proxy_http_version 1.1` 적용)
* `Connection ""` 설정 (Upstream keepalive를 위한 설정)
* 버퍼링 비활성화 `proxy_buffering off;` (데이터가 쌓이지 않고 클라이언트에게 즉각 스트리밍 되도록 함)
* 리버스 프록시 및 로드 밸런싱

## 3. 애플리케이션 (Spring Boot)의 컴포넌트 계층
* **Controller**: SSE 구독 요청을 받는 엔드포인트 노출 (예: `/api/v1/stocks/{symbol}/stream`)
* **Service / Generator (Mock)**: 주기적 혹은 이벤트 발생 시 주식 체결 데이터를 생성(produce)
* **Emitter Repository (메모리 구조)**: 현재 연결된 사용자들의 Session/Flux Sink를 관리 및 메모리 상에서 해제 처리.
