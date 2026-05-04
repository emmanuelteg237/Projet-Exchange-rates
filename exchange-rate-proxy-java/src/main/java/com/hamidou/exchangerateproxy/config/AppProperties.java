package com.hamidou.exchangerateproxy.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Proprietes applicatives mappees depuis application.yaml (prefix "app").
 *
 * Equivalent du Config python (producer/config.py et consumer/config.py).
 */
@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

    private Exchange exchange = new Exchange();
    private Kafka kafka = new Kafka();
    private Elasticsearch elasticsearch = new Elasticsearch();
    private Alert alert = new Alert();

    @Getter
    @Setter
    public static class Exchange {
        private String apiUrl;
        private long apiTimeoutSeconds;
        private List<String> baseCurrencies;
        private List<String> targetCurrencies;
        private long fetchIntervalMs;
    }

    @Getter
    @Setter
    public static class Kafka {
        private Topics topics = new Topics();
        private ConsumerGroups consumerGroups = new ConsumerGroups();

        @Getter
        @Setter
        public static class Topics {
            private String rates;
            private String alerts;
        }

        @Getter
        @Setter
        public static class ConsumerGroups {
            private String esIndexer;
            private String alertDetector;
        }
    }

    @Getter
    @Setter
    public static class Elasticsearch {
        private String ratesIndex;
        private String alertsIndex;
    }

    @Getter
    @Setter
    public static class Alert {
        private double thresholdPercent;
        private double highSeverityPercent;
    }
}
