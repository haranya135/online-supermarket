export interface AddCartItemRequest {
  groceryId: number;
  quantity: number;
}

export interface UpdateCartItemRequest {
  quantity: number;
}

export interface CartItem {
  id: number;
  groceryId: number;
  groceryName: string;
  category: string;
  unit: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface Cart {
  cartId: number;
  customerId: string;
  status: string;
  createdAt: string;
  items: CartItem[];
  totalAmount: number;
}