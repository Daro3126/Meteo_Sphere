import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth-service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private authService: AuthService) {}

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    // Routes publiques à ignorer
    const publicRoutes = ['/auth/register', '/auth/login'];

    if (publicRoutes.some(url => req.url.includes(url))) {
      return next.handle(req); // Pas de token pour les routes publiques
    }

    const token = this.authService.getToken();
    if (token) {
      // Ajoute le token uniquement pour les routes protégées
      const cloned = req.clone({
        headers: req.headers.set('Authorization', `Bearer ${token}`)
      });
      return next.handle(cloned);
    }

    return next.handle(req); // Laisse passer, backend gérera 401/403
  }
}
