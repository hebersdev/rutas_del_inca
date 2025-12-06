import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Lugar } from '../../models/lugar';
import { CategoriaLugar } from '../../models/categoriaLugar';
import { IdiomaTour } from '../../models/idiomaTour';
import { actividadesLugar } from '../../models/actividadLugar';

@Injectable({
  providedIn: 'root'
})
export class LugaresService {
  private apiLugaresUrl = `${environment.apiUrl}/api/lugares`;
  private apiEnumsUrl = `${environment.apiUrl}/api/enums`;

  constructor(private http: HttpClient) { }

  guardarLugar(lugar: any): Observable<Lugar> {
    return this.http.post<Lugar>(this.apiLugaresUrl, lugar);
  }

  listarLugares(): Observable<Lugar[]> {
    return this.http.get<Lugar[]>(this.apiLugaresUrl);
  }

  obtenerLugarPorId(id: number): Observable<Lugar> {
    return this.http.get<Lugar>(`${this.apiLugaresUrl}/${id}`);
  }

  obtenerLugarPorSlug(slug: string): Observable<Lugar> {
    return this.http.get<Lugar>(`${this.apiLugaresUrl}/slug/${slug}`);
  }

  actualizarLugar(id: number, lugar: Lugar): Observable<Lugar> {
    return this.http.put<Lugar>(`${this.apiLugaresUrl}/${id}`, lugar);
  }

  eliminarLugar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiLugaresUrl}/${id}`);
  }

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

  getActividades(): actividadesLugar[] {
    return Object.values(actividadesLugar)
  }

  listarLugaresPorCategoria(categoriaLugar: string): Observable<Lugar[]> {
    return this.http.get<Lugar[]>(`${this.apiLugaresUrl}/categoria/${categoriaLugar}`);
  }
}