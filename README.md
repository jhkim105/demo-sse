# Demo SSE

주식 체결 데이터를 SSE로 스트리밍하는 프로토타입. Nginx 로드밸런싱 환경에서 분산 처리와 동시 접속을 검증한다.

## 기술 스택

- Kotlin, Spring Boot 3.4 (WebFlux)
- Nginx (least_conn 로드밸런싱)
- Docker Compose

## 디렉토리 구조

```
server/    Spring Boot 애플리케이션
client/    테스트 클라이언트 (HTML, Python, Artillery)
nginx/     Nginx 설정
docs/      문서
```

## API

| 엔드포인트 | 설명 |
|---|---|
| `GET /api/stocks/{symbol}/stream` | 종목별 체결 데이터 SSE 스트리밍 |
| `GET /api/stats/connections` | 활성 연결 수 조회 |
| `GET /internal/app1/api/stats/connections` | app1 직접 조회 |
| `GET /internal/app2/api/stats/connections` | app2 직접 조회 |

지원 종목: `AAPL`, `GOOGL`, `MSFT`, `TSLA`, `AMZN`

## 실행

```bash
docker compose up -d --build
docker compose logs -f app1 app2
```

`http://localhost/` 로 접속.

## 테스트

- **UI 데모**: `http://localhost/` — 종목별 체결 데이터 스트리밍 확인
- **로드밸런싱 검증**: `http://localhost/load-test.html` — 서버별 분배 비율 확인
- **동시 접속 테스트**: `python3 client/load-test.py` — 100개 커넥션 유지
- **Artillery**: `npx artillery run client/artillery-sse.yml`
