import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { OAuth2Service } from '../oAuth2.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-auth',
  templateUrl: './login.component.html',
  imports: [CommonModule, FormsModule],
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  modo: 'login' | 'register' = 'login';
  showPassword = false;
  email = '';
  nombre = '';
  password = '';
  mensaje = '';
  loading = false;

  constructor(
    private authService: AuthService, 
    private oauthService: OAuth2Service,
    private router: Router
  ) {}

  toggleModo(nuevoModo: 'login' | 'register') {
    this.modo = nuevoModo;
    this.mensaje = '';
    this.email = '';
    this.nombre = '';
    this.password = '';
  }

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  submit() {
    this.loading = true;
    this.mensaje = '';

    if (this.modo === 'register') {
      this.registrar();
    } else {
      this.login();
    }
  }

  private registrar() {
    const usuario = {
      email: this.email,
      nombre: this.nombre,
      password: this.password
    };

    this.authService.register(usuario).subscribe({
      next: (res: any) => {
        this.mensaje = res.mensaje || 'Registro exitoso';
        this.loading = false;
        setTimeout(() => this.toggleModo('login'), 2000);
      },
      error: (err) => {
        this.mensaje = err.error?.error || err.error || 'Error en el registro';
        this.loading = false;
      }
    });
  }

  private login() {
    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({
      next: () => {
        this.mensaje = 'Login exitoso';
        this.loading = false;
        this.redirigirSegunRol();
      },
      error: (err) => {
        this.mensaje = err.error?.error || 'Usuario o contraseña incorrectos';
        this.loading = false;
      }
    });
  }

  loginConGoogle() {
    this.oauthService.iniciarConGoogle();
  }

  private redirigirSegunRol() {
    if (this.authService.isAdmin()) {
      this.router.navigate(['/administracion/dashboard']);
    } else {
      this.router.navigate(['/']);
    }
  }

  get formularioValido(): boolean {
    if (this.modo === 'login') {
      return !!this.email && !!this.password;
    } else {
      return !!this.email && !!this.password && !!this.nombre;
    }
  }
}