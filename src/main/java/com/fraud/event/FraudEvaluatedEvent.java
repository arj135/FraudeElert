package com.fraud.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudEvaluatedEvent {
    private String transactionId;
    private RiskLevel risk;
    private String ruleMatched;
    private Double score;
    private String evaluatedAt;
}
