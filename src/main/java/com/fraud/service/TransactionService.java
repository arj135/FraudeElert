package com.fraud.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fraud.event.TransactionReceivedEvent;
import com.fraud.model.TransactionDto;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String topic = "transaction.received";

    public String publish(TransactionDto dto) {
        String id = dto.getTransactionId() == null ? UUID.randomUUID().toString() : dto.getTransactionId();

        TransactionReceivedEvent event = TransactionReceivedEvent.builder()
                .transactionId(id)
                .accountId(dto.getAccountId())
                .amount(dto.getAmount())
                .merchant(dto.getMerchant())
                .location(dto.getLocation())
                .timestamp(dto.getTimestamp() == null ? Instant.now().toString() : dto.getTimestamp())
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(topic, id, payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize TransactionReceivedEvent", e);
        }

        return id;
    }
}
