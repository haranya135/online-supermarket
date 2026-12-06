import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Billing } from '../../shared/models/billing.model';

@Injectable({
  providedIn: 'root'
})
export class AdminBillingService {

  private readonly API_URL =
    'http://localhost:8080/api/billing/admin';

  constructor(private http: HttpClient) {}

  getAllBills(): Observable<Billing[]> {
    return this.http.get<Billing[]>(
      `${this.API_URL}/all`
    );
  }

  getBillById(id: number): Observable<Billing> {
    return this.http.get<Billing>(
      `${this.API_URL}/${id}`
    );
  }
}