import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { OAuth2Service } from '../../oAuth2.service';
import { AuthService } from '../../auth.service';

@Component({
  selector: 'app-autenticacion-externa',
  imports: [CommonModule],
  templateUrl: './autenticacion-externa.component.html',
  styleUrls: ['./autenticacion-externa.component.css']
})
export class AutenticacionExternaComponent implements OnInit {
  
  cargando = true;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private oauthService: OAuth2Service,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.procesarAutenticacion();
  }

  private procesarAutenticacion(): void {
    this.route.queryParams.subscribe(params => {
      const token = params['token'];
      const error = params['error'];
      const email = params['email'];
      const nombre = params['nombre'];

      if (error) {
        this.manejarError('Error en autenticación: ' + error);
        return;
      }

      if (token) {
        this.manejarExito(token, email, nombre);
      } else {
        this.manejarError('No se recibió token de autenticación');
      }
    });
  }

  private manejarExito(token: string, email: string, nombre: string): void {
    // Guardar token en ambos servicios para consistencia
    this.oauthService.guardarToken(token);
    this.authService.setToken(token); // Ahora este método existe

    const usuario = {
      email: email,
      nombre: nombre,
      proveedor: 'google'
    };
    localStorage.setItem('usuario', JSON.stringify(usuario));

    this.cargando = false;
    
    setTimeout(() => {
      this.router.navigate(['/dashboard']);
    }, 1500);
  }

  private manejarError(mensaje: string): void {
    this.error = mensaje;
    this.cargando = false;
    
    setTimeout(() => {
      this.router.navigate(['/login']);
    }, 5000);
  }

  volverALogin(): void {
    this.router.navigate(['/login']);
  }
}