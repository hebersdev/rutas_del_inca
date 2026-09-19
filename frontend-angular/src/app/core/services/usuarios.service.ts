import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';

import { UsuarioResponse } from '../../models/usuarioResponse';
import { Usuario } from '../../models/usuario';
import { ErrorResponse } from '../../models/errorResponse';
import { Role } from '../../models/role';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class UsuariosService {
  private apiUsuariosUrl = `${environment.apiUrl}/api/usuarios`

  constructor(private http: HttpClient) { }

  listarUsuarios(): Observable<UsuarioResponse> {
    return this.http.get<UsuarioResponse>(this.apiUsuariosUrl);
  }

  obtenerUsuario(id: number): Observable<any> {
    return this.http.get(`${this.apiUsuariosUrl}/${id}`);
  }

  crearUsuario(usuario: Usuario): Observable<Usuario | ErrorResponse> {
    return this.http.post<Usuario | ErrorResponse>(this.apiUsuariosUrl, usuario);
  }

  actualizarUsuario(id: number, usuario: Usuario): Observable<Usuario | ErrorResponse> {
    return this.http.put<Usuario | ErrorResponse>(`${this.apiUsuariosUrl}/${id}`, usuario);
  }

  eliminarUsuario(id: number): Observable<any> {
    return this.http.delete(`${this.apiUsuariosUrl}/${id}`, { 
      responseType: 'text' as 'json' 
    });
  }

  listarRoles(): Observable<Role[]> {
    return this.http.get<Role[]>(`${this.apiUsuariosUrl}/roles`);
  }
}