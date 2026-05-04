package com.hamidou.exchangerateproxy.controller;

import com.hamidou.exchangerateproxy.metrics.Metrics;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Expose les compteurs internes de l'application.
 *
 * Equivalent du Metrics.display() Python sous forme d'API REST.
 */
@RestController
@RequestMapping("/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final Metrics metrics;

    @GetMapping("/snapshot")
    public Map<String, Long> snapshot() {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("api_calls_total", metrics.getApiCallsTotal().get());
        map.put("api_errors_total", metrics.getApiErrorsTotal().get());
        map.put("messages_sent_total", metrics.getMessagesSentTotal().get());
        map.put("messages_failed_total", metrics.getMessagesFailedTotal().get());
        map.put("messages_consumed_total", metrics.getMessagesConsumedTotal().get());
        map.put("messages_indexed_total", metrics.getMessagesIndexedTotal().get());
        map.put("indexing_errors_total", metrics.getIndexingErrorsTotal().get());
        map.put("messages_processed_total", metrics.getMessagesProcessedTotal().get());
        map.put("alerts_triggered_total", metrics.getAlertsTriggeredTotal().get());
        return map;
    }
}
