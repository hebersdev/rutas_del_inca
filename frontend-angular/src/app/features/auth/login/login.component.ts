import { Component, OnInit } from '@angular/core';
import { AuthService } from '../auth.service';
import { OAuth2Service } from '../oAuth2.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { InputOtpModule } from 'primeng/inputotp';

@Component({
  selector: 'app-auth',
  imports: [CommonModule, FormsModule, InputOtpModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  modo: 'login' | 'registro' | 'verificacion' = 'login';
  email: string = '';
  password: string = '';
  nombre: string = '';
  codigo: string = '';
  mensaje: string = '';
  cargando: boolean = false;
  countdown: number = 0;
  intervaloCountdown: any;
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
    private oauthService: OAuth2Service,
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
      next: (respuesta: any) => {
        this.mensaje = respuesta.mensaje || 'Registro exitoso. Verifica tu email.'; 
        this.cargando = false;
        this.modo = 'verificacion';
        this.iniciarCountdown();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Error en el registro';
        this.cargando = false;
      }
    });
  }

  verificarEmail() {
    if (!this.codigo || this.codigo.length !== 4) {
      this.mensaje = 'Ingresa el código de 4 dígitos';
      return;
    }

    this.cargando = true;
    this.mensaje = '';

    this.authService.verificarEmail(this.email, this.codigo).subscribe({
      next: () => {
        this.mensaje = '¡Email verificado! Acceso concedido.';
        this.cargando = false;
        this.redirigirSegunRol();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Código inválido';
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
        this.mensaje = 'Login exitoso';
        this.cargando = false;
        this.redirigirSegunRol();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Correo electrónico o contraseña es incorrecta';
        this.cargando = false;
      }
    });
  }

  reenviarCodigo() {
    if (this.countdown > 0) {
      this.mensaje = `Espera ${this.countdown} segundos para reenviar`;
      return;
    }

    this.cargando = true;
    this.mensaje = '';

    this.authService.reenviarCodigo(this.email).subscribe({
      next: (respuesta: any) => {
        this.mensaje = respuesta.mensaje || 'Código reenviado';
        this.cargando = false;
        this.iniciarCountdown();
      },
      error: (error) => {
        this.mensaje = error.error?.error || 'Error al reenviar código';
        this.cargando = false;
      }
    });
  }

  private iniciarCountdown() {
    this.countdown = 60;
    this.intervaloCountdown = setInterval(() => {
      this.countdown--;
      if (this.countdown <= 0) {
        clearInterval(this.intervaloCountdown);
      }
    }, 1000);
  }

  filtrarSoloNumeros() {
    this.codigo = this.codigo.replace(/[^0-9]/g, '');
  }

  iniciarConGoogle() {
    this.oauthService.iniciarConGoogle();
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

  get codigoValido(): boolean {
    return this.codigo.length === 4 && /^\d+$/.test(this.codigo);
  }

  private limpiarFormularios() {
    this.email = '';
    this.password = '';
    this.nombre = '';
    this.codigo = '';
    this.mensaje = '';
    this.cargando = false;
    if (this.intervaloCountdown) {
      clearInterval(this.intervaloCountdown);
    }
  }

  ngOnDestroy() {
    if (this.intervaloCountdown) {
      clearInterval(this.intervaloCountdown);
    }
  }
}