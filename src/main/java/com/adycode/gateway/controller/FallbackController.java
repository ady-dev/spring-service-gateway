package com.adycode.gateway.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Fallback Controller
 * Handles circuit breaker fallback responses
 */
@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {
    /**
     * Generic fallback for all services
     */
    @GetMapping("/{serviceName}")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(@PathVariable String serviceName) {
        log.warn("Fallback triggered for service: {}", serviceName);
        
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SERVICE_UNAVAILABLE");
        response.put("message", "Service " + serviceName + " is temporarily unavailable");
        response.put("timestamp", LocalDateTime.now());
        response.put("fallback", true);
        
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(response));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, String>>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "gateway-fallback");
        
        return Mono.just(ResponseEntity.ok(response));
    }
}
