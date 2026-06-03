package com.fraud.model;

import com.fraud.event.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {
    private String transactionId;
    private RiskLevel risk;
    private String ruleMatched;
    private String evaluatedAt;
}
