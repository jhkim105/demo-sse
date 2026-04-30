# 🚀 Demo SSE (Server-Sent Events) Project

이 레포지토리는 주식 체결 데이터(Stock Executions)를 생성하고 이를 SSE를 통해 클라이언트에게 실시간 스트리밍하며, **Nginx 로드밸런싱 환경에서 분산 처리 및 동시 접속 스트레스 테스트**를 검증하기 위한 프로토타입 프로젝트입니다.

---

## 📌 주요 특징 및 기술 스택
- **Backend Stack**: Kotlin 1.9, Spring Boot 3.4 (WebFlux)
- **SSE 파이프라인**: WebFlux의 `Sinks.many().multicast()` 핫 브로드캐스팅 활용 (`autoCancel=false` 구조로 클라이언트 접속 단절 시에도 파이프라인 무중단 유지)
- **종목별 필터링**: `/api/stocks/{symbol}/stream` 엔드포인트를 통해 500ms 주기로 생산되는 틱 데이터 중 특정 종목(예: AAPL)만 선택하여 스트리밍 구독 가능.
- **인프라**: Nginx(리버스 프록시, `least_conn` 로드밸런싱, 버퍼 비활성화 커스텀 셋업) + 다중 컨테이너 Docker Compose
- **관측성(Observability)**:
  - 클라이언트 접속/해제 즉시 감지 및 로깅
  - `@Scheduled`를 활용한 5초 단위의 접속 생존자 수(Heartbeat) 모니터링
  - `/api/stats/connections` API를 통한 인스턴스별 활성 연결 수 조회
  - Nginx 개별 인스턴스 직접 조회 경로(`/internal/app1/`, `/internal/app2/`) 지원

---

## 📂 디렉토리 구조
```text
/demo-sse
├── docs/                     # 📝 요구사항, 아키텍처 및 작업 상태 문서
│   ├── 01_requirements.md    # 요구사항 정의
│   ├── 02_architecture.md    # 아키텍처 흐름도
│   └── TASKS.md              # 프로젝트 작업 목록
├── server/                   # 🖥️ Spring Boot (Kotlin WebFlux) 애플리케이션 & Dockerfile
│   └── src/main/kotlin/com/example/demo/
│       ├── DemoApplication.kt
│       ├── model/
│       │   └── StockExecution.kt          # 체결 데이터 DTO (symbol, price, volume, timestamp, serverId)
│       ├── service/
│       │   └── StockExecutionProducer.kt  # 500ms 주기 Mock 데이터 생성 + Sinks 브로드캐스트 + 접속 모니터링
│       └── controller/
│           ├── StockSseController.kt      # SSE 스트리밍 엔드포인트 (/api/stocks/{symbol}/stream)
│           └── StatsController.kt         # 접속 통계 조회 엔드포인트 (/api/stats/connections)
├── client/                   # 🌐 다양한 테스트 클라이언트 스크립트 및 HTML
│   ├── index.html            # 1. 단일 접속 및 UI 표시 데모
│   ├── load-test.html        # 2. 로드밸런서 다중 사용자 분배 비율 검증 데모
│   ├── load-test.py          # 3. 브라우저 커넥션 제한 우회용 파이썬 부하 테스터
│   └── artillery-sse.yml     # 4. Artillery 부하 테스트 시나리오 파일
├── nginx/                    # 🛡️ Nginx 설정 (least_conn 로드밸런싱, SSE 스트리밍 최적화, 인스턴스 직접 조회)
│   └── nginx.conf
└── docker-compose.yml        # 로드밸런싱(인스턴스 2개 + Nginx) 구동용 파일
```

---

## 🔗 API 엔드포인트

| 엔드포인트 | 메서드 | 설명 |
|---|---|---|
| `/api/stocks/{symbol}/stream` | GET | 특정 종목의 체결 데이터 SSE 스트리밍 (예: `/api/stocks/AAPL/stream`) |
| `/api/stats/connections` | GET | 현재 인스턴스의 활성 연결 수, 서버 ID, 타임스탬프 반환 |
| `/internal/app1/api/stats/connections` | GET | app1 인스턴스에 직접 접속하여 통계 조회 |
| `/internal/app2/api/stats/connections` | GET | app2 인스턴스에 직접 접속하여 통계 조회 |

**지원 종목 심볼**: `AAPL`, `GOOGL`, `MSFT`, `TSLA`, `AMZN`

---

## 🛠 실행 방법 (How to Run)

Docker 기반으로 모든 인프라와 애플리케이션이 원클릭으로 구동되도록 설정되어 있습니다.

```bash
# 1. 프로젝트 폴더로 이동
cd demo-sse

# 2. Docker Compose를 통한 백엔드 서버(2대) 및 Nginx 빌드 + 실행
docker compose up -d --build

# 3. 백엔드 동작 및 접속자 수 로그 모니터링 켜두기 (필수 권장)
docker compose logs -f app1 app2
```

정적 파일(클라이언트)은 Nginx가 `/usr/share/nginx/html`로 마운트하여 서빙하므로, 브라우저에서 `http://localhost/` 로 바로 접근 가능합니다.

---

## 🧪 테스트 방법 (How to Test)

목적에 맞게 `client/` 폴더 내에 준비된 도구들을 활용하여 4가지 측면을 검증해 볼 수 있습니다.

### 1. 단일 클라이언트 스트리밍 UI 검증
* **실행**: 브라우저에서 `http://localhost/` 접속 (Nginx가 정적 파일 서빙).
* **내용**: Nginx(포트 80)를 거쳐 특정 종목(`AAPL`)의 체결 데이터가 예쁘게 화면에 스트리밍되어 꽂히는 것을 볼 수 있습니다. 어느 백엔드 서버(app1, app2)에서 만들어진 데이터인지 좌측에 뱃지가 달립니다.

### 2. Nginx 로드밸런싱 비율 분배 검증
* **실행**: 브라우저에서 `http://localhost/load-test.html` 접속 후 시뮬레이션 버튼 클릭.
* **내용**: 스크립트가 10ms 간격으로 100명의 `EventSource` 접속을 시도한 뒤 첫 응답만 받고 커넥션을 방어적으로 끊어버립니다. Nginx의 `least_conn` 분배에 의해 `app1`과 `app2`가 각각 몇 퍼센트씩 커넥션을 받았는지 화면 카드로 집계됩니다.

### 3. 무제한 동시 접속 유지 (Stress Hold) 테스트 (추천)
브라우저의 "동일 도메인 최대 6개 커넥션 제한" 정책을 피하기 위해 제작된 무제한 접속 생존 테스트입니다.
* **실행**: 터미널에서 `python3 client/load-test.py` 실행.
* **내용**: 100개의 커넥션을 훅 킨 뒤 끊지 않고 그대로 유지합니다. 켜두셨던 Docker 로그 창에서 두 대의 서버를 합쳐 **접속 클라이언트 수(Heartbeat)** 가 정확히 100개에 도달하여 장시간 유지되는지를 가장 확실하게 검증합니다.

### 4. Artillery 정통 부하 테스트
* **실행**: 터미널에서 `npx artillery run client/artillery-sse.yml` 실행.
* **내용**: YAML에 정의된 시나리오 기반으로 부하를 때립니다. 단, SSE 프로토콜 특성상 "종료(FIN)"가 나지 않는 정상 연결들도 Artillery의 관점에서는 일정 시간 뒤 Timeout(`ERR_SOCKET_TIMEOUT`)으로 처리됩니다. (이러한 타임아웃 발생이 정상적으로 커넥션을 Hold하고 있다는 증거입니다)
