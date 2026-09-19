import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../../features/auth/auth.service';
import { environment } from '../../../environments/environment';
import { Boleto } from '../../models/boleto';

@Injectable({
  providedIn: 'root'
})
export class BoletoService {

  private apiBoletoUrl = `${environment.apiUrl}/api/boletos`;
  private apiComprobanteUrl = `${environment.apiUrl}/api/comprobantes/boleto`;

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

  crearBoleto(boleto: any): Observable<Boleto> {
    console.log('🔍 PAYLOAD QUE LLEGA AL SERVICIO:', JSON.stringify(boleto, null, 2));
  console.trace('🔍 STACK TRACE - QUIÉN LLAMA:');
    return this.http.post<Boleto>(this.apiBoletoUrl, boleto, {
      headers: this.getHeaders()
    });
  }

  listarBoletos(): Observable<Boleto[]> {
    return this.http.get<Boleto[]>(this.apiBoletoUrl, {
      headers: this.getHeaders()
    });
  }
  
  ObtenerMisBoletos(): Observable<Boleto[]> {
    return this.http.get<Boleto[]>(`${this.apiBoletoUrl}/mis-boletos`, {
      headers: this.getHeaders()
    });
  }

  listarPorUsuario(id_usuario: number): Observable<Boleto[]> {
    return this.http.get<Boleto[]>(`${this.apiBoletoUrl}/usuario/${id_usuario}`, {
      headers: this.getHeaders()
    });
  }

  pagarBoleto(id: number): Observable<Boleto> {
    return this.http.put<Boleto>(`${this.apiBoletoUrl}/${id}/pagar`, {}, {
      headers: this.getHeaders()
    });
  }

  generarComprobante(id: number): Observable<Blob> {
    return this.http.get(`${this.apiComprobanteUrl}/${id}`, {
      responseType: 'blob'
    });
  }
  
  eliminarBoleto(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiBoletoUrl}/${id}`, {
      headers: this.getHeaders()
    });
  }
}
