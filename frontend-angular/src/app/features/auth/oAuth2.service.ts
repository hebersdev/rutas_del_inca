import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class OAuth2Service {
  
  private apiAuthUrl = environment.apiUrl;
  private tokenSubject = new BehaviorSubject<string | null>(null);

  constructor(private http: HttpClient) {
    this.tokenSubject.next(localStorage.getItem('oauth_token'));
  }

  iniciarConGoogle(): void {
    window.location.href = `${this.apiAuthUrl}/oauth2/authorization/google`;
  }

  guardarToken(token: string): void {
    localStorage.setItem('oauth_token', token);
    this.tokenSubject.next(token);
  }

  obtenerToken(): string | null {
    return localStorage.getItem('oauth_token');
  }

  eliminarToken(): void {
    localStorage.removeItem('oauth_token');
    this.tokenSubject.next(null);
  }

  getTokenObservable(): Observable<string | null> {
    return this.tokenSubject.asObservable();
  }
}