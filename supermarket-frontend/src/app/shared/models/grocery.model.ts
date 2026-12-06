export interface Grocery {
  id: number;
  category: string;
  name: string;
  price: number;
  unit: string;
}

export interface GroceryRequest {
  category: string;
  name: string;
  price: number;
  unit: string;
}