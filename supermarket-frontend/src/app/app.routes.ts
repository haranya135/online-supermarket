import { AdminDashboardComponent } from './pages/admin/admin';
import { Routes } from '@angular/router';

import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { GroceriesComponent } from './pages/groceries/groceries';
import { CartComponent } from './pages/cart/cart';

import { CheckoutComponent } from './pages/checkout/checkout';
import { BillingHistoryComponent } from './pages/billing-history/billing-history';
import { BillDetailsComponent } from './pages/bill-details/bill-details';

import { PagePlaceholderComponent } from './shared/components/page-placeholder/page-placeholder';

import { customerGuard } from './core/guards/customer.guard';
import { adminGuard } from './core/guards/admin.guard';

import { AdminAnalyticsComponent } from './pages/admin-analytics/admin-analytics';

export const routes: Routes = [

  // Public pages
  {
    path: '',
    component: HomeComponent
  },

  {
    path: 'login',
    component: LoginComponent
  },

  {
    path: 'register',
    component: RegisterComponent
  },

  {
    path: 'groceries',
    component: GroceriesComponent
  },

  // Customer pages
  {
    path: 'cart',
    component: CartComponent,
    canActivate: [customerGuard]
  },

  {
    path: 'checkout',
    component: CheckoutComponent,
    canActivate: [customerGuard]
  },

  {
    path: 'billing-history',
    component: BillingHistoryComponent,
    canActivate: [customerGuard]
  },

  {
    path: 'billing-history/:id',
    component: BillDetailsComponent,
    canActivate: [customerGuard]
  },

  {
  path: 'admin/analytics',
  component: AdminAnalyticsComponent,
  canActivate: [adminGuard]
},

  // Admin page
  {
  path: 'admin',
  component: AdminDashboardComponent,
  canActivate: [adminGuard]
  },

  // Unknown routes
  {
    path: '**',
    redirectTo: ''
  }

];