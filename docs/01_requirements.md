# 📝 요구사항 정의 (Requirements)

## 1. 개요
가상의 주식 체결(Trade Execution) 데이터를 백엔드에서 생성하고, 이를 SSE(Server-Sent Events)를 이용해 프론트엔드로 실시간 푸시하는 프로토타입.
최종적으로 Nginx 로드밸런서를 앞에 두고 서버 인스턴스를 확장(Scale-out) 시켰을 때의 영향도와 프로덕션 운영 요소를 검증한다.

## 2. 기술 스택
* **Backend**: Kotlin, Spring Boot (반응형 스트림 처리에 유리한 Spring WebFlux 적용)
* **Frontend**: Vanilla HTML / JS (간단한 EventSource 연결 디버깅용)
* **Infra**: Nginx, Docker, Docker Compose
* **Build Tool**: Gradle (Kotlin DSL)

## 3. 핵심 비즈니스 로직
* **주식 체결 데이터 모델 (Execution Data)**
  * 필드 예시: `symbol`(종목코드), `price`(체결가), `volume`(체결량), `timestamp`(체결시간)
* **체결 데이터 Produce (Mocking)**
  * 백엔드 내부 스케줄러 혹은 난수 생성기를 통해 1초에 n번씩 가상의 체결 데이터를 생성한다.
* **SSE 브로드캐스팅**
  * 연결된 모든 클라이언트 혹은 특정 종목을 구독한 클라이언트에게 생성된 체결 데이터를 Server-Sent Events 포맷으로 스트리밍한다.

## 4. 프로덕션 검증 목표 (Non-Functional Requirements)
1. **Connection 타임아웃 방지**: Nginx와 Spring Boot 사이의 롱 폴링(Long-Polling) / SSE Connection 유지 설정 최적화.
2. **동시성 및 자원 관리**: 다수의 클라이언트가 접속했을 때 쓰레드/메모리릭 없이 커넥션(Emitter/Flux)들이 잘 정리되는지 테스트.
3. **스케일 아웃 (향후 확장 고려)**: 
   * 인스턴스가 여러 대일 때(로드밸런싱), 특정 종목의 체결 정보가 모든 인스턴스에 접속한 클라이언트에게 동일하게 브로드캐스팅 되기 위한 구조 고민 (예: Redis Pub/Sub 활용 등). 현재 단계에서는 우선 Nginx 분산 접속 테스트를 목표로 함.
