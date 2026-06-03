package com.fraud.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraud.event.FraudEvaluatedEvent;
import com.fraud.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlertConsumer {

    private final AlertService alertService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "fraud.evaluated", groupId = "alert-service-group")
    public void listen(String payload) {
        try {
            if (payload == null || payload.isBlank()) {
                log.warn("Received empty message on fraud.evaluated");
                return;
            }

            FraudEvaluatedEvent event = objectMapper.readValue(payload, FraudEvaluatedEvent.class);

            if (event.getTransactionId() == null) {
                log.warn("Skipping FraudEvaluatedEvent with missing transactionId: {}", payload);
                return;
            }

            alertService.broadcast(event);
            log.debug("Forwarded FraudEvaluatedEvent transactionId={} to AlertService", event.getTransactionId());
        } catch (Exception ex) {
            log.error("Error processing message from fraud.evaluated", ex);
            // In production consider rethrowing to let the container handle retries or send to DLQ
        }
    }
}
