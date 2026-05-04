package com.hamidou.exchangerateproxy.service;

import com.hamidou.exchangerateproxy.config.AppProperties;
import com.hamidou.exchangerateproxy.dto.ExchangeRateApiResponse;
import com.hamidou.exchangerateproxy.metrics.Metrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service charge d'appeler l'API externe exchangerate-api.
 *
 * Equivalent du fetch_rates() de producer.py (Python).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateApiService {

    private final RestTemplate restTemplate;
    private final AppProperties appProperties;
    private final Metrics metrics;

    /**
     * Recupere les taux pour une devise de base donnee.
     *
     * @return la reponse de l'API, ou null en cas d'echec
     */
    public ExchangeRateApiResponse fetchRates(String baseCurrency) {
        String url = appProperties.getExchange().getApiUrl() + "/" + baseCurrency;
        metrics.incApiCalls();
        try {
            ExchangeRateApiResponse response = restTemplate.getForObject(
                    url, ExchangeRateApiResponse.class);

            if (response != null && response.getRates() != null) {
                log.info("API OK pour {} ({} devises)",
                        baseCurrency, response.getRates().size());
            }
            return response;
        } catch (Exception e) {
            metrics.incApiErrors();
            log.error("Erreur API pour {} : {}", baseCurrency, e.getMessage());
            return null;
        }
    }
}
