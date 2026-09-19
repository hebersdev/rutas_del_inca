import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiAuthUrl = `${environment.apiUrl}/auth`;

  constructor(private http: HttpClient) {}

  registrarUsuario(usuario: any): Observable<any> {
    return this.http.post(`${this.apiAuthUrl}/registrar`, usuario).pipe(
      tap((res: any) => this.guardarSesion(res))
    );
  }

  login(credenciales: any): Observable<any> {
    return this.http.post(`${this.apiAuthUrl}/login`, credenciales).pipe(
      tap((res: any) => this.guardarSesion(res))
    );
  }

  private guardarSesion(res: any): void {
    if (res.token) {
      this.guardarToken(res.token);
      localStorage.setItem('usuario', JSON.stringify(res));
    }
  }

  guardarToken(token: string): void {
    localStorage.setItem('token', token);
  }

  cerrarSesion() {
    localStorage.removeItem('token');
    localStorage.removeItem('usuario');
  }

  obtenerToken(): string | null {
    return localStorage.getItem('token');
  }

  estaAutenticado(): boolean {
    return !!this.obtenerToken();
  }

  obtenerDatosUsuario(): any {
    const usuarioData = localStorage.getItem('usuario');
    return usuarioData ? JSON.parse(usuarioData) : null;
  }

  obtenerPrimerNombre(): string {
    const datosUsuario = this.obtenerDatosUsuario();
    if (datosUsuario?.nombre) {
      return datosUsuario.nombre.split(' ')[0];
    }
    const email = this.obtenerEmail();
    return email ? email.charAt(0).toUpperCase() + email.slice(1) : 'Usuario';
  }

  obtenerNombreCompleto(): string {
    return this.obtenerDatosUsuario()?.nombre || this.obtenerEmail() || 'Usuario';
  }

  private decodificarToken(token: string): any {
    try {
      const payload = token.split('.')[1];
      return JSON.parse(atob(payload));
    } catch {
      return null;
    }
  }

  obtenerRolesUsuario(): string[] {
    const token = this.obtenerToken();
    return token ? this.decodificarToken(token)?.roles || [] : [];
  }

  esAdministrador(): boolean {
    return this.obtenerRolesUsuario().includes('ROLE_ADMIN');
  }

  esTrabajador(): boolean {
    return this.obtenerRolesUsuario().includes('ROLE_TRABAJADOR');
  }

  esUsuario(): boolean {
    return this.obtenerRolesUsuario().includes('ROLE_USUARIO');
  }

  obtenerEmail(): string | null {
    const token = this.obtenerToken();
    return token ? this.decodificarToken(token)?.sub : null;
  }

  obtenerUsuarioId(): number | null {
    const token = this.obtenerToken();
    if (token) {
      const decodedToken = this.decodificarToken(token);
      return decodedToken?.id || decodedToken?.userId || decodedToken?.usuarioId || null;
    }
        const datosUsuario = this.obtenerDatosUsuario();
    return datosUsuario?.id || datosUsuario?.userId || datosUsuario?.usuarioId || null;
  }
}
