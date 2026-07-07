# Distributed Log Trace Project

Spring Boot 3 애플리케이션 3개를 Docker Compose로 실행하고, `X-Trace-Id` 기반 로그 추적, JVM/HTTP 메트릭, OpenTelemetry 분산 트레이싱을 함께 실습하는 프로젝트입니다.

## 구성

- App 1: `GET /api/order/{orderId}` 요청을 받고 App 2를 호출합니다.
- App 2: `GET /api/payment/{orderId}` 요청을 받고 App 3을 호출합니다.
- App 3: `GET /api/inventory/{orderId}` 요청을 처리합니다.
- Promtail + Loki: Docker stdout JSON 로그를 수집하고 검색합니다.
- Prometheus: 각 앱의 `/actuator/prometheus` 메트릭을 수집합니다.
- OpenTelemetry Collector + Tempo: App 1 -> App 2 -> App 3 trace를 수집합니다.
- Grafana: 로그, 메트릭, trace dashboard를 제공합니다.
- spring-cloud-gateway-sample gateway: `observability-net`에서 `scg-gateway` alias로 접근 가능한 경우 로그/메트릭/trace를 함께 조회합니다.

## 빠른 실행

Docker Desktop을 먼저 실행합니다.

```bash
docker network inspect observability-net >/dev/null 2>&1 || docker network create observability-net
docker compose up --build
```

정상 요청:

```bash
curl -H 'X-Trace-Id: order-verify-0001' http://localhost:18081/api/order/1001
```

실패 요청:

```bash
curl -H 'X-Trace-Id: order-fail-inventory-0001' 'http://localhost:18081/api/order/1001?fail=inventory'
```

## Grafana

- URL: http://localhost:3000
- ID: `admin`
- PW: `admin`

Provisioning dashboard:

- `Trace Log Search`: `X-Trace-Id`, `Service`, `Level` 변수로 로그 조회
- `JVM (Micrometer)`: Spring Boot Actuator/Micrometer 기반 JVM, HTTP, GC, Thread 지표 조회

### spring-cloud-gateway-sample 확인

gateway 컨테이너는 공유 Docker network `observability-net`에 `scg-gateway` alias로 연결되어야 합니다.

연동 계약:

- metrics: `http://scg-gateway:8080/actuator/prometheus`
- traces: `http://otel-collector:4318/v1/traces`
- Docker log labels: `logging=promtail`, `service=scg-gateway`
- actuator 확인 endpoint: `/actuator/health`, `/actuator/gateway/routes`, `/actuator/metrics`, `/actuator/prometheus`

Grafana 확인:

- Metrics: `Dashboards -> Observability -> JVM (Micrometer)`에서 `Instance=scg-gateway:8080` 선택 또는 Explore/Prometheus에서 `up{job="scg-gateway"}` 조회
- Logs: `Dashboards -> Observability -> Trace Log Search`에서 `Service=scg-gateway` 선택 또는 Explore/Loki에서 `{service="scg-gateway"}` 조회
- Traces: Loki 로그의 `traceId` derived field를 누르거나 Explore/Tempo에서 해당 trace id 조회

## 문서

- [01. Overview](docs/01-overview.md)
- [02. Run With Docker Compose](docs/02-run-with-docker-compose.md)
- [03. X-Trace-Id Propagation](docs/03-trace-id-propagation.md)
- [04. Loki Log Query](docs/04-loki-log-query.md)
- [05. Prometheus Metrics](docs/05-prometheus-metrics.md)
- [06. Tempo Tracing](docs/06-tempo-tracing.md)
