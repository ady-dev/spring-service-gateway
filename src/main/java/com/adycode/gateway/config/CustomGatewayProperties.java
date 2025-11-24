package com.adycode.gateway.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Custom Gateway Configuration Properties
 * Type-safe configuration for custom gateway settings
 * 
 * Note: Named "CustomGatewayProperties" to avoid conflict with
 * Spring Cloud Gateway's internal "GatewayProperties" bean
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "custom-gateway")
public class CustomGatewayProperties {
    /**
     * Enable/disable custom gateway features
     */
    private boolean enabled = true;

    /**
     * Rate limiting configuration
     */
    private RateLimit rateLimit = new RateLimit();

    /**
     * Circuit breaker configuration
     */
    private CircuitBreaker circuitBreaker = new CircuitBreaker();

    /**
     * CORS configuration
     */
    private Cors cors = new Cors();

    /**
     * Custom routes configuration
     */
    private Map<String, RouteConfig> routes = new HashMap<>();

    @Data
    public static class RateLimit {
        private boolean enabled = true;
        private int defaultLimit = 100;
        private int defaultBurstCapacity = 200;
        private int defaultRefreshInterval = 1; // seconds
        private String redisKeyPrefix = "gateway:rate-limit:";
    }

    @Data
    public static class CircuitBreaker {
        private boolean enabled = true;
        private int slidingWindowSize = 100;
        private int minimumNumberOfCalls = 10;
        private int failureRateThreshold = 50;
        private int waitDurationInOpenState = 30; // seconds
    }

    @Data
    public static class Cors {
        private boolean enabled = true;
        private List<String> allowedOrigins = new ArrayList<>();
        private List<String> allowedMethods = List.of("GET", "POST", "PUT", "DELETE", "OPTIONS");
        private List<String> allowedHeaders = List.of("*");
        private boolean allowCredentials = true;
        private long maxAge = 3600;
    }

    @Data
    public static class RouteConfig {
        private String uri;
        private List<String> predicates = new ArrayList<>();
        private List<String> filters = new ArrayList<>();
        private int order = 0;
    }
}
