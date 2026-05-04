package com.hamidou.exchangerateproxy.controller;

import com.hamidou.exchangerateproxy.dto.ExchangeRateApiResponse;
import com.hamidou.exchangerateproxy.producer.ExchangeRateProducer;
import com.hamidou.exchangerateproxy.service.ExchangeRateApiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controleur REST pour declencher manuellement la collecte et la
 * publication des taux de change.
 */
@RestController
@RequestMapping("/rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateApiService exchangeRateApiService;
    private final ExchangeRateProducer exchangeRateProducer;

    @GetMapping("/latest")
    public ResponseEntity<ExchangeRateApiResponse> getLatestRates(
            @RequestParam(defaultValue = "USD") String base) {
        return ResponseEntity.ok(exchangeRateApiService.fetchRates(base.toUpperCase()));
    }

    @PostMapping("/publish")
    public ResponseEntity<String> publishRates(
            @RequestParam(defaultValue = "USD") String base) {

        String upper = base.toUpperCase();
        ExchangeRateApiResponse response = exchangeRateApiService.fetchRates(upper);
        if (response == null) {
            return ResponseEntity.badRequest()
                    .body("Echec de l'appel API pour " + upper);
        }
        int count = exchangeRateProducer.publishRates(response, upper);
        return ResponseEntity.ok(count + " taux publies pour " + upper);
    }
}
