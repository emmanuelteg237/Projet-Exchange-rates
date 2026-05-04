package com.hamidou.exchangerateproxy.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hamidou.exchangerateproxy.config.AppProperties;
import com.hamidou.exchangerateproxy.dto.ExchangeRateApiResponse;
import com.hamidou.exchangerateproxy.dto.ExchangeRateMessage;
import com.hamidou.exchangerateproxy.metrics.Metrics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Producer Kafka des taux de change.
 *
 * Equivalent du publish_rates() de producer.py (Python).
 * Pour chaque paire (base, cible) il construit un ExchangeRateMessage
 * et le publie sur le topic configure dans application.yaml.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final Metrics metrics;

    /**
     * Publie chaque taux contenu dans la reponse API comme un message
     * Kafka separe.
     *
     * @return le nombre de messages effectivement publies
     */
    public int publishRates(ExchangeRateApiResponse apiResponse, String baseCurrency) {

        if (apiResponse == null || apiResponse.getRates() == null) {
            log.warn("Pas de taux a publier pour {}", baseCurrency);
            return 0;
        }

        long apiTimestamp = apiResponse.getTimeLastUpdated() != null
                ? apiResponse.getTimeLastUpdated()
                : Instant.now().getEpochSecond();

        String topic = appProperties.getKafka().getTopics().getRates();
        int success = 0;

        for (var entry : apiResponse.getRates().entrySet()) {
            String targetCurrency = entry.getKey();
            Double rate = entry.getValue();

            if (!appProperties.getExchange().getTargetCurrencies().contains(targetCurrency)) {
                continue;
            }
            if (targetCurrency.equals(baseCurrency)) {
                continue;
            }

            try {
                ExchangeRateMessage message = ExchangeRateMessage.build(
                        baseCurrency, targetCurrency, rate, apiTimestamp);

                if (!message.isValid()) {
                    log.warn("Message invalide ignore : {}", message);
                    metrics.incMessagesFailed();
                    continue;
                }

                String key = baseCurrency + "-" + targetCurrency;
                String payload = objectMapper.writeValueAsString(message);

                kafkaTemplate.send(topic, key, payload);

                success++;
                metrics.incMessagesSent();

            } catch (JsonProcessingException e) {
                log.error("Erreur serialisation JSON pour {}/{} : {}",
                        baseCurrency, targetCurrency, e.getMessage());
                metrics.incMessagesFailed();
            } catch (Exception e) {
                log.error("Erreur Kafka pour {}/{} : {}",
                        baseCurrency, targetCurrency, e.getMessage());
                metrics.incMessagesFailed();
            }
        }

        kafkaTemplate.flush();
        log.info("{} taux publies pour {} sur le topic '{}'", success, baseCurrency, topic);
        return success;
    }
}
