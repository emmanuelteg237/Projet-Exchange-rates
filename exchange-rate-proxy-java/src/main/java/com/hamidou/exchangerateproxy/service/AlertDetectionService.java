package com.hamidou.exchangerateproxy.service;

import com.hamidou.exchangerateproxy.config.AppProperties;
import com.hamidou.exchangerateproxy.dto.ExchangeAlert;
import com.hamidou.exchangerateproxy.dto.ExchangeRateMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Detecte les variations anormales d'un taux de change.
 *
 * Equivalent de _detect_alert() (consumer_alert.py Python).
 * Conserve en memoire le dernier taux observe pour chaque paire et compare
 * la nouvelle valeur au seuil configure.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlertDetectionService {

    private final AppProperties appProperties;

    /** Cache des derniers taux : { "USD/EUR" -> 0.92, ... }. */
    private final ConcurrentMap<String, Double> lastRates = new ConcurrentHashMap<>();

    /**
     * Renvoie une alerte si la variation depasse le seuil, sinon null.
     */
    public ExchangeAlert detect(ExchangeRateMessage message) {
        if (message == null || message.getPair() == null || message.getRate() == null) {
            return null;
        }

        String pair = message.getPair();
        double currentRate = message.getRate();

        Double previousRate = lastRates.put(pair, currentRate);
        if (previousRate == null || previousRate == 0.0) {
            return null;
        }

        double variation = ((currentRate - previousRate) / previousRate) * 100.0;
        double threshold = appProperties.getAlert().getThresholdPercent();

        if (Math.abs(variation) < threshold) {
            return null;
        }

        double highSeverity = appProperties.getAlert().getHighSeverityPercent();
        String severity = Math.abs(variation) >= highSeverity ? "high" : "medium";
        String direction = variation > 0 ? "up" : "down";

        String summary = String.format(
                "Variation anormale detectee pour %s : %.4f -> %.4f (%+.2f%%)",
                pair, previousRate, currentRate, variation);

        return ExchangeAlert.builder()
                .timestamp(OffsetDateTime.now(ZoneOffset.UTC).toString())
                .alertType("rate_variation")
                .severity(severity)
                .pair(pair)
                .baseCurrency(message.getBaseCurrency())
                .targetCurrency(message.getTargetCurrency())
                .previousRate(previousRate)
                .currentRate(currentRate)
                .variationPercent(round(variation, 4))
                .direction(direction)
                .message(summary)
                .build();
    }

    private double round(double value, int decimals) {
        double factor = Math.pow(10, decimals);
        return Math.round(value * factor) / factor;
    }
}
