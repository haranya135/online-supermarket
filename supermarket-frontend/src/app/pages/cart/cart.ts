
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Cart, CartItem } from '../../shared/models/cart.model';
import { CartService } from '../../core/services/cart.service';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './cart.html'
})
export class CartComponent implements OnInit {

  cart: Cart | null = null;

  isLoading = false;
  isRefreshing = false;
  isClearing = false;

  updatingItemId: number | null = null;
  removingItemId: number | null = null;

  errorMessage = '';
  successMessage = '';

  constructor(
    private cartService: CartService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadCart();
  }

  loadCart(): void {
    console.log('Loading cart started');

    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.cartService.getMyCart()
      .pipe(
        finalize(() => {
          this.isLoading = false;

          console.log(
            'Cart loading completed. isLoading:',
            this.isLoading
          );

          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: (response) => {
          console.log('Cart API response:', response);

          this.cart = response;

          console.log('Cart items:', this.cart.items);
          console.log('Cart total:', this.cart.totalAmount);

          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Cart loading error:', error);

          if (error.status === 404) {
            this.cart = null;
            this.errorMessage = '';
          } else {
            this.errorMessage =
              error.error?.message ||
              'Unable to load your cart. Please try again.';
          }

          this.cdr.detectChanges();
        }
      });
  }

  get totalItems(): number {
    return this.cart?.items.reduce(
      (total, item) => total + item.quantity, 0
    ) ?? 0;
  }

  get cartTotal(): number {
    return this.cart?.totalAmount ?? 0;
  }

  changeQuantity(item: CartItem, change: number): void {
    const newQuantity = item.quantity + change;

    if (newQuantity < 1) return;

    this.updatingItemId = item.id;
    this.errorMessage = '';

    this.cartService.updateItem(item.id, {
      quantity: newQuantity
    }).subscribe({
      next: response => {
        this.cart = response;
        this.updatingItemId = null;
        this.cdr.detectChanges();
      },
      error: error => {
        this.updatingItemId = null;
        this.errorMessage =
          error.error?.message || 'Unable to update quantity.';
        this.cdr.detectChanges();
      }
    });
  }

  removeItem(item: CartItem): void {
    this.removingItemId = item.id;
    this.errorMessage = '';

    this.cartService.removeItem(item.id).subscribe({
      next: response => {
        this.cart = response;
        this.removingItemId = null;
        this.successMessage =
          `${item.groceryName} removed from your cart.`;
        this.cdr.detectChanges();
      },
      error: error => {
        this.removingItemId = null;
        this.errorMessage =
          error.error?.message || 'Unable to remove this item.';
        this.cdr.detectChanges();
      }
    });
  }

  clearCart(): void {
    if (!this.cart || this.cart.items.length === 0 || this.isClearing) {
      return;
    }

    if (!window.confirm('Are you sure you want to clear your cart?')) {
      return;
    }

    this.isClearing = true;
    this.errorMessage = '';

    this.cartService.clearCart().subscribe({
      next: response => {
        this.cart = response;
        this.isClearing = false;
        this.successMessage = 'Your cart has been cleared.';
        this.cdr.detectChanges();
      },
      error: error => {
        this.isClearing = false;
        this.errorMessage =
          error.error?.message || 'Unable to clear your cart.';
        this.cdr.detectChanges();
      }
    });
  }

  refreshPrices(): void {
    if (!this.cart || this.cart.items.length === 0 || this.isRefreshing) {
      return;
    }

    this.isRefreshing = true;
    this.errorMessage = '';

    this.cartService.refreshPrices().subscribe({
      next: response => {
        this.cart = response;
        this.isRefreshing = false;
        this.successMessage = 'Cart prices refreshed successfully.';
        this.cdr.detectChanges();
      },
      error: error => {
        this.isRefreshing = false;
        this.errorMessage =
          error.error?.message || 'Unable to refresh prices.';
        this.cdr.detectChanges();
      }
    });
  }

  retryLoading(): void {
    this.loadCart();
  }
}