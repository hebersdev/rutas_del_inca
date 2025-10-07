import { Component } from '@angular/core';
import { ErrorResponse } from '../../../../models/errorResponse';
import { Usuario } from '../../../../models/usuario';
import { FormBuilder, FormControl, FormGroup, NgModel, Validators } from '@angular/forms';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { ReactiveFormsModule } from '@angular/forms';
import { Role } from '../../../../models/role';
@Component({
  selector: 'app-registro-usuario',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './registro-usuario.component.html',
  styleUrl: './registro-usuario.component.css'
})
export class RegistroUsuarioComponent {
 usuarioForm: FormGroup;
  rolesDisponibles: Role[] = [];
  mensajeExito: string = '';
  mensajeError: string = '';
  errores: ErrorResponse = {};
  cargando: boolean = false;
  fuerzaPassword: string = '';

  constructor(
    private fb: FormBuilder,
    private usuarioService: UsuariosService,
    private router: Router
  ) {
    this.usuarioForm = this.createForm();
  }

  ngOnInit(): void {
    this.cargarRoles();
  }

  createForm(): FormGroup {
    return this.fb.group({
      username: ['', [Validators.required, Validators.minLength(4), Validators.maxLength(20)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.minLength(6)]],
      nombre: ['', [Validators.required, Validators.maxLength(50)]],
      roles: [[], [Validators.required]]
    });
  }

  cargarRoles(): void {
    this.usuarioService.listarRoles().subscribe({
      next: (roles) => {
        this.rolesDisponibles = roles;
      },
      error: (error) => {
        console.error('Error al cargar roles:', error);
        this.rolesDisponibles = [
          { id: 1, name: 'ROLE_ADMIN' },
          { id: 2, name: 'ROLE_USUARIO' }
        ];
      }
    });
  }

  onSubmit(): void {
    if (this.usuarioForm.valid) {
      this.cargando = true;
      const usuario: Usuario = this.usuarioForm.value;

      this.usuarioService.crearUsuario(usuario).subscribe({
        next: (response) => {
          if (this.isErrorResponse(response)) {
            this.errores = response;
          } else {
            this.mostrarExito('Usuario registrado correctamente');
            this.resetForm();
          }
          this.cargando = false;
        },
        error: (error) => {
          this.mostrarError('Error al registrar usuario: ' + this.obtenerMensajeError(error));
          this.cargando = false;
        }
      });
    } else {
      this.marcarControlesComoSucios();
    }
  }

  onRoleChange(event: any, role: Role): void {
    const rolesControl = this.usuarioForm.get('roles');
    if (rolesControl) {
      const currentRoles: Role[] = rolesControl.value || [];
      
      if (event.target.checked) {
        if (!currentRoles.some(r => r.id === role.id)) {
          currentRoles.push(role);
        }
      } else {
        const index = currentRoles.findIndex(r => r.id === role.id);
        if (index > -1) {
          currentRoles.splice(index, 1);
        }
      }
      
      rolesControl.setValue(currentRoles);
      rolesControl.markAsDirty();
    }
  }

  isRoleSelected(role: Role): boolean {
    const currentRoles: Role[] = this.usuarioForm.get('roles')?.value || [];
    return currentRoles.some(r => r.id === role.id);
  }

  getRolDisplayName(roleName: string): string {
    return roleName === 'ROLE_ADMIN' ? 'Administrador' : 'Usuario';
  }
  requirements = {
  passwordMinLength: false,
  passwordMayuscula: false,
  passwordNumero: false,
  passwordEspecial: false
};

  verificarFuerzaPassword(): void {
    const password = this.usuarioForm.get('password')?.value || '';
    let fuerza = 0;

    if (password.length >= 6) fuerza++;
    if (/[A-Z]/.test(password)) fuerza++;
    if (/[a-z]/.test(password)) fuerza++;
    if (/[0-9]/.test(password)) fuerza++;

    if (fuerza <= 2) {
      this.fuerzaPassword = 'weak';
    } else if (fuerza <= 3) {
      this.fuerzaPassword = 'medium';
    } else {
      this.fuerzaPassword = 'strong';
    }
  }

  resetForm(): void {
    this.usuarioForm.reset();
    this.fuerzaPassword = '';
    this.errores = {};
  }

  irAConsultas(): void {
    this.router.navigate(['/usuarios/consultas']);
  }

  private mostrarExito(mensaje: string): void {
    this.mensajeExito = mensaje;
    this.mensajeError = '';
    setTimeout(() => this.mensajeExito = '', 5000);
  }

  private mostrarError(mensaje: string): void {
    this.mensajeError = mensaje;
    this.mensajeExito = '';
    setTimeout(() => this.mensajeError = '', 5000);
  }

  private obtenerMensajeError(error: any): string {
    if (error.error?.message) {
      return error.error.message;
    }
    if (typeof error.error === 'string') {
      return error.error;
    }
    return error.message || 'Error desconocido';
  }

  private isErrorResponse(response: any): response is ErrorResponse {
    return response && typeof response === 'object' && !('id_usuario' in response);
  }

  private marcarControlesComoSucios(): void {
    Object.keys(this.usuarioForm.controls).forEach(key => {
      this.usuarioForm.get(key)?.markAsDirty();
    });
  }

  get f() { return this.usuarioForm.controls; }
}