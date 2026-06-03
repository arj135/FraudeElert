import { Component, OnDestroy, OnInit } from "@angular/core";
import { CommonModule } from "@angular/common";
import { Subscription } from "rxjs";
import { AlertStreamService } from "../../services/alert-stream.service";
import { FraudAlert } from "../../models/fraud-alert.model";

type UIAlert = FraudAlert & { isNew?: boolean };

@Component({
  selector: 'app-alert-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="dashboard">
      <h3>Alerts</h3>
      <table class="alerts-table">
        <thead>
          <tr>
            <th>Transaction</th>
            <th>Risk</th>
            <th>Rule</th>
            <th>When</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let a of alerts" [class.highlight]="a.isNew" [class.high-risk]="a.risk === 'HIGH_RISK'">
            <td>{{ a.transactionId }}</td>
            <td>
              <span class="badge" [ngClass]="badgeClass(a.risk)">{{ a.risk }}</span>
            </td>
            <td>{{ a.ruleMatched }}</td>
            <td>{{ a.evaluatedAt | date:'medium' }}</td>
          </tr>
        </tbody>
      </table>
    </section>
  `,
  styles: [
    `.alerts-table { width:100%; border-collapse: collapse; }
     .alerts-table th, .alerts-table td { border: 1px solid #e0e0e0; padding: 8px; text-align: left; }
     .badge { padding: 4px 8px; border-radius: 4px; color: #fff; font-weight: 600; }
     .badge.high { background:#d32f2f; }
     .badge.medium { background:#ff9800; }
     .badge.low { background:#4caf50; }
     .highlight { animation: highlightFade 3s ease-in-out; }
     @keyframes highlightFade { from { background: rgba(255,0,0,0.12);} to { background: transparent; } }
  `]
})
export class AlertDashboardComponent implements OnInit, OnDestroy {
  alerts: UIAlert[] = [];
  private sub?: Subscription;

  constructor(private stream: AlertStreamService) {}

  ngOnInit(): void {
    // ensure connection initiated (service connects automatically on creation)
    this.sub = this.stream.alerts$.subscribe({
      next: (a) => this.handleIncoming(a),
      error: (err) => console.error('Alert stream error', err)
    });
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  private handleIncoming(a: FraudAlert) {
    const ui: UIAlert = { ...a };

    if (ui.risk === 'HIGH_RISK') {
      ui.isNew = true;
      this.alerts.unshift(ui); // new high risk to top
      // remove highlight after 3s
      setTimeout(() => { ui.isNew = false; }, 3000);
    } else {
      // append non-high-risk alerts at the end
      this.alerts.push(ui);
    }

    // Keep list to a reasonable size (optional)
    if (this.alerts.length > 200) this.alerts.length = 200;
  }

  badgeClass(risk: string) {
    switch (risk) {
      case 'HIGH_RISK': return 'badge high';
      case 'MEDIUM_RISK': return 'badge medium';
      default: return 'badge low';
    }
  }
}
