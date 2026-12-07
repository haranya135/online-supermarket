
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  BestSellingGrocery,
  CustomerPurchaseSummary,
  InventoryValuation,
  LowStockAlert,
  SalesTrend
} from '../../shared/models/analytics.model';

@Injectable({
  providedIn: 'root'
})
export class AdminAnalyticsService {

  private readonly API_URL =
    'http://localhost:8080/api/admin/analytics';

  constructor(private http: HttpClient) {}

  getSales(
    period: string,
    from?: string,
    to?: string
  ): Observable<SalesTrend[]> {

    let params = new HttpParams()
      .set('period', period);

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<SalesTrend[]>(
      `${this.API_URL}/sales`,
      { params }
    );
  }

  getBestSelling(
    from?: string,
    to?: string
  ): Observable<BestSellingGrocery[]> {

    let params = new HttpParams();

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<BestSellingGrocery[]>(
      `${this.API_URL}/best-selling`,
      { params }
    );
  }

  getLowStock(
    threshold = 10
  ): Observable<LowStockAlert[]> {

    return this.http.get<LowStockAlert[]>(
      `${this.API_URL}/low-stock`,
      {
        params: new HttpParams()
          .set('threshold', threshold)
      }
    );
  }

  getInventoryValuation():
    Observable<InventoryValuation[]> {

    return this.http.get<InventoryValuation[]>(
      `${this.API_URL}/inventory-valuation`
    );
  }

  getCustomers(
    from?: string,
    to?: string
  ): Observable<CustomerPurchaseSummary[]> {

    let params = new HttpParams();

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get<CustomerPurchaseSummary[]>(
      `${this.API_URL}/customers`,
      { params }
    );
  }

  exportCsv(
    report: string,
    period = 'DAILY',
    from?: string,
    to?: string,
    threshold = 10
  ): Observable<Blob> {

    let params = new HttpParams()
      .set('report', report)
      .set('period', period)
      .set('threshold', threshold);

    if (from) {
      params = params.set('from', from);
    }

    if (to) {
      params = params.set('to', to);
    }

    return this.http.get(
      `${this.API_URL}/export`,
      {
        params,
        responseType: 'blob'
      }
    );
  }
}