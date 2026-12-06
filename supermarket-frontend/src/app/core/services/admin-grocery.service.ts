import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Grocery,
  GroceryRequest
} from '../../shared/models/grocery.model';

@Injectable({
  providedIn: 'root'
})
export class AdminGroceryService {

  private readonly API_URL =
    'http://localhost:8080/api/groceries';

  constructor(private http: HttpClient) {}

  getAllGroceries(): Observable<Grocery[]> {
    return this.http.get<Grocery[]>(this.API_URL);
  }

  addGrocery(data: GroceryRequest): Observable<Grocery> {
    return this.http.post<Grocery>(this.API_URL, data);
  }

  updateGrocery(
    id: number,
    data: GroceryRequest
  ): Observable<Grocery> {
    return this.http.put<Grocery>(
      `${this.API_URL}/${id}`,
      data
    );
  }

  deleteGrocery(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.API_URL}/${id}`
    );
  }
}