package com.fraud.service;

import com.fraud.event.FraudEvaluatedEvent;
import com.fraud.event.RiskLevel;
import com.fraud.event.TransactionReceivedEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class RiskEvaluationService {

    public FraudEvaluatedEvent evaluate(TransactionReceivedEvent tx) {
        RiskLevel risk;
        String rule;

        if (tx.getAmount() != null && tx.getAmount().doubleValue() > 10000.0) {
            risk = RiskLevel.HIGH_RISK;
            rule = "AMOUNT_GT_10000";
        } else if (tx.getLocation() != null && !"US".equalsIgnoreCase(tx.getLocation())) {
            risk = RiskLevel.MEDIUM_RISK;
            rule = "LOCATION_NOT_US";
        } else {
            risk = RiskLevel.LOW_RISK;
            rule = "DEFAULT_LOW_RISK";
        }

        return FraudEvaluatedEvent.builder()
                .transactionId(tx.getTransactionId())
                .risk(risk)
                .ruleMatched(rule)
                .evaluatedAt(Instant.now().toString())
                .build();
    }
}
