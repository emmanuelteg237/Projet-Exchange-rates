package com.hamidou.exchangerateproxy.repository;

import com.hamidou.exchangerateproxy.document.ExchangeRateDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ExchangeRateRepository
        extends ElasticsearchRepository<ExchangeRateDocument, String> {
}
