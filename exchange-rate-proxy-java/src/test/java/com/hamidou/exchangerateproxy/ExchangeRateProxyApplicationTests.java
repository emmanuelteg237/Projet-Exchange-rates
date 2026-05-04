package com.hamidou.exchangerateproxy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=localhost:9092",
        "spring.elasticsearch.uris=http://localhost:9200"
})
class ExchangeRateProxyApplicationTests {

    @Test
    void contextLoads() {
    }
}
