export interface TransactionRequest {
  accountId: string;
  amount: number;
  merchant?: string;
  location?: string;
}
