import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/auth';

  constructor(private http: HttpClient) {}

  login(credentials: { email: string; password: string }): Observable<any> {
    return this.http.post(`${this.apiUrl}/login`, credentials).pipe(
      tap((res: any) => {
        if (res.token) {
          this.setToken(res.token);
          localStorage.setItem('user', JSON.stringify(res));
        }
      })
    );
  }

  setToken(token: string): void {
    localStorage.setItem('token', token);
  }

  register(usuario: any): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, usuario);
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }

  getUserData(): any {
    const userData = localStorage.getItem('user');
    return userData ? JSON.parse(userData) : null;
  }

  getFirstName(): string {
    const userData = this.getUserData();
    if (userData?.nombre) {
      return userData.nombre.split(' ')[0];
    }
    const email = this.getUsername();
    return email ? email.charAt(0).toUpperCase() + email.slice(1) : 'Usuario';
  }

  getFullName(): string {
    return this.getUserData()?.nombre || this.getUsername() || 'Usuario';
  }

  private decodeToken(token: string): any {
    try {
      const payload = token.split('.')[1];
      return JSON.parse(atob(payload));
    } catch {
      return null;
    }
  }

  getUserRoles(): string[] {
    const token = this.getToken();
    return token ? this.decodeToken(token)?.roles || [] : [];
  }

  isAdmin(): boolean {
    return this.getUserRoles().includes('ROLE_ADMIN');
  }

  isUsuario(): boolean {
    return this.getUserRoles().includes('ROLE_USUARIO');
  }

  isTrabajador(): boolean {
    return this.getUserRoles().includes('ROLE_TRABAJADOR');
  }

  hasRole(role: string): boolean {
    return this.getUserRoles().includes(role);
  }

  getUsername(): string | null {
    const token = this.getToken();
    return token ? this.decodeToken(token)?.sub : null;
  }

  isTrabajadorOrAdmin(): boolean {
    const roles = this.getUserRoles();
    return roles.includes('ROLE_TRABAJADOR') || roles.includes('ROLE_ADMIN');
  }

  isTokenValid(): boolean {
    const token = this.getToken();
    if (!token) return false;
    
    const decoded = this.decodeToken(token);
    return decoded ? new Date(decoded.exp * 1000) > new Date() : false;
  }
}