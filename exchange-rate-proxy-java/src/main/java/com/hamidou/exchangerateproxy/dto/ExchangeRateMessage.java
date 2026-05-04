package com.hamidou.exchangerateproxy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Message Kafka publie sur le topic "exchange-rates".
 *
 * Equivalent de la classe Python ExchangeRateMessage (producer/schemas.py).
 * Le champ "@timestamp" est utilise par Kibana comme champ temporel.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateMessage {

    @JsonProperty("base_currency")
    private String baseCurrency;

    @JsonProperty("target_currency")
    private String targetCurrency;

    private Double rate;

    private String pair;

    @JsonProperty("api_timestamp")
    private Long apiTimestamp;

    @JsonProperty("api_date")
    private String apiDate;

    @JsonProperty("ingested_at")
    private String ingestedAt;

    @JsonProperty("@timestamp")
    private String timestamp;

    private String source;

    /**
     * Construit un message a partir des donnees brutes.
     */
    public static ExchangeRateMessage build(String baseCurrency,
                                            String targetCurrency,
                                            double rate,
                                            long apiTimestamp) {

        String apiDate = OffsetDateTime
                .ofInstant(Instant.ofEpochSecond(apiTimestamp), ZoneOffset.UTC)
                .toString();
        String now = OffsetDateTime.now(ZoneOffset.UTC).toString();

        return ExchangeRateMessage.builder()
                .baseCurrency(baseCurrency)
                .targetCurrency(targetCurrency)
                .rate(rate)
                .pair(baseCurrency + "/" + targetCurrency)
                .apiTimestamp(apiTimestamp)
                .apiDate(apiDate)
                .ingestedAt(now)
                .timestamp(now)
                .source("exchangerate-api.com")
                .build();
    }

    /**
     * Verifie que les champs requis sont presents.
     */
    public boolean isValid() {
        return baseCurrency != null
                && targetCurrency != null
                && rate != null
                && pair != null
                && ingestedAt != null
                && timestamp != null;
    }
}
