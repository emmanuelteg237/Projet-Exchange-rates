package com.hamidou.exchangerateproxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Classe principale de l'application Spring Boot.
 *
 * Pipeline temps reel :
 *   API exchangerate-api -> Kafka -> Elasticsearch -> Kibana
 */
@SpringBootApplication
@EnableScheduling
public class ExchangeRateProxyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExchangeRateProxyApplication.class, args);
    }
}
