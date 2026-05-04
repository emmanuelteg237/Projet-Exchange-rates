package com.hamidou.exchangerateproxy.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hamidou.exchangerateproxy.config.AppProperties;
import com.hamidou.exchangerateproxy.dto.ExchangeAlert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Producer Kafka pour le topic des alertes.
 *
 * Equivalent du _publish_alert() de consumer_alert.py (partie Kafka).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AlertProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    /**
     * Publie une alerte sur le topic configure dans application.yaml.
     */
    public void publishAlert(ExchangeAlert alert) {
        String topic = appProperties.getKafka().getTopics().getAlerts();

        try {
            String payload = objectMapper.writeValueAsString(alert);
            kafkaTemplate.send(topic, alert.getPair(), payload);
            kafkaTemplate.flush();
            log.info("Alerte publiee sur le topic '{}' : {}", topic, alert.getMessage());
        } catch (JsonProcessingException e) {
            log.error("Erreur serialisation JSON de l'alerte : {}", e.getMessage());
        } catch (Exception e) {
            log.error("Erreur publication Kafka de l'alerte : {}", e.getMessage());
        }
    }
}
