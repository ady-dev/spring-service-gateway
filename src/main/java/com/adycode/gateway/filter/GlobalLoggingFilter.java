package com.adycode.gateway.filter;

import java.util.UUID;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Global Logging Filter
 * Logs all requests passing through the gateway
 */
@Slf4j
@Component
public class GlobalLoggingFilter implements GlobalFilter, Ordered {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Generate correlation ID
        String correlationId = UUID.randomUUID().toString();
        
        log.info("========== Gateway Request ==========");
        log.info("Correlation ID: {}", correlationId);
        log.info("Request Method: {}", request.getMethod());
        log.info("Request URI: {}", request.getURI());
        log.info("Request Path: {}", request.getPath());
        log.info("Remote Address: {}", request.getRemoteAddress());
        log.info("Headers: {}", request.getHeaders());
        
        // Add correlation ID to request
        ServerHttpRequest mutatedRequest = request.mutate()
            .header("X-Correlation-ID", correlationId)
            .build();
        
        ServerWebExchange mutatedExchange = exchange.mutate()
            .request(mutatedRequest)
            .build();
        
        long startTime = System.currentTimeMillis();
        
        return chain.filter(mutatedExchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            
            log.info("========== Gateway Response ==========");
            log.info("Correlation ID: {}", correlationId);
            log.info("Status Code: {}", exchange.getResponse().getStatusCode());
            log.info("Duration: {} ms", duration);
            log.info("======================================");
        }));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
