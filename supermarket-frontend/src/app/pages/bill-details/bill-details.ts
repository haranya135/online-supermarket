import {
  Component,
  OnInit,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { Billing } from '../../shared/models/billing.model';
import { BillingService } from '../../core/services/billing.service';

@Component({
  selector: 'app-bill-details',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './bill-details.html'
})
export class BillDetailsComponent implements OnInit {

  bill: Billing | null = null;

  isLoading = false;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private billingService: BillingService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {

    const billingId = Number(
      this.route.snapshot.paramMap.get('id')
    );

    if (!Number.isInteger(billingId) || billingId <= 0) {
      this.errorMessage = 'Invalid billing ID.';
      return;
    }

    this.loadBill(billingId);
  }

  loadBill(billingId: number): void {

    this.isLoading = true;
    this.errorMessage = '';

    this.billingService.getMyBill(billingId)
      .pipe(
        finalize(() => {
          this.isLoading = false;
          this.cdr.detectChanges();
        })
      )
      .subscribe({

        next: (response) => {
          this.bill = response;
          console.log('Bill details:', response);
          this.cdr.detectChanges();
        },

        error: (error) => {
          console.error('Bill details error:', error);

          this.errorMessage =
            error.error?.message ||
            'Unable to load this bill.';

          this.cdr.detectChanges();
        }

      });
  }

}