import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Billing } from '../../shared/models/billing.model';

@Injectable({
  providedIn: 'root'
})
export class BillingService {

  private readonly API_URL = 'http://localhost:8080/api/billing';

  constructor(private http: HttpClient) {}

  // Place an order using the logged-in customer's active cart.
  // The backend obtains the customer identity from the JWT.
  checkout(): Observable<Billing> {
    return this.http.post<Billing>(
      `${this.API_URL}/checkout`,
      {}
    );
  }

  // Get billing history of the logged-in customer.
  getMyBillingHistory(): Observable<Billing[]> {
    return this.http.get<Billing[]>(
      `${this.API_URL}/my-history`
    );
  }

  // Get one bill belonging to the logged-in customer.
  getMyBill(billingId: number): Observable<Billing> {
    return this.http.get<Billing>(
      `${this.API_URL}/my-bill/${billingId}`
    );
  }
}