import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CrearReservaRequest, Reserva } from '../../models/reserva';

@Injectable({ providedIn: 'root' })
export class ReservasService {
  private apiUrl = 'http://localhost:8080/reservas';
  constructor(private http: HttpClient) {}

  disponibilidad(lugarId: number, fecha: string, adultos: number, ninos: number): Observable<string[]> {
    const params = new HttpParams()
      .set('lugarId', lugarId)
      .set('fecha', fecha)
      .set('adultos', adultos)
      .set('ninos', ninos);
    return this.http.get<string[]>(`${this.apiUrl}/disponibilidad`, { params });
  }

  crearReserva(req: CrearReservaRequest): Observable<Reserva> {
    const params = new HttpParams()
      .set('lugarId', req.lugarId)
      .set('fecha', req.fecha)
      .set('horario', req.horario)
      .set('adultos', req.adultos)
      .set('ninos', req.ninos);
    return this.http.post<Reserva>(`${this.apiUrl}`, null, { params });
  }

  pagar(reservaId: number, metodoPago: 'PAYPAL'|'YAPE'|'PLIN'|'TARJETA', codigoPago: string): Observable<Reserva> {
    const params = new HttpParams().set('metodoPago', metodoPago).set('codigoPago', codigoPago);
    return this.http.post<Reserva>(`${this.apiUrl}/${reservaId}/pagar`, null, { params });
  }

  obtener(reservaId: number): Observable<Reserva> {
    return this.http.get<Reserva>(`${this.apiUrl}/${reservaId}`);
  }
}
