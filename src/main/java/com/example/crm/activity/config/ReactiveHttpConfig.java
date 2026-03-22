package com.example.crm.activity.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.netty.http.client.HttpClient;

/**
 * Shared {@link WebClient} setup for non-blocking outbound HTTP (partner APIs, webhooks, etc.).
 * Decorate calls with Resilience4j (e.g. {@code CircuitBreakerOperator}) the same way as the DB path.
 */
@Configuration
public class ReactiveHttpConfig {

    @Bean
    public WebClient.Builder webClientBuilder() {
        HttpClient httpClient =
                HttpClient.create().responseTimeout(Duration.ofSeconds(8));
        return WebClient.builder().clientConnector(new ReactorClientHttpConnector(httpClient));
    }
}
