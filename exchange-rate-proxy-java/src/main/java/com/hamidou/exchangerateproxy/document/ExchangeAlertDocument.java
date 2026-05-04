package com.hamidou.exchangerateproxy.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

/**
 * Document Elasticsearch representant une alerte de variation
 * anormale d'un taux de change.
 *
 * Mapping derive de ALERT_INDEX_MAPPING (consumer/consumer_alert.py).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "#{@appProperties.elasticsearch.alertsIndex}")
public class ExchangeAlertDocument {

    @Id
    private String id;

    @Field(type = FieldType.Date, format = DateFormat.date_time, name = "@timestamp")
    private String timestamp;

    @Field(type = FieldType.Keyword, name = "alert_type")
    private String alertType;

    @Field(type = FieldType.Keyword)
    private String severity;

    @Field(type = FieldType.Keyword)
    private String pair;

    @Field(type = FieldType.Keyword, name = "base_currency")
    private String baseCurrency;

    @Field(type = FieldType.Keyword, name = "target_currency")
    private String targetCurrency;

    @Field(type = FieldType.Double, name = "previous_rate")
    private Double previousRate;

    @Field(type = FieldType.Double, name = "current_rate")
    private Double currentRate;

    @Field(type = FieldType.Double, name = "variation_percent")
    private Double variationPercent;

    @Field(type = FieldType.Keyword)
    private String direction;

    @Field(type = FieldType.Text)
    private String message;
}
