import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Lugares } from '../../models/lugares';
@Injectable({
  providedIn: 'root'
})
export class LugaresService {
    
    private apiLugaresUrl = 'http://localhost:8080/lugares';


  constructor(private http: HttpClient) { }
  
  
  guardarLugar(lugar: Lugares): Observable<any>{
    return this.http.post<Lugares>(this.apiLugaresUrl, lugar);
  }

  // GET → listarLugares
  listarLugares(): Observable<Lugares[]> {
    return this.http.get<Lugares[]>(this.apiLugaresUrl);
  }

  // GET → obtenerLugarPorId
  obtenerLugarPorId(id: number): Observable<Lugares> {
    return this.http.get<Lugares>(`${this.apiLugaresUrl}/${id}`);
  }

  // DELETE → eliminarLugar
  eliminarLugar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiLugaresUrl}/${id}`);
  }

  // PUT → actualizarLugar
  actualizarLugar(id: number, lugar: Lugares): Observable<Lugares> {
    return this.http.put<Lugares>(`${this.apiLugaresUrl}/${id}`, lugar);
  }

  // GET → existsByNombre (supongamos que tu backend tiene endpoint /exists/{nombre})
  existsByNombre(nombre: string): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiLugaresUrl}/exists/${nombre}`);
  }
}
