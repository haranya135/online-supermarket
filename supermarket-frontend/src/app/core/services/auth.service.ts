
import { Injectable, PLATFORM_ID, inject } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import {
  AuthResponse,
  AuthUser,
  LoginRequest,
  RegisterRequest
} from '../../shared/models/auth.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly API_URL = 'http://localhost:8080/api/auth';

  private readonly TOKEN_KEY = 'supermarket_token';
  private readonly USER_KEY = 'supermarket_user';

  private readonly platformId = inject(PLATFORM_ID);

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  // Check whether the application is running in a browser
  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }

  // Customer registration
  register(data: RegisterRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.API_URL}/register`,
      data
    ).pipe(
      tap(response => this.saveSession(response))
    );
  }

  // User login
  login(data: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(
      `${this.API_URL}/login`,
      data
    ).pipe(
      tap(response => this.saveSession(response))
    );
  }

  // Store JWT and user information
  private saveSession(response: AuthResponse): void {

    if (!this.isBrowser()) {
      return;
    }

    const user: AuthUser = {
      userId: response.userId,
      name: response.name,
      email: response.email,
      role: response.role
    };

    localStorage.setItem(this.TOKEN_KEY, response.token);
    localStorage.setItem(this.USER_KEY, JSON.stringify(user));
  }

  // Retrieve JWT
  getToken(): string | null {

    if (!this.isBrowser()) {
      return null;
    }

    return localStorage.getItem(this.TOKEN_KEY);
  }

  // Retrieve logged-in user
  getCurrentUser(): AuthUser | null {

    if (!this.isBrowser()) {
      return null;
    }

    const user = localStorage.getItem(this.USER_KEY);

    if (!user) {
      return null;
    }

    try {
      return JSON.parse(user) as AuthUser;
    } catch {
      this.logout();
      return null;
    }
  }

  // Check login status
  isLoggedIn(): boolean {
    return !!this.getToken() && !!this.getCurrentUser();
  }

  // Check user role
  hasRole(role: 'ADMIN' | 'CUSTOMER'): boolean {
    return this.getCurrentUser()?.role === role;
  }

  // Logout
  logout(): void {

    if (this.isBrowser()) {
      localStorage.removeItem(this.TOKEN_KEY);
      localStorage.removeItem(this.USER_KEY);
    }

    this.router.navigate(['/login']);
  }
}