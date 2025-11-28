import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../../features/auth/auth.service';
import { environment } from '../../../environments/environment';
import { Resena } from '../../models/resena';

@Injectable({
  providedIn: 'root'
})
export class ResenaService {
  private apiResenasUrl = `${environment.apiUrl}/api/resenas`;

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
    return this.http.post<Resena>(this.apiResenasUrl, resenaData, {
      headers: this.getHeaders()
    });
  }

  obtenerResenasPorLugar(idLugar: number): Observable<Resena[]> {
    const url = `${this.apiResenasUrl}/lugar/${idLugar}`;
    return this.http.get<Resena[]>(url);
  }

  obtenerMisResenas(): Observable<Resena[]> {
    return this.http.get<Resena[]>(`${this.apiResenasUrl}/mis-resenas`, {
      headers: this.getHeaders()
    });
  }

  obtenerResumenCalificaciones(idLugar: number): Observable<any> {
    const url = `${this.apiResenasUrl}/lugar/${idLugar}/resumen`;
    return this.http.get<any>(url);
  }
}
