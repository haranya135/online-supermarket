import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import { AdminAnalyticsService } from
  '../../core/services/admin-analytics.service';

import {
  BestSellingGrocery,
  CustomerPurchaseSummary,
  InventoryValuation,
  LowStockAlert,
  SalesTrend
} from '../../shared/models/analytics.model';

@Component({
  selector: 'app-admin-analytics',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterLink
  ],
  templateUrl: './admin-analytics.html'
})
export class AdminAnalyticsComponent implements OnInit {

  period = 'DAILY';

  from = '';
  to = '';

  lowStockThreshold = 10;

  sales: SalesTrend[] = [];
  bestSelling: BestSellingGrocery[] = [];
  lowStock: LowStockAlert[] = [];
  inventory: InventoryValuation[] = [];
  customers: CustomerPurchaseSummary[] = [];

  isLoading = false;

  errorMessage = '';
  successMessage = '';

  constructor(
    private analytics: AdminAnalyticsService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadReports();
  }

  // LOAD ALL REPORTS

  loadReports(): void {

    this.isLoading = true;
    this.errorMessage = '';

    forkJoin({

      sales: this.analytics.getSales(
        this.period,
        this.from || undefined,
        this.to || undefined
      ),

      bestSelling: this.analytics.getBestSelling(
        this.from || undefined,
        this.to || undefined
      ),

      lowStock: this.analytics.getLowStock(
        this.lowStockThreshold
      ),

      inventory: this.analytics.getInventoryValuation(),

      customers: this.analytics.getCustomers(
        this.from || undefined,
        this.to || undefined
      )

    })
    .pipe(
      finalize(() => {
        this.isLoading = false;
        this.cdr.detectChanges();
      })
    )
    .subscribe({

      next: result => {

        this.sales = result.sales ?? [];
        this.bestSelling = result.bestSelling ?? [];
        this.lowStock = result.lowStock ?? [];
        this.inventory = result.inventory ?? [];
        this.customers = result.customers ?? [];

        this.cdr.detectChanges();
      },

      error: error => {

        console.error(
          'Analytics loading failed:',
          error
        );

        this.errorMessage =
          error?.error?.message ||
          'Unable to load analytics. Confirm that the backend is running and you are signed in as an administrator.';

        this.cdr.detectChanges();
      }
    });
  }

  // TOTAL REVENUE

  get totalRevenue(): number {

    return this.sales.reduce(
      (sum, item) =>
        sum + Number(item.revenue || 0),
      0
    );
  }

  // TOTAL ORDERS

  get totalOrders(): number {

    return this.sales.reduce(
      (sum, item) =>
        sum + Number(item.orderCount || 0),
      0
    );
  }

  // TOTAL INVENTORY VALUE

  get totalInventoryValue(): number {

    return this.inventory.reduce(
      (sum, item) =>
        sum + Number(item.inventoryValue || 0),
      0
    );
  }

  // TOTAL INVENTORY UNITS

  get totalInventoryUnits(): number {

    return this.inventory.reduce(
      (sum, item) =>
        sum + Number(item.totalQuantity || 0),
      0
    );
  }

  // MAXIMUM REVENUE FOR CHART

  get maxRevenue(): number {

    return Math.max(
      1,
      ...this.sales.map(
        item => Number(item.revenue || 0)
      )
    );
  }

  // SALES BAR WIDTH

  barWidth(revenue: number): number {

    return Math.max(
      2,
      (Number(revenue || 0) / this.maxRevenue) * 100
    );
  }

  // DOWNLOAD CSV

  download(report: string): void {

    this.analytics.exportCsv(
      report,
      this.period,
      this.from || undefined,
      this.to || undefined,
      this.lowStockThreshold
    )
    .subscribe({

      next: blob => {

        const url = URL.createObjectURL(blob);

        const anchor = document.createElement('a');

        anchor.href = url;
        anchor.download = `${report}-report.csv`;

        anchor.click();

        URL.revokeObjectURL(url);
      },

      error: error => {

        console.error(
          'CSV export failed:',
          error
        );

        this.errorMessage =
          'Unable to download this report.';

        this.cdr.detectChanges();
      }
    });
  }
}