# 02. Run With Docker Compose

## Quick start

Docker Desktop을 먼저 실행한 뒤 아래 명령을 실행합니다.

```bash
docker network inspect observability-net >/dev/null 2>&1 || docker network create observability-net
docker compose up --build -d
```

`observability-net`은 spring-cloud-gateway-sample gateway와 관측성 스택이 함께 사용하는 Docker network입니다.

## 포트

- App 1: http://localhost:18081
- App 2: http://localhost:18082
- App 3: http://localhost:18083
- Grafana: http://localhost:3000
- Prometheus: http://localhost:9090
- Loki: http://localhost:3100
- Tempo: http://localhost:3200

## spring-cloud-gateway-sample 연동 계약

gateway 컨테이너는 이 프로젝트를 수정하지 않고 별도 Compose에서 실행하되, 다음 계약으로 `observability-net`에 연결되어야 합니다.

- network alias: `scg-gateway`
- metrics endpoint: `http://scg-gateway:8080/actuator/prometheus`
- trace export endpoint: `http://otel-collector:4318/v1/traces`
- Docker log labels: `logging=promtail`, `service=scg-gateway`
- actuator 확인 endpoint: `/actuator/health`, `/actuator/gateway/routes`, `/actuator/metrics`, `/actuator/prometheus`

## 정상 요청

```bash
curl -H 'X-Trace-Id: order-verify-0001' http://localhost:18081/api/order/1001
```

## 실패 요청

App 2에서 실패:

```bash
curl -H 'X-Trace-Id: order-fail-payment-0001' 'http://localhost:18081/api/order/1002?fail=payment'
```

App 3에서 실패:

```bash
curl -H 'X-Trace-Id: order-fail-inventory-0001' 'http://localhost:18081/api/order/1003?fail=inventory'
```

## 헤더 누락 확인

```bash
curl -i http://localhost:18081/api/order/1001
```

`X-Trace-Id`가 없으면 `400 Bad Request`가 반환됩니다.

## Grafana Dashboard

Grafana 접속 정보:

```text
URL: http://localhost:3000
ID: admin
PW: admin
```

Provisioning dashboard:

- `Trace Log Search`: `X-Trace-Id`로 App 1, App 2, App 3 로그 흐름 조회
- `JVM (Micrometer)`: HTTP/JVM/GC/Thread metric 조회

## 설정 검증

컨테이너를 띄우기 전에 Compose 설정이 정상적으로 해석되는지 확인할 수 있습니다.

```bash
docker compose config
```

컨테이너 상태 확인:

```bash
docker compose ps
```
