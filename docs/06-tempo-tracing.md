# 06. Tempo Tracing

Spring Boot 앱은 Micrometer Tracing과 OpenTelemetry exporter를 사용해 trace를 OTLP HTTP로 OpenTelemetry Collector에 전송합니다.

```text
App 1/2/3 -> OpenTelemetry Collector -> Tempo -> Grafana
spring-cloud-gateway-sample gateway -> OpenTelemetry Collector -> Tempo -> Grafana
```

gateway trace export endpoint는 `http://otel-collector:4318/v1/traces`입니다. gateway 컨테이너가 `observability-net`에 연결되어 있으면 `otel-collector` 이름으로 이 프로젝트의 collector에 접근할 수 있습니다.

## 확인 방법

1. `X-Trace-Id`를 넣어 App 1에 요청합니다.
2. Grafana의 `Trace Log Search` dashboard에서 `X-Trace-Id`로 로그를 조회합니다.
3. 로그 상세에서 `traceId` 값을 확인합니다.
4. Grafana Explore에서 Tempo datasource를 선택합니다.
5. 해당 `traceId`로 App 1 -> App 2 -> App 3 호출 흐름을 확인합니다.

## Loki에서 traceId 확인

```logql
{service=~"app-1|app-2|app-3", level=~"INFO|ERROR"}
| json
| xTraceId="order-verify-0001"
| line_format "[{{.serviceName}}] | traceId={{.traceId}} | spanId={{.spanId}} | {{.message}}"
```

gateway traceId 확인:

```logql
{service="scg-gateway"}
| json
| line_format "[{{.serviceName}}] | traceId={{.traceId}} | spanId={{.spanId}} | {{.message}}"
```

## Trace와 로그의 역할

Loki는 다음 질문에 답합니다.

```text
이 업무 요청에서 어떤 로그가 찍혔는가?
```

Tempo는 다음 질문에 답합니다.

```text
이 요청이 어떤 서비스와 span을 거쳤는가?
각 span에서 시간이 얼마나 걸렸는가?
어느 span에서 실패했는가?
```

Grafana datasource provisioning에는 Loki 로그의 `traceId`를 Tempo로 연결하는 derived field가 포함되어 있습니다.
