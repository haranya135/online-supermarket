import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Stock,
  StockRequest,
  StockUpdateRequest
} from '../../shared/models/stock.model';

@Injectable({
  providedIn: 'root'
})
export class AdminStockService {

  private readonly API_URL =
    'http://localhost:8080/api/stocks';

  constructor(private http: HttpClient) {}

  getAllStocks(): Observable<Stock[]> {
    return this.http.get<Stock[]>(this.API_URL);
  }

  getStockById(id: number): Observable<Stock> {
    return this.http.get<Stock>(
      `${this.API_URL}/${id}`
    );
  }

  getStocksByGroceryId(groceryId: number): Observable<Stock[]> {
    return this.http.get<Stock[]>(
      `${this.API_URL}/grocery/${groceryId}`
    );
  }

  addStock(data: StockRequest): Observable<Stock> {
    return this.http.post<Stock>(
      this.API_URL,
      data
    );
  }

  updateStock(
    id: number,
    data: StockUpdateRequest
  ): Observable<Stock> {
    return this.http.put<Stock>(
      `${this.API_URL}/${id}`,
      data
    );
  }

  adjustStock(
    id: number,
    change: number
  ): Observable<Stock> {
    const params = new HttpParams()
      .set('change', change);

    return this.http.patch<Stock>(
      `${this.API_URL}/${id}/adjust`,
      null,
      { params }
    );
  }

  deleteStock(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.API_URL}/${id}`
    );
  }
}