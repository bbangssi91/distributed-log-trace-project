# 03. X-Trace-Id Propagation

이 프로젝트에서 `X-Trace-Id`는 업무 API 요청의 필수 헤더입니다.

## 동작 방식

1. `XTraceIdFilter`가 inbound HTTP 요청의 `X-Trace-Id`를 검사합니다.
2. 값이 없으면 `400 Bad Request`를 반환합니다.
3. 값이 있으면 MDC의 `xTraceId`에 저장합니다.
4. `WebClient` filter가 downstream 요청에 같은 `X-Trace-Id`를 전달합니다.
5. Logback JSON 로그에 `xTraceId`, OpenTelemetry `traceId`, `spanId`가 함께 기록됩니다.

## 호출 흐름

```text
Client
  -- X-Trace-Id --> App 1
  -- X-Trace-Id --> App 2
  -- X-Trace-Id --> App 3
```

## 왜 X-Trace-Id와 OTel traceId를 둘 다 쓰는가

`X-Trace-Id`는 운영자가 업무 데이터 기준으로 검색하기 좋은 id입니다. 예를 들어 주문번호, 결제 요청 id, 이벤트 id 같은 PK 성격의 값을 넣을 수 있습니다.

OpenTelemetry `traceId`는 Tempo가 span 관계를 시각화하기 위해 사용하는 표준 id입니다. 두 값을 모두 로그에 남기면 다음 흐름이 가능합니다.

```text
업무 id인 X-Trace-Id로 Loki 로그 검색
  -> 로그 안의 traceId 확인
  -> Tempo에서 같은 traceId로 분산 호출 흐름 확인
```

## Loki 저장 방식

`xTraceId`, `traceId`, `spanId`는 요청마다 값이 달라지는 high-cardinality 값이므로 Loki label로 올리지 않습니다. JSON field로 남긴 뒤 LogQL에서 `| json`으로 파싱해 필터링합니다.
