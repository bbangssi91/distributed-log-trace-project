package com.example.observability.app1;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final WebClient webClient;

    OrderController(WebClient.Builder builder, @Value("${app.downstream-base-url}") String downstreamBaseUrl) {
        this.webClient = builder.baseUrl(downstreamBaseUrl).build();
    }

    @GetMapping("/api/order/{orderId}")
    Map<String, Object> order(@PathVariable String orderId, @RequestParam(defaultValue = "none") String fail) {
        log.info("order request received orderId={} fail={}", orderId, fail);

        Map payment = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/payment/{orderId}")
                        .queryParam("fail", fail)
                        .build(orderId))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        log.info("order request completed orderId={}", orderId);
        return Map.of("service", "app-1", "orderId", orderId, "payment", payment);
    }
}

