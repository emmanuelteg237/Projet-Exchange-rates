package com.hamidou.exchangerateproxy.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Configuration du RestTemplate utilise pour appeler l'API externe
 * exchangerate-api.
 */
@Configuration
public class RestTemplateConfig {

    @Value("${app.exchange.api-timeout-seconds}")
    private long apiTimeoutSeconds;

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(apiTimeoutSeconds))
                .setReadTimeout(Duration.ofSeconds(apiTimeoutSeconds))
                .build();
    }
}
