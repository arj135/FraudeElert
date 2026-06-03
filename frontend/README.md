Angular 17 frontend scaffold for Fraud Alert Dashboard

Files under `src/app`:
- `components/transaction-form` - standalone component with reactive form
- `components/alert-dashboard` - standalone component that displays incoming alerts
- `services/transaction-api.service.ts` - posts transactions to backend
- `services/alert-stream.service.ts` - wraps EventSource and exposes an Observable
- `models/transaction-request.model.ts` - request DTO
- `models/fraud-alert.model.ts` - alert model

To integrate: create an Angular 17 project and copy these files into `src/app`.
