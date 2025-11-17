import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Boleto } from '../../models/boleto';
import { Observable } from 'rxjs';
import { AuthService } from '../../features/auth/auth.service';

@Injectable({
  providedIn: 'root'
})
export class BoletoService {

  private apiBoletoUrl = 'http://localhost:8080/boletos';
  private apiComprobanteUrl = 'http://localhost:8080/comprobantes/boleto';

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
