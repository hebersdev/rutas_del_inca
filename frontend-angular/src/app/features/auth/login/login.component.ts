import { Component, NgModule } from '@angular/core';
import { Usuario } from '../../models/usuario';
import { AuthService } from '../auth.service';
import { RouterOutlet } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
;
@Component({
  selector: 'app-auth',
  templateUrl: './login.component.html',
  imports: [CommonModule, FormsModule],

  styleUrls: ['./login.component.css']
})
export class loginComponent {
   modo: 'login' | 'register' = 'login';
  showPassword = false;

  usuario: Usuario = { username: '', nombre: '' , email: '', password: '', roles: [] };
  mensaje = '';

  constructor(private authService: AuthService) {}

  toggleModo(nuevoModo: 'login' | 'register') {
    this.modo = nuevoModo;
    this.mensaje = '';
  }

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  submit() {
    if (this.modo === 'register') {
      this.authService.register(this.usuario).subscribe({
        next: res => this.mensaje = 'Registro exitoso',
        error: err => this.mensaje = err.error || 'Error en el registro'
      });
    } else {
      this.authService.login({
        username: this.usuario.username,
        password: this.usuario.password!
      }).subscribe({
        next: res => {
          this.mensaje = 'Login exitoso';
          console.log('Login:', res);
        },
        error: err => this.mensaje = err.error || 'Usuario o contraseña incorrectos'
      });
    }
  }
}