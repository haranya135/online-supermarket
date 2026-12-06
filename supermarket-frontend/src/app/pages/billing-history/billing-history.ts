import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Billing } from '../../shared/models/billing.model';
import { BillingService } from '../../core/services/billing.service';

@Component({
  selector: 'app-billing-history',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './billing-history.html'
})
export class BillingHistoryComponent implements OnInit {

  bills: Billing[] = [];

  isLoading = false;
  errorMessage = '';

  constructor(
    private billingService: BillingService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadBillingHistory();
  }

  loadBillingHistory(): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.billingService.getMyBillingHistory()
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response) => {
          this.bills = response || [];

          console.log('Billing history:', this.bills);

          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Billing history error:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load your billing history. Please try again.';

          this.cdr.detectChanges();
        }

      });
  }

}