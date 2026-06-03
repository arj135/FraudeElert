export type RiskLevel = 'HIGH_RISK' | 'MEDIUM_RISK' | 'LOW_RISK';

export interface FraudAlert {
  transactionId: string;
  risk: RiskLevel;
  ruleMatched?: string;
  evaluatedAt?: string;
}
