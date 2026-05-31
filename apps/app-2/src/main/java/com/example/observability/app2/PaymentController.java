package com.example.observability.app2;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
class PaymentController {
    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final WebClient webClient;

    PaymentController(WebClient.Builder builder, @Value("${app.downstream-base-url}") String downstreamBaseUrl) {
        this.webClient = builder.baseUrl(downstreamBaseUrl).build();
    }

    @GetMapping("/api/payment/{orderId}")
    Map<String, Object> payment(@PathVariable String orderId, @RequestParam(defaultValue = "none") String fail) {
        log.info("payment request received orderId={} fail={}", orderId, fail);
        if ("payment".equalsIgnoreCase(fail)) {
            log.error("payment failed orderId={}", orderId);
            throw new PaymentFailedException();
        }

        Map inventory = webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/inventory/{orderId}")
                        .queryParam("fail", fail)
                        .build(orderId))
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        log.info("payment request completed orderId={}", orderId);
        return Map.of("service", "app-2", "orderId", orderId, "status", "PAID", "inventory", inventory);
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    static class PaymentFailedException extends RuntimeException {
    }
}

