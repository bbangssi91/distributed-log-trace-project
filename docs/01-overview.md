# 01. Overview

이 실습의 목표는 분산 시스템에서 하나의 업무 요청을 로그, 메트릭, trace로 함께 추적하는 것입니다.

## 핵심 질문

운영에서 자주 필요한 질문은 다음과 같습니다.

- 특정 업무 키, 예를 들어 `order-verify-0001` 요청이 어느 서비스까지 도달했는가?
- 실패했다면 App 1, App 2, App 3 중 어디에서 실패했는가?
- 실패 시점의 HTTP 지표와 JVM 상태는 어땠는가?
- 로그에서 본 요청을 Tempo trace 화면으로 연결할 수 있는가?

## 요청 흐름

```text
Client
  -> App 1 /api/order/{orderId}
  -> App 2 /api/payment/{orderId}
  -> App 3 /api/inventory/{orderId}
```

모든 업무 API 요청은 `X-Trace-Id` 헤더가 필수입니다. 이 값은 운영에서 주문번호, 결제 요청 id, 이벤트 id 같은 비즈니스 PK 성격의 correlation id로 사용합니다.

## 관측성 구성

```text
Spring Boot JSON logs -> Promtail -> Loki -> Grafana
Spring Boot metrics   -> Prometheus -> Grafana
Spring Boot traces    -> OpenTelemetry Collector -> Tempo -> Grafana
```

## 역할

- Grafana: Loki, Prometheus, Tempo 데이터를 조회하고 dashboard로 보여줍니다.
- Loki: 애플리케이션 JSON 로그를 저장하고 LogQL로 검색합니다.
- Promtail: Docker container stdout 로그를 읽어 Loki로 보냅니다.
- Prometheus: `/actuator/prometheus` endpoint를 scrape해 JVM/HTTP metric을 저장합니다.
- OpenTelemetry Collector: 앱에서 받은 OTLP trace를 Tempo로 전달합니다.
- Tempo: App 1 -> App 2 -> App 3 span 관계를 저장합니다.

## Trace Id와 Label 설계

`X-Trace-Id`는 요청마다 달라지는 high-cardinality 값입니다. 그래서 Loki label로 저장하지 않고 JSON field로 남깁니다.

```text
Loki label:
  service, level, container, stream

JSON field:
  xTraceId, traceId, spanId, message, logger_name, thread_name
```

운영형 조회는 `service`, `level`, 시간 범위로 먼저 좁힌 뒤 `| json | xTraceId="..."`로 필터링합니다.
