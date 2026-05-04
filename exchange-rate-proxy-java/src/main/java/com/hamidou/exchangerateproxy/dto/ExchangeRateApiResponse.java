package com.hamidou.exchangerateproxy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Reponse JSON brute de l'API exchangerate-api.com.
 *
 * Exemple :
 *   {
 *     "base": "USD",
 *     "date": "2024-01-15",
 *     "time_last_updated": 1705276800,
 *     "rates": { "EUR": 0.92, "GBP": 0.78, ... }
 *   }
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExchangeRateApiResponse {

    private String base;

    private String date;

    @JsonProperty("time_last_updated")
    private Long timeLastUpdated;

    private Map<String, Double> rates;
}
