import { RouterLink } from '@angular/router';
import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import {
  Grocery,
  GroceryRequest
} from '../../shared/models/grocery.model';

import {
  Stock,
  StockRequest
} from '../../shared/models/stock.model';

import { Billing } from '../../shared/models/billing.model';

import { AdminGroceryService } from '../../core/services/admin-grocery.service';
import { AdminStockService } from '../../core/services/admin-stock.service';
import { AdminBillingService } from '../../core/services/admin-billing.service';

type AdminSection = 'overview' | 'groceries' | 'stock' | 'orders';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './admin-dashboard.html'
})
export class AdminDashboardComponent implements OnInit {

  activeSection: AdminSection = 'overview';

  groceries: Grocery[] = [];
  stocks: Stock[] = [];
  bills: Billing[] = [];

  selectedBill: Billing | null = null;

  isLoading = false;
  isSaving = false;

  errorMessage = '';
  successMessage = '';

  // Grocery management
  showGroceryForm = false;
  editingGroceryId: number | null = null;

  groceryForm: GroceryRequest = this.emptyGroceryForm();

  grocerySearchTerm = '';
  selectedGroceryCategory = 'ALL';

  // Stock management
  showStockForm = false;
  editingStockId: number | null = null;

  stockForm: StockRequest = this.emptyStockForm();

  adjustmentStockId: number | null = null;
  adjustmentChange = 0;

