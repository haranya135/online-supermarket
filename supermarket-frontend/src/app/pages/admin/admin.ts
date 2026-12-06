
import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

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
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.html'
})
export class AdminDashboardComponent implements OnInit {

  // -------------------------
  // DASHBOARD SECTION
  // -------------------------

  activeSection: AdminSection = 'overview';

  groceries: Grocery[] = [];
  stocks: Stock[] = [];
  bills: Billing[] = [];

  selectedBill: Billing | null = null;

  isLoading = false;
  isSaving = false;

  errorMessage = '';
  successMessage = '';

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
  // GROCERY FORM
  // -------------------------

  showGroceryForm = false;
  editingGroceryId: number | null = null;

  groceryForm: GroceryRequest = this.emptyGroceryForm();

  grocerySearchTerm = '';
  selectedGroceryCategory = 'ALL';

  private emptyGroceryForm(): GroceryRequest {
    return {
      category: '',
      name: '',
      price: 0,
      unit: ''
    };
  }

  // -------------------------
  // STOCK FORM
  // -------------------------

  showStockForm = false;
  editingStockId: number | null = null;

  stockForm: StockRequest = this.emptyStockForm();

  adjustmentStockId: number | null = null;
  adjustmentChange = 0;

  private emptyStockForm(): StockRequest {
    return {
      groceryId: 0,
      location: '',
      quantity: 0
    };
  }

  // -------------------------
  // DASHBOARD LOADING
  // -------------------------

