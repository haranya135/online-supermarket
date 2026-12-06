
import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Grocery } from '../../shared/models/grocery.model';
import { GroceryService } from '../../core/services/grocery.service';
import { CartService } from '../../core/services/cart.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-groceries',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './groceries.html'
})
export class GroceriesComponent implements OnInit {

  // Grocery data
  groceries: Grocery[] = [];
  filteredGroceries: Grocery[] = [];
  categories: string[] = [];

  // Search and category filters
  searchText = '';
  selectedCategory = 'ALL';

  // Loading and error states
  isLoading = false;
  errorMessage = '';

  // Add to cart states
  addingGroceryId: number | null = null;
  cartMessage = '';
  cartMessageType: 'success' | 'error' = 'success';

  constructor(
    private groceryService: GroceryService,
    private cartService: CartService,
    public authService: AuthService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    // Automatically load categories and groceries
    // when the customer enters the page.
    this.loadCategories();
    this.loadGroceries();
  }

  // Load all categories
  loadCategories(): void {

    this.groceryService.getCategories().subscribe({

      next: (response) => {
        this.categories = response || [];

        console.log('Categories loaded:', this.categories);

        this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Unable to load categories:', error);
      }

    });
  }

  // Load all groceries automatically
  loadGroceries(): void {

    console.log('Loading groceries started');

    this.isLoading = true;
    this.errorMessage = '';

    this.cdr.detectChanges();

    this.groceryService.getAllGroceries()
      .pipe(
        finalize(() => {

          // Always stop the loading spinner
          this.isLoading = false;

          console.log(
            'Grocery loading completed. isLoading:',
            this.isLoading
          );

          this.cdr.detectChanges();

        })
      )
      .subscribe({

        next: (response) => {

          console.log('Groceries loaded:', response);

          this.groceries = response || [];

          // Display all groceries initially
          this.applyFilters();

          this.cdr.detectChanges();

        },

        error: (error) => {

          console.error('Grocery loading error:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load groceries. Please try again.';

          this.cdr.detectChanges();

        }

      });

  }

  // Search groceries and apply category filter
  applyFilters(): void {

    const search = this.searchText.trim().toLowerCase();

    this.filteredGroceries = this.groceries.filter(grocery => {

      const matchesSearch =
        !search ||
        grocery.name.toLowerCase().includes(search) ||
        grocery.category.toLowerCase().includes(search);

      const matchesCategory =
        this.selectedCategory === 'ALL' ||
        grocery.category.toLowerCase() ===
          this.selectedCategory.toLowerCase();

      return matchesSearch && matchesCategory;

    });

    console.log('Filtered groceries:', this.filteredGroceries);

  }

  // Called whenever customer types in search
  onSearchChange(): void {

    this.applyFilters();

  }

  // Called when customer selects a category
  onCategoryChange(category: string): void {

    this.selectedCategory = category;

    this.applyFilters();

  }

  // Clear search and category filters
  clearFilters(): void {

    this.searchText = '';
    this.selectedCategory = 'ALL';

    this.applyFilters();

  }

  // Retry loading groceries
  retryLoading(): void {

    this.loadCategories();
    this.loadGroceries();

  }

  // Add grocery to cart
  addToCart(grocery: Grocery): void {

    // Check login
    if (!this.authService.isLoggedIn()) {

      this.router.navigate(['/login']);
      return;

    }

    // Check customer role
    if (!this.authService.hasRole('CUSTOMER')) {

      this.cartMessage =
        'Only customers can add groceries to the cart.';

      this.cartMessageType = 'error';

      this.cdr.detectChanges();

      return;

    }

    // Prevent multiple simultaneous requests
    if (this.addingGroceryId !== null) {
      return;
    }

    this.addingGroceryId = grocery.id;
    this.cartMessage = '';

    console.log('Adding grocery to cart:', grocery);

    this.cdr.detectChanges();

    this.cartService.addItem({

      groceryId: grocery.id,
      quantity: 1

    })
    .pipe(

      finalize(() => {

        // Reset button after API request completes
        this.addingGroceryId = null;

        console.log('Add to cart operation completed');

        this.cdr.detectChanges();

      })

    )
    .subscribe({

      next: (response) => {

        console.log('Add to cart response:', response);

        this.cartMessage =
          `${grocery.name} added successfully to your cart!`;

        this.cartMessageType = 'success';

        console.log('Success message:', this.cartMessage);

        this.cdr.detectChanges();

      },

      error: (error) => {

        console.error('Add to cart error:', error);

        this.cartMessage =
          error.error?.message ||
          'Unable to add this grocery to your cart. Please try again.';

        this.cartMessageType = 'error';

        this.cdr.detectChanges();

      }

    });

  }

}