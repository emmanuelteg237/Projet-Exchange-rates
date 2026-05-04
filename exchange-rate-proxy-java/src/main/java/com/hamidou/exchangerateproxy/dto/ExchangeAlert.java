package com.hamidou.exchangerateproxy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Alerte de variation anormale d'un taux de change.
 *
 * Equivalent du dict construit dans consumer_alert.py (Python).
 * Publiee sur le topic Kafka "exchange-alerts" et indexee dans
 * l'index Elasticsearch "exchange-alerts".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeAlert {

    @JsonProperty("@timestamp")
    private String timestamp;

    @JsonProperty("alert_type")
    private String alertType;

    private String severity;

    private String pair;

    @JsonProperty("base_currency")
    private String baseCurrency;

    @JsonProperty("target_currency")
    private String targetCurrency;

    @JsonProperty("previous_rate")
    private Double previousRate;

    @JsonProperty("current_rate")
    private Double currentRate;

    @JsonProperty("variation_percent")
    private Double variationPercent;

    private String direction;

    private String message;
}
