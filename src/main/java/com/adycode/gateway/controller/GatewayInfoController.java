package com.adycode.gateway.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Gateway Information Controller
 * Provides information about gateway routes and configuration
 */
@Slf4j
@RestController
@RequestMapping("/gateway")
@RequiredArgsConstructor
public class GatewayInfoController {
    private final RouteLocator routeLocator;

    /**
     * Get all configured routes
     */
    @GetMapping("/routes")
    public Mono<ResponseEntity<Map<String, Object>>> getRoutes() {
        return routeLocator.getRoutes()
            .collectList()
            .map(routes -> {
                Map<String, Object> response = new HashMap<>();
                response.put("totalRoutes", routes.size());
                response.put("routes", routes.stream()
                    .map(this::mapRoute)
                    .toList());
                
                return ResponseEntity.ok(response);
            });
    }

    /**
     * Gateway health check
     */
    @GetMapping("/health")
    public Mono<ResponseEntity<Map<String, String>>> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "gateway-service");
        
        return Mono.just(ResponseEntity.ok(health));
    }

    /**
     * Gateway info
     */
    @GetMapping("/info")
    public Mono<ResponseEntity<Map<String, Object>>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "API Gateway");
        info.put("version", "1.0.0");
        info.put("description", "Spring Cloud Gateway");
        info.put("features", List.of(
            "Service Discovery",
            "Load Balancing",
            "Circuit Breaker",
            "Rate Limiting",
            "Request/Response Transformation",
            "Swagger Aggregation"
        ));
        
        return Mono.just(ResponseEntity.ok(info));
    }

    private Map<String, Object> mapRoute(Route route) {
        Map<String, Object> routeMap = new HashMap<>();
        routeMap.put("id", route.getId());
        routeMap.put("uri", route.getUri().toString());
        routeMap.put("order", route.getOrder());
        routeMap.put("predicates", route.getPredicate().toString());
        return routeMap;
    }
}
