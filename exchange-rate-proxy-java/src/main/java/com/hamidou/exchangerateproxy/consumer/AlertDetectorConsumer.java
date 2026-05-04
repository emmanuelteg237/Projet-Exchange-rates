package com.hamidou.exchangerateproxy.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hamidou.exchangerateproxy.document.ExchangeAlertDocument;
import com.hamidou.exchangerateproxy.dto.ExchangeAlert;
import com.hamidou.exchangerateproxy.dto.ExchangeRateMessage;
import com.hamidou.exchangerateproxy.metrics.Metrics;
import com.hamidou.exchangerateproxy.producer.AlertProducer;
import com.hamidou.exchangerateproxy.repository.ExchangeAlertRepository;
import com.hamidou.exchangerateproxy.service.AlertDetectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka qui detecte les variations anormales et publie des alertes.
 *
 * Equivalent de consumer_alert.py (Python).
 * Lit le topic "exchange-rates", utilise AlertDetectionService pour decider
 * si une alerte doit etre emise, puis :
 *   - publie l'alerte sur le topic "exchange-alerts" via AlertProducer
 *   - indexe l'alerte dans Elasticsearch via ExchangeAlertRepository
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertDetectorConsumer {

    private final ObjectMapper objectMapper;
    private final AlertDetectionService alertDetectionService;
    private final AlertProducer alertProducer;
    private final ExchangeAlertRepository exchangeAlertRepository;
    private final Metrics metrics;

    @KafkaListener(
            topics = "${app.kafka.topics.rates}",
            groupId = "${app.kafka.consumer-groups.alert-detector}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(String payload) {
        metrics.incMessagesProcessed();
        try {
            ExchangeRateMessage message = objectMapper.readValue(payload, ExchangeRateMessage.class);

            ExchangeAlert alert = alertDetectionService.detect(message);
            if (alert == null) {
                return;
            }

            metrics.incAlertsTriggered();
            log.warn(alert.getMessage());

            alertProducer.publishAlert(alert);

            ExchangeAlertDocument document = ExchangeAlertDocument.builder()
                    .id(UUID.randomUUID().toString())
                    .timestamp(alert.getTimestamp())
                    .alertType(alert.getAlertType())
                    .severity(alert.getSeverity())
                    .pair(alert.getPair())
                    .baseCurrency(alert.getBaseCurrency())
                    .targetCurrency(alert.getTargetCurrency())
                    .previousRate(alert.getPreviousRate())
                    .currentRate(alert.getCurrentRate())
                    .variationPercent(alert.getVariationPercent())
                    .direction(alert.getDirection())
                    .message(alert.getMessage())
                    .build();

            exchangeAlertRepository.save(document);

        } catch (Exception e) {
            log.error("Erreur traitement alerte : {}", e.getMessage(), e);
        }
    }
}
