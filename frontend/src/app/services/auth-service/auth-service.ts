import { Injectable } from '@angular/core';
import { ApiService } from '../api-service/api-service';
import { tap } from 'rxjs/operators';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private tokenKey = 'token';

  constructor(private api: ApiService) {}

  login(mail: string, motDePasse: string): Observable<string> {
    return this.api.login(mail, motDePasse).pipe(
      tap((token: string) => {
        localStorage.setItem(this.tokenKey, token);
      })
    );
  }

  register(user: any): Observable<string> {
    return this.api.register(user);
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
  }

  isLogged(): boolean {
    return !!localStorage.getItem(this.tokenKey);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }
}
