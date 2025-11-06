import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Reserva } from '../../models/reserva';
import { Observable } from 'rxjs';
import { AuthService } from '../../features/auth/auth.service';

@Injectable({
  providedIn: 'root'
})
export class ReservaService {

  private apiReservaUrl = 'http://localhost:8080/reservas';
  private apiComprobanteUrl = 'http://localhost:8080/comprobantes/reserva';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });
  }

  crearReserva(reserva: any): Observable<Reserva> {
    return this.http.post<Reserva>(this.apiReservaUrl, reserva, { 
      headers: this.getHeaders() 
    });
  }

  listarReservas(): Observable<Reserva[]> {
    return this.http.get<Reserva[]>(this.apiReservaUrl, { 
      headers: this.getHeaders() 
    });
  }

  listarPorUsuario(id_usuario: number): Observable<Reserva[]> {
    return this.http.get<Reserva[]>(`${this.apiReservaUrl}/usuario/${id_usuario}`, { 
      headers: this.getHeaders() 
    });
  }

  pagarReserva(id: number): Observable<Reserva> {
    return this.http.put<Reserva>(`${this.apiReservaUrl}/${id}/pagar`, {}, { 
      headers: this.getHeaders() 
    });
  }

  generarComprobante(id: number): Observable<Blob> {
    return this.http.get(`${this.apiComprobanteUrl}/${id}`, { 
      responseType: 'blob' 
    });
  }
}
