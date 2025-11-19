import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Resena } from '../../models/resena';
import { AuthService } from '../../features/auth/auth.service';

@Injectable({
  providedIn: 'root'
})
export class ResenaService {
  private apiUrl = 'http://localhost:8080/resenas';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.obtenerToken();
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });
  }

  crearResena(resenaData: any): Observable<Resena> {
    return this.http.post<Resena>(this.apiUrl, resenaData, {
      headers: this.getHeaders()
    });
  }

  obtenerResenasPorLugar(idLugar: number): Observable<Resena[]> {
    const url = `${this.apiUrl}/lugar/${idLugar}`;
    return this.http.get<Resena[]>(url);
  }

  obtenerMisResenas(): Observable<Resena[]> {
    return this.http.get<Resena[]>(`${this.apiUrl}/mis-resenas`, {
      headers: this.getHeaders()
    });
  }

  obtenerResumenCalificaciones(idLugar: number): Observable<any> {
    const url = `${this.apiUrl}/lugar/${idLugar}/resumen`;
    return this.http.get<any>(url);
  }
}
