export interface BillingItem {
  id: number;
  groceryId: number;
  groceryName: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Billing {
  billingId: number;
  customerId: string;
  createdAt: string;
  totalAmount: number;
  items: BillingItem[];
}