  constructor(
    private groceryService: AdminGroceryService,
    private stockService: AdminStockService,
    private billingService: AdminBillingService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  // -------------------------
  // EMPTY FORMS
  // -------------------------

  private emptyGroceryForm(): GroceryRequest {
    return {
      category: '',
      name: '',
      price: 0,
      unit: ''
    };
  }

  private emptyStockForm(): StockRequest {
    return {
      groceryId: 0,
      location: '',
      quantity: 0
    };
  }

  // -------------------------
  // SECTION NAVIGATION
  // -------------------------

  setSection(section: AdminSection): void {
    this.activeSection = section;
    this.clearMessages();

    if (section === 'overview') {
      this.loadDashboard();
    } else if (section === 'groceries') {
      this.loadGroceries();
    } else if (section === 'stock') {
      this.loadStocks();
      this.loadGroceries();
    } else if (section === 'orders') {
      this.loadBills();
    }
  }

  // -------------------------
  // DASHBOARD OVERVIEW
  // -------------------------

  loadDashboard(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    forkJoin({
      groceries: this.groceryService.getAllGroceries(),
      stocks: this.stockService.getAllStocks(),
      bills: this.billingService.getAllBills()
    })
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: data => {
          this.groceries = data.groceries ?? [];
          this.stocks = data.stocks ?? [];
          this.bills = data.bills ?? [];
          this.cdr.detectChanges();
        },
        error: error => {
          console.error('Dashboard API error:', error);

          this.errorMessage = this.getErrorMessage(
            error,
            'Unable to load dashboard data.'
          );

          this.cdr.detectChanges();
        }
      });
  }

  get totalStockUnits(): number {
    return this.stocks.reduce(
      (total, stock) => total + Number(stock.quantity || 0),
      0
    );
  }

  get totalSales(): number {
    return this.bills.reduce(
      (total, bill) => total + Number(bill.totalAmount || 0),
      0
    );
  }

  // -------------------------
  // GROCERY FILTERING
  // -------------------------

  get groceryCategories(): string[] {
    return [
      ...new Set(
        this.groceries
          .map(grocery => grocery.category)
          .filter(category => !!category)
      )
    ].sort((a, b) => a.localeCompare(b));
  }

  get filteredGroceries(): Grocery[] {
    const search = this.grocerySearchTerm.trim().toLowerCase();

    return this.groceries.filter(grocery => {
      const matchesSearch =
        !search ||
        grocery.name.toLowerCase().includes(search) ||
        grocery.category.toLowerCase().includes(search);

      const matchesCategory =
        this.selectedGroceryCategory === 'ALL' ||
        grocery.category === this.selectedGroceryCategory;

      return matchesSearch && matchesCategory;
    });
  }

  // -------------------------
  // GROCERY MANAGEMENT
  // -------------------------

  loadGroceries(): void {
    this.groceryService.getAllGroceries().subscribe({
      next: data => {
        this.groceries = data ?? [];
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to load groceries:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load groceries.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  openAddGroceryForm(): void {
    this.editingGroceryId = null;
    this.groceryForm = this.emptyGroceryForm();
    this.showGroceryForm = true;
    this.clearMessages();
  }

  openEditGroceryForm(grocery: Grocery): void {
    this.editingGroceryId = grocery.id;

    this.groceryForm = {
      category: grocery.category,
      name: grocery.name,
      price: grocery.price,
      unit: grocery.unit
    };

    this.showGroceryForm = true;
    this.clearMessages();
  }

  cancelGroceryForm(): void {
    this.showGroceryForm = false;
    this.editingGroceryId = null;
    this.groceryForm = this.emptyGroceryForm();
  }

  saveGrocery(): void {
    const name = this.groceryForm.name.trim();
    const category = this.groceryForm.category.trim();
    const unit = this.groceryForm.unit.trim();
    const price = Number(this.groceryForm.price);

    if (
      !name ||
      !category ||
      !unit ||
      !Number.isFinite(price) ||
      price <= 0
    ) {
      this.errorMessage =
        'Enter a valid grocery name, category, unit, and price greater than zero.';
      return;
    }

    if (this.isSaving) return;

    const isNewGrocery = this.editingGroceryId === null;
    const oldGrocery = this.groceries.find(
      grocery => grocery.id === this.editingGroceryId
    );

    const request: GroceryRequest = {
      name,
      category,
      unit,
      price
    };

    this.isSaving = true;
    this.clearMessages();

    const operation = isNewGrocery
      ? this.groceryService.addGrocery(request)
      : this.groceryService.updateGrocery(
          this.editingGroceryId!,
          request
        );

    operation.pipe(
      finalize(() => {
        this.isSaving = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: response => {
        const updatedGrocery = response as Grocery;

        if (updatedGrocery?.id != null) {
          this.groceries = isNewGrocery
            ? [...this.groceries, updatedGrocery]
            : this.groceries.map(item =>
                item.id === updatedGrocery.id ? updatedGrocery : item
              );
        }

        let message = isNewGrocery
          ? `${name} added successfully.`
          : `${name} updated successfully.`;

        if (!isNewGrocery && oldGrocery) {
          const changes: string[] = [];

          if (oldGrocery.name !== name) {
            changes.push(`Name: ${oldGrocery.name} → ${name}`);
          }

          if (oldGrocery.category !== category) {
            changes.push(`Category: ${oldGrocery.category} → ${category}`);
          }

          if (Number(oldGrocery.price) !== price) {
            changes.push(`Price: ₹${oldGrocery.price} → ₹${price}`);
          }

          if (oldGrocery.unit !== unit) {
            changes.push(`Unit: ${oldGrocery.unit} → ${unit}`);
          }

          if (changes.length) {
            message += ` Changes: ${changes.join(' | ')}.`;
          }
        }

        this.cancelGroceryForm();
        this.successMessage = message;
        this.errorMessage = '';

        this.loadGroceries();
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to save grocery:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to save grocery.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  deleteGrocery(grocery: Grocery): void {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${grocery.name}?`
    );

    if (!confirmed || this.isSaving) return;

    this.isSaving = true;
    this.clearMessages();

    this.groceryService.deleteGrocery(grocery.id)
      .pipe(
        finalize(() => {
          this.isSaving = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: () => {
          this.groceries = this.groceries.filter(
            item => item.id !== grocery.id
          );

          this.successMessage =
            `${grocery.name} deleted successfully.`;

          this.errorMessage = '';
          this.cdr.detectChanges();
        },
        error: error => {
          console.error('Unable to delete grocery:', error);

          this.errorMessage = this.getErrorMessage(
            error,
            'Unable to delete grocery. Check whether stock or billing records depend on it.'
          );

          this.cdr.detectChanges();
        }
      });
  }

  // -------------------------
  // STOCK MANAGEMENT
  // -------------------------

  loadStocks(): void {
    this.stockService.getAllStocks().subscribe({
      next: data => {
        this.stocks = data ?? [];
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to load stocks:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load stock records.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  openAddStockForm(): void {
    this.editingStockId = null;
    this.stockForm = this.emptyStockForm();
    this.showStockForm = true;
    this.clearMessages();
  }

  openEditStockForm(stock: Stock): void {
    this.editingStockId = stock.id;

    this.stockForm = {
      groceryId: stock.groceryId,
      location: stock.location,
      quantity: stock.quantity
    };

    this.showStockForm = true;
    this.clearMessages();
  }

  cancelStockForm(): void {
    this.showStockForm = false;
    this.editingStockId = null;
    this.stockForm = this.emptyStockForm();
  }

  saveStock(): void {
    const groceryId = Number(this.stockForm.groceryId);
    const location = this.stockForm.location.trim();
    const quantity = Number(this.stockForm.quantity);

    if (
      !groceryId ||
      !location ||
      !Number.isInteger(quantity) ||
      quantity < 0
    ) {
      this.errorMessage =
        'Select a grocery and enter a valid location and whole-number quantity.';
      this.cdr.detectChanges();
      return;
    }

    if (this.isSaving) return;

    const isNewStock = this.editingStockId === null;

    const oldStock = isNewStock
      ? null
      : this.stocks.find(stock => stock.id === this.editingStockId);

    const request: StockRequest = {
      groceryId,
      location,
      quantity
    };

    this.isSaving = true;
    this.clearMessages();
    this.cdr.detectChanges();

    const operation = isNewStock
      ? this.stockService.addStock(request)
      : this.stockService.updateStock(this.editingStockId!, {
          location,
          quantity
        });

    operation.pipe(
      finalize(() => {
        this.isSaving = false;
        this.cdr.detectChanges();
      })
    ).subscribe({
      next: updatedStock => {
        if (!updatedStock || updatedStock.id == null) {
          this.errorMessage =
            'The server did not return a valid stock record.';
          this.cdr.detectChanges();
          return;
        }

        if (isNewStock) {
          this.stocks = [
            ...this.stocks.filter(item => item.id !== updatedStock.id),
            updatedStock
          ];
        } else {
          this.stocks = this.stocks.map(item =>
            item.id === updatedStock.id ? updatedStock : item
          );
        }

        let message: string;

        if (isNewStock) {
          message =
            `Stock added successfully! ${updatedStock.groceryName}: ` +
            `${updatedStock.quantity} units at ${updatedStock.location}.`;
        } else {
          const changes: string[] = [];

          if (oldStock) {
            if (oldStock.location !== updatedStock.location) {
              changes.push(
                `Location: ${oldStock.location} → ${updatedStock.location}`
              );
            }

            if (oldStock.quantity !== updatedStock.quantity) {
              changes.push(
                `Quantity: ${oldStock.quantity} → ${updatedStock.quantity}`
              );
            }
          }

          message = changes.length
            ? `Stock updated successfully! ${changes.join(' | ')}`
            : 'Stock record saved successfully. No values were changed.';
        }

        this.cancelStockForm();
        this.successMessage = message;
        this.errorMessage = '';

        // Fetch the latest server records after updating the local table.
        this.refreshStocksAfterMutation();

        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to save stock:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to save stock record.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  // -------------------------
  // STOCK ADJUSTMENT
  // -------------------------

  startStockAdjustment(stock: Stock): void {
    this.adjustmentStockId = stock.id;
    this.adjustmentChange = 0;
    this.clearMessages();
  }

  cancelStockAdjustment(): void {
    this.adjustmentStockId = null;
    this.adjustmentChange = 0;
  }

  applyStockAdjustment(stock: Stock): void {
    if (
      this.adjustmentStockId !== stock.id ||
      !Number.isInteger(this.adjustmentChange) ||
      this.adjustmentChange === 0
    ) {
      this.errorMessage =
        'Enter a non-zero whole number to adjust stock.';
      this.cdr.detectChanges();
      return;
    }

    if (this.isSaving) return;

    const change = this.adjustmentChange;
    const previousQuantity = stock.quantity;

    this.isSaving = true;
    this.clearMessages();
    this.cdr.detectChanges();

    this.stockService.adjustStock(stock.id, change)
      .pipe(
        finalize(() => {
          this.isSaving = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: updatedStock => {
          if (!updatedStock || updatedStock.id == null) {
            this.errorMessage =
              'The server did not return a valid stock record.';
            this.cdr.detectChanges();
            return;
          }

          this.stocks = this.stocks.map(item =>
            item.id === updatedStock.id ? updatedStock : item
          );

          this.cancelStockAdjustment();

          this.successMessage =
            `${updatedStock.groceryName} stock adjusted successfully: ` +
            `${previousQuantity} → ${updatedStock.quantity} units ` +
            `(${change > 0 ? '+' : ''}${change}).`;

          this.errorMessage = '';

          this.refreshStocksAfterMutation();
          this.cdr.detectChanges();
        },
        error: error => {
          console.error('Unable to adjust stock:', error);

          this.errorMessage = this.getErrorMessage(
            error,
            'Unable to adjust stock. Check that the resulting quantity will not be negative.'
          );

          this.cdr.detectChanges();
        }
      });
  }

  // -------------------------
  // DELETE STOCK
  // -------------------------

  deleteStock(stock: Stock): void {
    const confirmed = window.confirm(
      `Delete stock record for ${stock.groceryName} at ${stock.location}?`
    );

    if (!confirmed || this.isSaving) return;

    this.isSaving = true;
    this.clearMessages();
    this.cdr.detectChanges();

    this.stockService.deleteStock(stock.id)
      .pipe(
        finalize(() => {
          this.isSaving = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({
        next: () => {
          this.stocks = this.stocks.filter(
            item => item.id !== stock.id
          );

          this.successMessage =
            `Stock record for ${stock.groceryName} at ${stock.location} ` +
            `(${stock.quantity} units) deleted successfully.`;

          this.errorMessage = '';

          this.refreshStocksAfterMutation();
          this.cdr.detectChanges();
        },
        error: error => {
          console.error('Unable to delete stock:', error);

          this.errorMessage = this.getErrorMessage(
            error,
            'Unable to delete stock record.'
          );

          this.cdr.detectChanges();
        }
      });
  }

  // Re-fetch the authoritative stock list after a successful mutation.
  // This method deliberately does not clear successMessage.
  private refreshStocksAfterMutation(): void {
    this.stockService.getAllStocks().subscribe({
      next: data => {
        this.stocks = data ?? [];
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to refresh stock records:', error);

        // Keep the successful operation message visible.
        this.cdr.detectChanges();
      }
    });
  }

  // -------------------------
  // CUSTOMER ORDERS / BILLING
  // -------------------------

  loadBills(): void {
    this.billingService.getAllBills().subscribe({
      next: data => {
        this.bills = data ?? [];
        this.cdr.detectChanges();
      },
      error: error => {
        console.error('Unable to load bills:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load customer orders.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  viewBill(bill: Billing): void {
    this.selectedBill = null;
    this.clearMessages();

    this.billingService.getBillById(bill.billingId).subscribe({
      next: data => {
        this.selectedBill = data;
        this.cdr.detectChanges();
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load bill details.'
        );

        this.cdr.detectChanges();
      }
    });
  }

  closeBillDetails(): void {
    this.selectedBill = null;
  }

  // -------------------------
  // COMMON HELPERS
  // -------------------------

  getErrorMessage(error: any, fallback: string): string {
    return error?.error?.message ||
      error?.error?.detail ||
      fallback;
  }

  clearMessages(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }
}