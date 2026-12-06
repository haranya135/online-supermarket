
import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  // Authentication endpoints are public.
  const isAuthEndpoint = req.url.includes('/api/auth/');

  // Only GET grocery requests are public.
  const isPublicGroceryRequest =
    req.method === 'GET' &&
    (
      req.url.includes('/api/groceries') ||
      req.url.includes('/api/categories')
    );

  // Skip JWT only for public requests.
  if (isAuthEndpoint || isPublicGroceryRequest) {
    return next(req);
  }

  // Get the logged-in user's JWT.
  const token = authService.getToken();

  // Continue without a token if the user is not logged in.
  if (!token) {
    return next(req);
  }

  // Attach JWT to protected requests.
  const authenticatedRequest = req.clone({
    setHeaders: {
      Authorization: `Bearer ${token}`
    }
  });

  return next(authenticatedRequest);
};