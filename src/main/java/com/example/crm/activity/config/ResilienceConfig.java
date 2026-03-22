package com.example.crm.activity.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ResilienceConfig {

    public static final String ACTIVITY_FEED_DB = "activityFeedDb";

    @Bean
    public CircuitBreaker activityFeedCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker(ACTIVITY_FEED_DB);
    }
}
