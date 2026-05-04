package com.hamidou.exchangerateproxy.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hamidou.exchangerateproxy.document.ExchangeRateDocument;
import com.hamidou.exchangerateproxy.dto.ExchangeRateMessage;
import com.hamidou.exchangerateproxy.metrics.Metrics;
import com.hamidou.exchangerateproxy.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Consumer Kafka qui lit les taux de change et les indexe dans Elasticsearch.
 *
 * Equivalent de consumer_es.py (Python).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateEsConsumer {

    private final ObjectMapper objectMapper;
    private final ExchangeRateRepository exchangeRateRepository;
    private final Metrics metrics;

    @KafkaListener(
            topics = "${app.kafka.topics.rates}",
            groupId = "${app.kafka.consumer-groups.es-indexer}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(String payload) {
        metrics.incMessagesConsumed();
        try {
            ExchangeRateMessage message = objectMapper.readValue(payload, ExchangeRateMessage.class);

            log.info("Recu : {} = {}", message.getPair(), message.getRate());

            ExchangeRateDocument document = ExchangeRateDocument.builder()
                    .id(UUID.randomUUID().toString())
                    .timestamp(message.getTimestamp())
                    .ingestedAt(message.getIngestedAt())
                    .apiDate(message.getApiDate())
                    .apiTimestamp(message.getApiTimestamp())
                    .baseCurrency(message.getBaseCurrency())
                    .targetCurrency(message.getTargetCurrency())
                    .pair(message.getPair())
                    .rate(message.getRate())
                    .source(message.getSource())
                    .build();

            exchangeRateRepository.save(document);
            metrics.incMessagesIndexed();

        } catch (Exception e) {
            log.error("Erreur indexation Elasticsearch : {}", e.getMessage(), e);
            metrics.incIndexingErrors();
        }
    }
}