  setSection(section: AdminSection): void {
    this.activeSection = section;

    this.errorMessage = '';
    this.successMessage = '';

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

  loadDashboard(): void {
    this.isLoading = true;
    this.errorMessage = '';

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
      next: (data) => {
        this.groceries = data.groceries ?? [];
        this.stocks = data.stocks ?? [];
        this.bills = data.bills ?? [];
      },
      error: (error) => {
        console.error('Dashboard loading failed:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load dashboard data.'
        );
      }
    });
  }

  // -------------------------
  // GROCERY SEARCH & FILTER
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
    const search = this.grocerySearchTerm
      .trim()
      .toLowerCase();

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
      },
      error: error => {
        console.error('Unable to load groceries:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load groceries.'
        );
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

  this.isSaving = true;
  this.clearMessages();

  const isNewGrocery = this.editingGroceryId === null;

  // Keep the original values before updating.
  const oldGrocery = isNewGrocery
    ? null
    : this.groceries.find(
        grocery => grocery.id === this.editingGroceryId
      );

  const request: GroceryRequest = {
    name,
    category,
    unit,
    price
  };

  const operation = isNewGrocery
    ? this.groceryService.addGrocery(request)
    : this.groceryService.updateGrocery(
        this.editingGroceryId!,
        request
      );

  operation.subscribe({
    next: () => {
      this.isSaving = false;

      if (isNewGrocery) {
        this.successMessage = 'Grocery added successfully!';
      } else {
        const changes: string[] = [];

        if (oldGrocery) {
          if (oldGrocery.name !== name) {
            changes.push(
              `Name: ${oldGrocery.name} → ${name}`
            );
          }

          if (oldGrocery.category !== category) {
            changes.push(
              `Category: ${oldGrocery.category} → ${category}`
            );
          }

          if (Number(oldGrocery.price) !== price) {
            changes.push(
              `Price: ₹${Number(oldGrocery.price).toFixed(2)} → ₹${price.toFixed(2)}`
            );
          }

          if (oldGrocery.unit !== unit) {
            changes.push(
              `Unit: ${oldGrocery.unit} → ${unit}`
            );
          }
        }

        this.successMessage = changes.length > 0
          ? `Grocery "${name}" updated successfully! Changes: ${changes.join(' | ')}`
          : `Grocery "${name}" saved successfully. No values were changed.`;
      }

      this.cancelGroceryForm();
      this.loadGroceries();
    },

    error: error => {
      this.isSaving = false;

      console.error('Unable to save grocery:', error);

      this.errorMessage = this.getErrorMessage(
        error,
        'Unable to save grocery.'
      );
    }
  });
}

  deleteGrocery(grocery: Grocery): void {

    const confirmed = window.confirm(
      `Are you sure you want to delete ${grocery.name}?`
    );

    if (!confirmed) {
      return;
    }

    this.clearMessages();

    this.groceryService.deleteGrocery(grocery.id).subscribe({
      next: () => {

        this.successMessage =
          `${grocery.name} deleted successfully.`;

        this.loadGroceries();
      },

      error: error => {

        console.error('Unable to delete grocery:', error);

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to delete grocery. Check whether stock or billing records depend on it.'
        );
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
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load stock records.'
        );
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

  saveStock(): void {

    if (
      !this.stockForm.groceryId ||
      !this.stockForm.location.trim() ||
      !Number.isInteger(Number(this.stockForm.quantity)) ||
      this.stockForm.quantity < 0
    ) {
      this.errorMessage =
        'Select a grocery and enter a valid location and whole-number quantity.';

      return;
    }

    if (this.isSaving) {
      return;
    }

    this.isSaving = true;
    this.clearMessages();

    const isNewStock = this.editingStockId === null;

    const request: StockRequest = {
      groceryId: Number(this.stockForm.groceryId),
      location: this.stockForm.location.trim(),
      quantity: Number(this.stockForm.quantity)
    };

    const operation = isNewStock
      ? this.stockService.addStock(request)
      : this.stockService.updateStock(
          this.editingStockId!,
          {
            location: request.location,
            quantity: request.quantity
          }
        );

    operation.subscribe({
      next: () => {

        this.isSaving = false;
        this.showStockForm = false;

        this.successMessage = isNewStock
          ? 'Stock added successfully.'
          : 'Stock updated successfully.';

        this.editingStockId = null;
        this.stockForm = this.emptyStockForm();

        this.loadStocks();
      },

      error: error => {

        this.isSaving = false;

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to save stock.'
        );
      }
    });
  }

  startStockAdjustment(stock: Stock): void {
    this.adjustmentStockId = stock.id;
    this.adjustmentChange = 0;

    this.clearMessages();
  }

  applyStockAdjustment(stock: Stock): void {

    if (
      this.adjustmentStockId !== stock.id ||
      !Number.isInteger(this.adjustmentChange) ||
      this.adjustmentChange === 0
    ) {
      this.errorMessage =
        'Enter a non-zero whole number to adjust stock.';

      return;
    }

    this.stockService.adjustStock(
      stock.id,
      this.adjustmentChange
    ).subscribe({
      next: () => {

        this.successMessage = 'Stock adjusted successfully.';

        this.adjustmentStockId = null;
        this.adjustmentChange = 0;

        this.loadStocks();
      },

      error: error => {

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to adjust stock.'
        );
      }
    });
  }

  deleteStock(stock: Stock): void {

    const confirmed = window.confirm(
      `Delete stock record for ${stock.groceryName} at ${stock.location}?`
    );

    if (!confirmed) {
      return;
    }

    this.stockService.deleteStock(stock.id).subscribe({
      next: () => {

        this.successMessage =
          'Stock record deleted successfully.';

        this.loadStocks();
      },

      error: error => {

        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to delete stock record.'
        );
      }
    });
  }

  // -------------------------
  // BILLING / CUSTOMER ORDERS
  // -------------------------

  loadBills(): void {
    this.billingService.getAllBills().subscribe({
      next: data => {
        this.bills = data ?? [];
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load customer orders.'
        );
      }
    });
  }

  viewBill(bill: Billing): void {

    this.selectedBill = null;
    this.clearMessages();

    this.billingService.getBillById(bill.billingId).subscribe({
      next: data => {
        this.selectedBill = data;
      },
      error: error => {
        this.errorMessage = this.getErrorMessage(
          error,
          'Unable to load bill details.'
        );
      }
    });
  }

  closeBillDetails(): void {
    this.selectedBill = null;
  }

  // -------------------------
  // DASHBOARD CALCULATIONS
  // -------------------------

  get totalStockUnits(): number {
    return this.stocks.reduce(
      (total, stock) => total + stock.quantity,
      0
    );
  }

  get totalSales(): number {
    return this.bills.reduce(
      (total, bill) => total + Number(bill.totalAmount),
      0
    );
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