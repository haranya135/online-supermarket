
export interface SalesTrend {
  periodStart: string;
  revenue: number;
  orderCount: number;
}

export interface BestSellingGrocery {
  groceryId: number;
  groceryName: string;
  category: string;
  quantitySold: number;
  revenue: number;
}

export interface LowStockAlert {
  stockId: number;
  groceryId: number;
  groceryName: string;
  category: string;
  location: string;
  quantity: number;
  threshold: number;
}

export interface InventoryValuation {
  groceryId: number;
  groceryName: string;
  category: string;
  unit: string;
  currentUnitPrice: number;
  totalQuantity: number;
  inventoryValue: number;
}

export interface CustomerPurchaseSummary {
  customerId: string;
  orderCount: number;
  totalSpent: number;
  lastPurchaseAt: string;
}