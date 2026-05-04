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
 * Document Elasticsearch represantant un taux de change indexe.
 *
 * Mapping derive de INDEX_MAPPING (consumer/consumer_es.py).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(indexName = "#{@appProperties.elasticsearch.ratesIndex}")
public class ExchangeRateDocument {

    @Id
    private String id;

    @Field(type = FieldType.Date, format = DateFormat.date_time, name = "@timestamp")
    private String timestamp;

    @Field(type = FieldType.Date, format = DateFormat.date_time, name = "ingested_at")
    private String ingestedAt;

    @Field(type = FieldType.Date, format = DateFormat.date_time, name = "api_date")
    private String apiDate;

    @Field(type = FieldType.Long, name = "api_timestamp")
    private Long apiTimestamp;

    @Field(type = FieldType.Keyword, name = "base_currency")
    private String baseCurrency;

    @Field(type = FieldType.Keyword, name = "target_currency")
    private String targetCurrency;

    @Field(type = FieldType.Keyword)
    private String pair;

    @Field(type = FieldType.Double)
    private Double rate;

    @Field(type = FieldType.Keyword)
    private String source;
}
