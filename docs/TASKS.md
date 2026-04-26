# 📋 프로젝트 작업 목록 (TASKS)

AI 에이전트는 아래의 작업 목록을 순차적으로 수행하며, 완료된 작업은 `[x]` 로 갱신해주세요. 작업 진행 중 기술적 결정이 필요하면 사용자에게 의사결정을 요청합니다.

## Phase 1: 기반 설정 및 단일 서버 구현
- [x] **1. Spring Boot 프로젝트 스캐폴딩**: `server/` 디렉토리에 Kotlin + Spring Boot (WebFlux) 프로젝트 초기화 (Gradle 기반).
- [x] **2. 주식 체결 데이터 클래스 생성**: `StockExecution` DTO 생성 (심볼, 가격, 수량, 시간 등 데이터 모델링).
- [x] **3. 데이터 프로듀서 로직 구현**: 짧은 주기(예: 1초 혹은 그 이하)로 랜덤하게 주식 체결 데이터를 생성하여 이벤트 스트림에 전달하는 Service/Component 구현.
- [x] **4. SSE Controller 구현**: 클라이언트가 접근할 수 있는 `/api/stocks/stream` 형태의 SSE 엔드포인트 생성 후 프로듀서와 연결 (CORS 허용).
- [x] **5. 클라이언트 웹 생성**: `client/index.html`을 생성하고 JavaScript의 `EventSource`를 사용해 백엔드에서 체결 데이터를 잘 받아와 화면에 추가하는지 확인.

## Phase 2: 인프라 및 프로덕션 환경 검증 구성
- [x] **6. Dockerfile 작성**: `server/` 내부에 Spring Boot 애플리케이션을 빌드하고 실행하는 `Dockerfile` 작성.
- [x] **7. Nginx 설정**: `nginx/nginx.conf` 파일을 만들고 대상 서버들을 위한 로드밸런싱과 SSE 전용 Proxy 속성(`proxy_buffering off` 등) 추가 구성.
- [x] **8. Docker Compose 묶기**: `docker-compose.yml`을 구성하여 `nginx`, `server-1`, `server-2` 인스턴스를 하나로 띄우고 테스트 가능하게 설정.
- [x] **9. 기능 작동 및 접속 검증**: Nginx 포트를 통해 클라이언트를 붙여보고 두 대의 서버로 요청이 균등하게 가는지 확인, 및 데이터 스트리밍 정상 작동 여부 검증.

## Phase 3: (Optional) 확장성 고민
- [ ] **10. 다중 인스턴스간 이벤트 공유(Redis Pub/Sub)**: 현재 로드밸런싱 시 각 서버는 자신이 만든 Mock 데이터만 보내줍니다. 만약 외부에서 하나의 체결 이벤트가 들어왔을 때, 양쪽 서버에 붙은 '모든 클라이언트'에게 이벤트를 고루 브로드캐스팅 하도록 Redis 활용을 리팩토링/검증. (추가 태스크)
