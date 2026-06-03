import { Injectable } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { TransactionRequest } from "../models/transaction-request.model";

@Injectable({ providedIn: 'root' })
export class TransactionApiService {
  constructor(private http: HttpClient) {}

  sendTransaction(request: TransactionRequest): Observable<any> {
    return this.http.post('/api/transactions', request, { observe: 'response' });
  }
}
