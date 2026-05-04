package com.hamidou.exchangerateproxy.metrics;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Compteurs internes pour suivre l'activite du producer et des consumers.
 *
 * Equivalent des classes Metrics dispersees dans les scripts Python
 * (producer.py, consumer_es.py, consumer_alert.py).
 */
@Component
@Slf4j
@Getter
public class Metrics {

    private final AtomicLong apiCallsTotal = new AtomicLong();
    private final AtomicLong apiErrorsTotal = new AtomicLong();
    private final AtomicLong messagesSentTotal = new AtomicLong();
    private final AtomicLong messagesFailedTotal = new AtomicLong();

    private final AtomicLong messagesConsumedTotal = new AtomicLong();
    private final AtomicLong messagesIndexedTotal = new AtomicLong();
    private final AtomicLong indexingErrorsTotal = new AtomicLong();

    private final AtomicLong messagesProcessedTotal = new AtomicLong();
    private final AtomicLong alertsTriggeredTotal = new AtomicLong();

    public void incApiCalls() { apiCallsTotal.incrementAndGet(); }
    public void incApiErrors() { apiErrorsTotal.incrementAndGet(); }
    public void incMessagesSent() { messagesSentTotal.incrementAndGet(); }
    public void incMessagesFailed() { messagesFailedTotal.incrementAndGet(); }

    public void incMessagesConsumed() { messagesConsumedTotal.incrementAndGet(); }
    public void incMessagesIndexed() { messagesIndexedTotal.incrementAndGet(); }
    public void incIndexingErrors() { indexingErrorsTotal.incrementAndGet(); }

    public void incMessagesProcessed() { messagesProcessedTotal.incrementAndGet(); }
    public void incAlertsTriggered() { alertsTriggeredTotal.incrementAndGet(); }

    public void display() {
        log.info("Metriques | API calls={}, API errors={}, "
                + "Messages sent={}, Messages failed={}, "
                + "Consumed={}, Indexed={}, Indexing errors={}, "
                + "Processed={}, Alerts={}",
                apiCallsTotal, apiErrorsTotal,
                messagesSentTotal, messagesFailedTotal,
                messagesConsumedTotal, messagesIndexedTotal, indexingErrorsTotal,
                messagesProcessedTotal, alertsTriggeredTotal);
    }
}
