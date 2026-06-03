package com.fraud.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraud.event.FraudEvaluatedEvent;
import com.fraud.event.TransactionReceivedEvent;
import com.fraud.service.RiskEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FraudDetectionConsumer {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RiskEvaluationService riskEvaluationService;
    private final FraudProducer fraudProducer;

    @KafkaListener(topics = "transaction.received", groupId = "fraud-eval-group")
    public void listen(String payload) {
        try {
            TransactionReceivedEvent t = objectMapper.readValue(payload, TransactionReceivedEvent.class);
            FraudEvaluatedEvent fe = riskEvaluationService.evaluate(t);
            fraudProducer.send(fe);
        } catch (Exception e) {
            log.error("Failed processing transaction event", e);
        }
    }
}
