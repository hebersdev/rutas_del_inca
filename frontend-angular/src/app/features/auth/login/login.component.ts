import { Component } from '@angular/core';
import { AuthService } from '../auth.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Usuario } from '../../../models/usuario';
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
  usuario: Usuario = { 
    username: '', 
    nombre: '', 
    email: '', 
    password: '', 
    roles: [] 
  };
  mensaje = '';
  loading = false;

  constructor(private authService: AuthService, private router: Router) {}

  toggleModo(nuevoModo: 'login' | 'register') {
    this.modo = nuevoModo;
    this.mensaje = '';
    this.usuario = { username: '', nombre: '', email: '', password: '', roles: [] };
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
    this.authService.register(this.usuario).subscribe({
      next: (res: any) => {
        this.mensaje = res.mensaje || 'Registro exitoso';
        this.loading = false;
        
        setTimeout(() => {
          this.toggleModo('login');
        }, 2000);
      },
      error: (err) => {
        this.mensaje = err.error?.error || err.error || 'Error en el registro';
        this.loading = false;
      }
    });
  }

  private login() {
    this.authService.login({
      username: this.usuario.username,
      password: this.usuario.password!
    }).subscribe({
      next: (res: any) => {
        this.mensaje = 'Login exitoso';
        this.loading = false;
        
        // Guardar token y datos de usuario
        if (res.token) {
          localStorage.setItem('token', res.token);
          localStorage.setItem('user', JSON.stringify(res));
        }

        // REDIRIGIR SEGÚN ROL
        this.redirigirSegunRol();
      },
      error: (err) => {
        this.mensaje = err.error?.error || 'Usuario o contraseña incorrectos';
        this.loading = false;
      }
    });
  }

  private redirigirSegunRol() {
    if (this.authService.isAdmin()) {
      this.router.navigate(['/administracion/dashboard']);
    } else if (this.authService.isUsuario()) {
      this.router.navigate(['/usuario/dashboard']);
    } else {
      this.router.navigate(['/dashboard']);
    }
  }

  // VALIDACIÓN DE CAMPOS
  get formularioValido(): boolean {
    if (this.modo === 'login') {
      return !!this.usuario.username && !!this.usuario.password;
    } else {
      return !!this.usuario.username && 
             !!this.usuario.password && 
             !!this.usuario.email && 
             !!this.usuario.nombre;
    }
  }
}