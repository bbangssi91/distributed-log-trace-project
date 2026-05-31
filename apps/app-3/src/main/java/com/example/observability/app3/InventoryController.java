package com.example.observability.app3;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class InventoryController {
    private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

    @GetMapping("/api/inventory/{orderId}")
    Map<String, Object> inventory(@PathVariable String orderId, @RequestParam(defaultValue = "none") String fail) {
        log.info("inventory request received orderId={} fail={}", orderId, fail);
        if ("inventory".equalsIgnoreCase(fail)) {
            log.error("inventory failed orderId={}", orderId);
            throw new InventoryFailedException();
        }

        log.info("inventory request completed orderId={}", orderId);
        return Map.of("service", "app-3", "orderId", orderId, "status", "RESERVED");
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    static class InventoryFailedException extends RuntimeException {
    }
}

