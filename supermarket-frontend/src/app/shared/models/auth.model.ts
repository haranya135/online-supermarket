export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  userId: number;
  name: string;
  email: string;
  role: 'ADMIN' | 'CUSTOMER';
}

export interface AuthUser {
  userId: number;
  name: string;
  email: string;
  role: 'ADMIN' | 'CUSTOMER';
}