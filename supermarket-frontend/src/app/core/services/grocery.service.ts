import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Grocery } from '../../shared/models/grocery.model';

@Injectable({
  providedIn: 'root'
})
export class GroceryService {

  private readonly API_URL = 'http://localhost:8080/api/groceries';

  constructor(private http: HttpClient) {}

  // Retrieve all groceries
  getAllGroceries(): Observable<Grocery[]> {
    return this.http.get<Grocery[]>(this.API_URL);
  }

  // Retrieve one grocery by ID
  getGroceryById(id: number): Observable<Grocery> {
    return this.http.get<Grocery>(`${this.API_URL}/${id}`);
  }

  // Retrieve all distinct categories
  getCategories(): Observable<string[]> {
    return this.http.get<string[]>(`${this.API_URL}/categories`);
  }

  // Retrieve groceries belonging to a category
  getGroceriesByCategory(category: string): Observable<Grocery[]> {
    return this.http.get<Grocery[]>(
      `${this.API_URL}/category/${encodeURIComponent(category)}`
    );
  }
}