package com.fraud.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraud.event.TransactionReceivedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String topic = "transaction.received";

    public void send(TransactionReceivedEvent event) {
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize TransactionReceivedEvent for id={}", event.getTransactionId(), e);
            return;
        }

        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, event.getTransactionId(), payload);
        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Failed to publish TransactionReceivedEvent transactionId={}", event.getTransactionId(), ex);
            } else if (result != null && result.getRecordMetadata() != null) {
                var md = result.getRecordMetadata();
                log.info("Published event transactionId={} to topic={} partition={} offset={}",
                        event.getTransactionId(), md.topic(), md.partition(), md.offset());
            } else {
                log.info("Published event transactionId={} (no metadata)", event.getTransactionId());
            }
        });
    }
}
