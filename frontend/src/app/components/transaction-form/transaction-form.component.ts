import { Component } from "@angular/core";
import { CommonModule } from "@angular/common";
import { ReactiveFormsModule, FormControl, FormGroup, Validators } from "@angular/forms";
import { TransactionApiService } from "../../services/transaction-api.service";

type TransactionForm = {
  accountId: FormControl<string>;
  amount: FormControl<number>;
  merchant: FormControl<string>;
  location: FormControl<string>;
};

@Component({
  selector: 'app-transaction-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <form [formGroup]="form" (ngSubmit)="submit()">
      <div>
        <label>Account ID</label>
        <input formControlName="accountId" />
        <div *ngIf="form.controls.accountId.invalid && form.controls.accountId.touched">Account ID is required</div>
      </div>

      <div>
        <label>Amount</label>
        <input type="number" formControlName="amount" />
        <div *ngIf="form.controls.amount.invalid && form.controls.amount.touched">Enter a valid amount</div>
      </div>

      <div>
        <label>Merchant</label>
        <input formControlName="merchant" />
      </div>

      <div>
        <label>Location</label>
        <input formControlName="location" />
      </div>

      <button type="submit" [disabled]="form.invalid || submitting">Send</button>
    </form>

    <div *ngIf="successMessage" style="color:green">{{ successMessage }}</div>
    <div *ngIf="errorMessage" style="color:red">{{ errorMessage }}</div>
  `
})
export class TransactionFormComponent {
  form = new FormGroup<TransactionForm>({
    accountId: new FormControl<string>('', { nonNullable: true, validators: [Validators.required] }),
    amount: new FormControl<number>(0, { nonNullable: true, validators: [Validators.required, Validators.min(0.01)] }),
    merchant: new FormControl<string>('', { nonNullable: true }),
    location: new FormControl<string>('', { nonNullable: true })
  });

  submitting = false;
  successMessage = '';
  errorMessage = '';

  constructor(private api: TransactionApiService) {}

  submit() {
    if (this.form.invalid) return;
    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';

    const payload = {
      accountId: this.form.controls.accountId.value,
      amount: this.form.controls.amount.value,
      merchant: this.form.controls.merchant.value,
      location: this.form.controls.location.value
    };

    this.api.sendTransaction(payload).subscribe({
      next: (res) => {
        this.submitting = false;
        if (res && res.status === 202) {
          this.successMessage = 'Transaction accepted';
          this.form.reset({ accountId: '', amount: 0, merchant: '', location: '' });
          setTimeout(() => this.successMessage = '', 5000);
        } else {
          this.errorMessage = 'Unexpected response from server';
        }
      },
      error: (err) => {
        this.submitting = false;
        this.errorMessage = 'Failed to send transaction';
        console.error('Failed to send transaction', err);
      }
    });
  }
}
