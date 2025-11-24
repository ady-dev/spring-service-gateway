package com.adycode.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Gateway Route Configuration
 * Defines all routes for the gateway
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class GatewayRouteConfig {
    private final CustomGatewayProperties customGatewayProperties;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        log.info("Configuring custom gateway routes");

        return builder.routes()
            // Discovery Service
            .route("discovery-service", r -> r
                .path("/discovery-service/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .addRequestHeader("X-Gateway-Service", "discovery-service")
                    .circuitBreaker(c -> c
                        .setName("discoveryCircuitBreaker")
                        .setFallbackUri("forward:/fallback/discovery-service")
                    )
                )
                .uri("lb://discovery-service")
            )
            
            // User Service (with rate limiting)
            .route("user-service", r -> r
                .path("/user-service/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .addRequestHeader("X-Gateway-Service", "user-service")
                    .requestRateLimiter(rl -> rl
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(ipKeyResolver())
                    )
                    .circuitBreaker(c -> c
                        .setName("userCircuitBreaker")
                        .setFallbackUri("forward:/fallback/user-service")
                    )
                )
                .uri("lb://user-service")
            )
            
            // Order Service (with rate limiting)
            .route("order-service", r -> r
                .path("/order-service/**")
                .filters(f -> f
                    .stripPrefix(1)
                    .addRequestHeader("X-Gateway-Service", "order-service")
                    .requestRateLimiter(rl -> rl
                        .setRateLimiter(redisRateLimiter())
                        .setKeyResolver(ipKeyResolver())
                    )
                    .circuitBreaker(c -> c
                        .setName("orderCircuitBreaker")
                        .setFallbackUri("forward:/fallback/order-service")
                    )
                )
                .uri("lb://order-service")
            )
            
            .build();
    }

    /**
     * Redis Rate Limiter
     * 
     * CRITICAL: burstCapacity MUST be >= replenishRate
     */
    @Bean
    public RedisRateLimiter redisRateLimiter() {
        int replenishRate = customGatewayProperties.getRateLimit().getDefaultLimit();
        int burstCapacity = customGatewayProperties.getRateLimit().getDefaultBurstCapacity();
        
        // Validate
        if (burstCapacity < replenishRate) {
            log.warn("burstCapacity ({}) is less than replenishRate ({}). Setting burstCapacity = replenishRate * 2", 
                burstCapacity, replenishRate);
            burstCapacity = replenishRate * 2;
        }
        
        log.info("Creating RedisRateLimiter: replenishRate={}, burstCapacity={}", replenishRate, burstCapacity);
        
        return new RedisRateLimiter(replenishRate, burstCapacity);
    }

    /**
     * IP-based Key Resolver
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = exchange.getRequest()
                .getRemoteAddress() != null 
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            
            log.debug("Rate limit key (IP): {}", ip);
            return Mono.just(ip);
        };
    }
}
