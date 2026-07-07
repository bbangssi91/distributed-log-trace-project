# 04. Loki Log Query

Grafana에 접속한 뒤 `Trace Log Search` dashboard 또는 Explore의 Loki datasource에서 로그를 확인합니다.

![Trace Log Search Dashboard](./log_trace.png)

## Dashboard 조회

Grafana dashboard:

```text
Dashboards -> Observability -> Trace Log Search
```

변수:

- `X-Trace-Id`: 조회할 업무 correlation id
- `Service`: `All`, `app-1`, `app-2`, `app-3`, `scg-gateway`
- `Level`: `All`, `INFO`, `WARN`, `ERROR`, `DEBUG`

Dashboard 패널 쿼리:

```logql
{service=~"$service", level=~"$level"}
| json
| xTraceId="$xTraceId"
| line_format "[{{.serviceName}}] | [{{.level}}] | {{.message}}"
```

## Explore에서 직접 조회

정상 요청 로그:

```logql
{service=~"app-1|app-2|app-3", level=~"INFO|WARN|ERROR|DEBUG"}
| json
| xTraceId="order-verify-0001"
| line_format "[{{.serviceName}}] | [{{.level}}] | {{.message}}"
```

에러 로그만 조회:

```logql
{service=~"app-1|app-2|app-3", level="ERROR"}
| json
| xTraceId="order-fail-inventory-0001"
| line_format "[{{.serviceName}}] | [{{.level}}] | {{.message}}"
```

서비스별 조회:

```logql
{service="app-2", level=~"INFO|ERROR"}
| json
| xTraceId="order-verify-0001"
| line_format "[{{.serviceName}}] | [{{.level}}] | {{.message}}"
```

spring-cloud-gateway-sample gateway 로그:

```logql
{service="scg-gateway"}
| json
| line_format "[{{.serviceName}}] | [{{.level}}] | traceId={{.traceId}} | {{.message}}"
```

## Label 설계 주의

`X-Trace-Id`는 요청마다 달라지는 high-cardinality 값이므로 Loki label로 올리지 않습니다.

```text
권장 label:
  service, level, container, stream

JSON field로 조회할 값:
  xTraceId, traceId, spanId, orderId, errorCode
```

검색은 `service`, `level`, 시간 범위로 먼저 좁힌 뒤 JSON field를 필터링합니다.
