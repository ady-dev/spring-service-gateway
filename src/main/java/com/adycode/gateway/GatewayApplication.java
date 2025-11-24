package com.adycode.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway Service
 * 
 * Features:
 * - Service Discovery Integration
 * - Load Balancing (Spring Cloud LoadBalancer)
 * - Circuit Breaker (Resilience4j)
 * - Rate Limiting (Redis)
 * - Request/Response Transformation
 * - Swagger Aggregation
 * - Security (JWT)
 * 
 * @author AdyCode
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(GatewayApplication.class, args);
	}

}
