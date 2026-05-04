package com.hamidou.exchangerateproxy.service;

import com.hamidou.exchangerateproxy.config.AppProperties;
import com.hamidou.exchangerateproxy.dto.ExchangeRateApiResponse;
import com.hamidou.exchangerateproxy.metrics.Metrics;
import com.hamidou.exchangerateproxy.producer.ExchangeRateProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Scheduler qui declenche periodiquement la collecte des taux et leur
 * publication sur Kafka.
 *
 * Equivalent de la boucle while running: du producer.py (Python).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateScheduler {

    private final ExchangeRateApiService exchangeRateApiService;
    private final ExchangeRateProducer exchangeRateProducer;
    private final AppProperties appProperties;
    private final Metrics metrics;

    private final AtomicLong iteration = new AtomicLong(0);

    @Scheduled(fixedRateString = "${app.exchange.fetch-interval-ms}")
    public void fetchAndPublish() {
        long current = iteration.incrementAndGet();
        log.info("=== Iteration #{} ===", current);

        for (String baseCurrency : appProperties.getExchange().getBaseCurrencies()) {
            try {
                ExchangeRateApiResponse response = exchangeRateApiService.fetchRates(baseCurrency);
                if (response != null) {
                    exchangeRateProducer.publishRates(response, baseCurrency);
                }
            } catch (Exception e) {
                log.error("Erreur sur {} apres tous les retries : {}",
                        baseCurrency, e.getMessage());
            }
        }

        if (current % 5 == 0) {
            metrics.display();
        }
    }
}
