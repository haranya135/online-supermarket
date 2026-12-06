import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Cart,
  AddCartItemRequest,
  UpdateCartItemRequest
} from '../../shared/models/cart.model';

@Injectable({
  providedIn: 'root'
})
export class CartService {

  private readonly API_URL = 'http://localhost:8080/api/carts/me';

  constructor(private http: HttpClient) {}

  // Get the authenticated customer's active cart
  getMyCart(): Observable<Cart> {
    return this.http.get<Cart>(this.API_URL);
  }

  // Add a grocery to the cart
  addItem(data: AddCartItemRequest): Observable<Cart> {
    return this.http.post<Cart>(
      `${this.API_URL}/items`,
      data
    );
  }

  // Update the quantity of a cart item
  updateItem(
    itemId: number,
    data: UpdateCartItemRequest
  ): Observable<Cart> {
    return this.http.put<Cart>(
      `${this.API_URL}/items/${itemId}`,
      data
    );
  }

  // Remove an individual item
  removeItem(itemId: number): Observable<Cart> {
    return this.http.delete<Cart>(
      `${this.API_URL}/items/${itemId}`
    );
  }

  // Remove all items from the cart
  clearCart(): Observable<Cart> {
    return this.http.delete<Cart>(
      `${this.API_URL}/clear`
    );
  }

  // Refresh prices using current grocery prices
  refreshPrices(): Observable<Cart> {
    return this.http.put<Cart>(
      `${this.API_URL}/refresh-prices`,
      {}
    );
  }
}