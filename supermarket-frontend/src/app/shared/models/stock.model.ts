export interface Stock {
  id: number;
  groceryId: number;
  groceryName: string;
  location: string;
  quantity: number;
  lastUpdated: string;
}

export interface StockRequest {
  groceryId: number;
  location: string;
  quantity: number;
}

export interface StockUpdateRequest {
  location: string;
  quantity: number;
}