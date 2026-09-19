import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-auth',
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  modo: 'login' | 'registro' = 'login';
  email: string = '';
  password: string = '';
  nombre: string = '';
  mensaje: string = '';
  cargando: boolean = false;
  returnUrl: string = '/';
  
  passwordRequirements = {
    minLength: false,
    hasUppercase: false,
    hasLowercase: false,
    hasNumber: false,
    hasSpecialChar: false
  };

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit() {
    this.returnUrl = this.route.snapshot.queryParams['returnUrl'] || '/';
  }

  irARegistro(event: Event) {
    event.preventDefault();
    this.modo = 'registro';
    this.limpiarFormularios();
  }

  volverAlLogin() {
    this.modo = 'login';
    this.limpiarFormularios();
  }

  registrar() {
    if (!this.validarFormularioRegistro()) {
      return;
    }

    this.cargando = true;
    this.mensaje = '';

    const datosRegistro = {
      email: this.email,
      password: this.password,
      nombre: this.nombre
    };

    this.authService.registrarUsuario(datosRegistro).subscribe({
      next: () => {
        this.cargando = false;
        this.redirigirSegunRol();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Error en el registro';
        this.cargando = false;
      }
    });
  }

  login() {
    if (!this.validarFormularioLogin()) {
      return;
    }

    this.cargando = true;
    this.mensaje = '';

    const credenciales = {
      email: this.email,
      password: this.password
    };

    this.authService.login(credenciales).subscribe({
      next: () => {
        this.cargando = false;
        this.redirigirSegunRol();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Correo electrónico o contraseña es incorrecta';
        this.cargando = false;
      }
    });
  }

  private redirigirSegunRol() {
    if (this.authService.esAdministrador()) {
      this.router.navigate(['/administracion/dashboard']);
    } else {
      this.router.navigateByUrl(this.returnUrl);
    }
  }

  private validarFormularioRegistro(): boolean {
    if (!this.email || !this.password || !this.nombre) {
      this.mensaje = 'Todos los campos son requeridos';
      return false;
    }
    if (!this.validarEmail(this.email)) {
      this.mensaje = 'Email inválido';
      return false;
    }
    if (this.password.length < 8) {
      this.mensaje = 'La contraseña debe tener al menos 8 caracteres';
      return false;
    }
    return true;
  }

  private validarFormularioLogin(): boolean {
    if (!this.email || !this.password) {
      this.mensaje = 'Email y contraseña son requeridos';
      return false;
    }
    return true;
  }

  private validarEmail(email: string): boolean {
    const regex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return regex.test(email);
  }

  checkPasswordRequirements(): void {
    this.passwordRequirements = {
      minLength: this.password.length >= 8,
      hasUppercase: /[A-Z]/.test(this.password),
      hasLowercase: /[a-z]/.test(this.password),
      hasNumber: /[0-9]/.test(this.password),
      hasSpecialChar: /[!@#$%^&*(),.?":{}|<>]/.test(this.password)
    };
  }

  get formularioRegistroValido(): boolean {
    return !!this.email && !!this.password && !!this.nombre && this.validarEmail(this.email);
  }

  get formularioLoginValido(): boolean {
    return !!this.email && !!this.password;
  }

  private limpiarFormularios() {
    this.email = '';
    this.password = '';
    this.nombre = '';
    this.mensaje = '';
    this.cargando = false;
  }
}
