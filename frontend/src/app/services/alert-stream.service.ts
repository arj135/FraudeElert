import { Injectable, NgZone } from "@angular/core";
import { Observable, Subject } from "rxjs";
import { FraudAlert } from "../models/fraud-alert.model";

@Injectable({ providedIn: 'root' })
export class AlertStreamService {
  private source?: EventSource;
  private subject = new Subject<FraudAlert>();
  private readonly url = '/api/alerts/stream';
  private reconnectAttempts = 0;
  private readonly maxReconnectAttempts = 10;
  private readonly baseDelayMs = 1000; // base for exponential backoff
  private closedByUser = false;

  constructor(private zone: NgZone) {
    // Connect immediately when the service is instantiated
    this.connect();
  }

  /** Internal connect logic - idempotent */
  private connect(): void {
    if (this.source || this.closedByUser) return;

    this.source = new EventSource(this.url);

    this.source.onopen = (_ev) => {
      this.zone.run(() => {
        this.reconnectAttempts = 0; // reset on successful connect
      });
    };

    this.source.onmessage = (e) => {
      this.zone.run(() => {
        if (!e || !e.data) return;
        try {
          const payload = JSON.parse(e.data) as FraudAlert;
          this.subject.next(payload);
        } catch (err) {
          // ignore invalid JSON payloads but keep connection
          console.warn('Invalid SSE payload', err);
        }
      });
    };

    this.source.onerror = (_err) => {
      // Attempt reconnect with backoff
      this.zone.run(() => this.scheduleReconnect());
    };
  }

  /** Schedules a reconnect using exponential backoff */
  private scheduleReconnect(): void {
    if (this.closedByUser) return;

    try {
      this.source?.close();
    } catch (e) {
      // ignore
    }
    this.source = undefined;

    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      this.subject.error(new Error('Max reconnect attempts reached'));
      return;
    }

    const delay = Math.min(this.baseDelayMs * Math.pow(2, this.reconnectAttempts), 30000);
    this.reconnectAttempts++;

    setTimeout(() => {
      if (this.closedByUser) return;
      this.connect();
    }, delay);
  }

  /** Public observable for consumers */
  get alerts$(): Observable<FraudAlert> {
    return this.subject.asObservable();
  }

  /** Manually disconnect and stop reconnect attempts */
  disconnect(): void {
    this.closedByUser = true;
    try {
      this.source?.close();
    } catch (e) {
      // ignore
    }
    this.source = undefined;
    this.subject.complete();
  }
}
