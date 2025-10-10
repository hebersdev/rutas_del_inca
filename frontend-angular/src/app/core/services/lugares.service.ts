import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreateLugarRequest, Lugar } from '../../models/lugar';
import { CategoriaLugar } from '../../models/categoriaLugar';
import { IdiomaTour } from '../../models/idiomaTour';
import { ActividadLugar } from '../../models/actividadLugar';

@Injectable({
  providedIn: 'root'
})
export class LugaresService {
  private apiLugaresUrl = 'http://localhost:8080/lugares';
  private apiEnumsUrl = 'http://localhost:8080/api/enums';

  constructor(private http: HttpClient) { }

  // CREATE
  guardarLugar(lugar: CreateLugarRequest): Observable<Lugar> {
    return this.http.post<Lugar>(this.apiLugaresUrl, lugar);
  }

  // READ
  listarLugares(): Observable<Lugar[]> {
    return this.http.get<Lugar[]>(this.apiLugaresUrl);
  }

  obtenerLugarPorId(id: number): Observable<Lugar> {
    return this.http.get<Lugar>(`${this.apiLugaresUrl}/${id}`);
  }

  // UPDATE
  actualizarLugar(id: number, lugar: Lugar): Observable<Lugar> {
    return this.http.put<Lugar>(`${this.apiLugaresUrl}/${id}`, lugar);
  }

  // DELETE
  eliminarLugar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiLugaresUrl}/${id}`);
  }

  // VALIDATION
  existsByNombre(nombre: string): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiLugaresUrl}/exists/${nombre}`);
  }
  


  getEnums(): Observable<any> {
    return this.http.get<any>(this.apiEnumsUrl);
  }

  getCategorias(): CategoriaLugar[] {
    return Object.values(CategoriaLugar);
  }

  getIdiomas(): IdiomaTour[] {
    return Object.values(IdiomaTour);
  }
    getActividades(): ActividadLugar[]{
    return Object.values(ActividadLugar)
  }
}