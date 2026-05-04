package com.hamidou.exchangerateproxy.repository;

import com.hamidou.exchangerateproxy.document.ExchangeAlertDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ExchangeAlertRepository
        extends ElasticsearchRepository<ExchangeAlertDocument, String> {
}
