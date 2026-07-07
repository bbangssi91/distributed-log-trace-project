# 05. Prometheus Metrics

각 Spring Boot 앱은 Actuator Prometheus endpoint를 노출합니다.

```text
/actuator/prometheus
```

Prometheus 설정은 `observability/prometheus/prometheus.yml`에 있습니다.

spring-cloud-gateway-sample gateway는 공유 Docker network `observability-net`에서 다음 target으로 scrape합니다.

```text
job: scg-gateway
target: scg-gateway:8080
metrics_path: /actuator/prometheus
```

## Micrometer와 Actuator

Spring Boot Actuator는 내부적으로 Micrometer 기반 metric을 제공합니다. 이 프로젝트는 `micrometer-registry-prometheus`를 추가해 Prometheus가 scrape할 수 있는 형식으로 metric을 노출합니다.

각 앱의 주요 의존성:

```gradle
implementation 'org.springframework.boot:spring-boot-starter-actuator'
implementation 'io.micrometer:micrometer-registry-prometheus'
```

## JVM Dashboard

Grafana dashboard:

```text
Dashboards -> Observability -> JVM (Micrometer)
```

![JVM Micrometer Dashboard](./jvm_metric.png)

Dashboard 변수:

- `Instance`: `All`, `app-1:8080`, `app-2:8080`, `app-3:8080`, `scg-gateway:8080`

Dashboard 패널:

- Service Up
- Process CPU Usage
- Heap Usage
- Live Threads
- HTTP Request Rate
- HTTP 5xx Rate
- HTTP Average Latency
- JVM Memory Used
- GC Pause Time
- GC Count
- Thread States
- Process Uptime

## 확인할 PromQL 예시

HTTP 요청 수:

```promql
sum by (instance, uri, status) (
  rate(http_server_requests_seconds_count{job="spring-boot-apps", uri!="/actuator/prometheus"}[1m])
)
```

gateway scrape 상태:

```promql
up{job="scg-gateway", instance="scg-gateway:8080"}
```

gateway HTTP 요청 수:

```promql
sum by (instance, uri, status) (
  rate(http_server_requests_seconds_count{job="scg-gateway", uri!="/actuator/prometheus"}[1m])
)
```

HTTP 5xx:

```promql
sum by (instance, uri, status) (
  rate(http_server_requests_seconds_count{job="spring-boot-apps", status=~"5.."}[1m])
)
```

HTTP 평균 응답 시간:

```promql
sum by (instance, uri) (
  rate(http_server_requests_seconds_sum{job="spring-boot-apps", uri!="/actuator/prometheus"}[1m])
)
/
sum by (instance, uri) (
  rate(http_server_requests_seconds_count{job="spring-boot-apps", uri!="/actuator/prometheus"}[1m])
)
```

Heap 사용률:

```promql
100 *
sum by (instance) (jvm_memory_used_bytes{job="spring-boot-apps", area="heap"})
/
sum by (instance) (jvm_memory_max_bytes{job="spring-boot-apps", area="heap"})
```

GC pause time:

```promql
sum by (instance, gc) (
  rate(jvm_gc_pause_seconds_sum{job="spring-boot-apps"}[1m])
)
```
