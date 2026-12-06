import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Cart } from '../../shared/models/cart.model';
import { Billing } from '../../shared/models/billing.model';

import { CartService } from '../../core/services/cart.service';
import { BillingService } from '../../core/services/billing.service';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './checkout.html'
})
export class CheckoutComponent implements OnInit {

  cart: Cart | null = null;
  completedBill: Billing | null = null;

  isLoading = false;
  isCheckingOut = false;
  isRefreshing = false;

  errorMessage = '';
  successMessage = '';

  constructor(
    private cartService: CartService,
    private billingService: BillingService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadCart();
  }

  // Load the active cart before checkout.
  loadCart(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.cartService.getMyCart()
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response) => {
          this.cart = response;
          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Unable to load checkout cart:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load your cart. Please try again.';

          this.cdr.detectChanges();
        }

      });
  }

  get totalItems(): number {
    return this.cart?.items.reduce(
      (total, item) => total + item.quantity,
      0
    ) ?? 0;
  }

  get cartTotal(): number {
    return this.cart?.totalAmount ?? 0;
  }

  // Refresh prices if the backend reports a price change.
  refreshPrices(): void {

    if (this.isRefreshing || !this.cart?.items.length) {
      return;
    }

    this.isRefreshing = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.cartService.refreshPrices()
      .pipe(
        finalize(() => {
          this.isRefreshing = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response) => {
          this.cart = response;

          this.successMessage =
            'Cart prices have been updated. Please review the new total before placing your order.';

          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Price refresh failed:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to refresh prices. Please try again.';

          this.cdr.detectChanges();
        }

      });
  }

  // Place the order.
  placeOrder(): void {

    if (!this.cart || this.cart.items.length === 0) {
      this.errorMessage = 'Your cart is empty.';
      return;
    }

    if (this.isCheckingOut) {
      return;
    }

    this.isCheckingOut = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.billingService.checkout()
      .pipe(
        finalize(() => {
          this.isCheckingOut = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response) => {

          console.log('Checkout successful:', response);

          this.completedBill = response;

          this.successMessage =
            'Your order has been placed successfully!';

          this.cart = null;

          window.scrollTo({
            top: 0,
            behavior: 'smooth'
          });

          this.cdr.detectChanges();
        },

        error: (error) => {

          console.error('Checkout failed:', error);

          const status = error.status;

          const backendMessage =
            error.error?.message ||
            error.error?.error ||
            '';

          if (status === 409) {

            this.errorMessage =
              backendMessage ||
              'The price of one or more groceries has changed. Refresh prices and review your cart before trying again.';

          } else if (status === 400) {

            this.errorMessage =
              backendMessage ||
              'Checkout could not be completed. Please check product quantities and available stock.';

          } else if (status === 404) {

            this.errorMessage =
              backendMessage ||
              'Your active cart or one of its groceries could not be found.';

          } else {

            this.errorMessage =
              backendMessage ||
              'Unable to place your order. Please try again.';
          }

          this.cdr.detectChanges();
        }

      });
  }

  // Open billing history after a successful checkout.
  goToBillingHistory(): void {
    this.router.navigate(['/billing-history']);
  }

}