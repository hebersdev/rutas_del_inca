import { Component } from '@angular/core';
import { ErrorResponse } from '../../../../models/errorResponse';
import { Usuario } from '../../../../models/usuario';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { UsuariosService } from '../../../../core/services/usuarios.service';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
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
  esEdicion: boolean = false;
  usuarioId?: number;

  constructor(
    private fb: FormBuilder,
    private usuarioService: UsuariosService,
    private router: Router,
    private route: ActivatedRoute
  ) {
    this.usuarioForm = this.createForm();
  }

  ngOnInit(): void {
    this.cargarRoles();
    this.verificarEdicion();
  }

  verificarEdicion(): void {
    this.route.params.subscribe(params => {
      if (params['id']) {
        this.esEdicion = true;
        this.usuarioId = +params['id'];
        this.cargarUsuario(this.usuarioId);
      }
    });
  }

  cargarUsuario(id: number): void {
    this.usuarioService.obtenerUsuario(id).subscribe({
      next: (response) => {
        const usuario = response.usuario;
        this.usuarioForm.patchValue({
          email: usuario.email,
          nombre: usuario.nombre,
          roles: usuario.roles
        });

        if (this.esEdicion) {
          this.usuarioForm.get('email')?.disable();
          this.usuarioForm.get('nombre')?.disable();
          // Remover completamente el campo password en edición
          this.usuarioForm.removeControl('password');
        }
      },
      error: (error) => {
        this.mostrarError('Error al cargar usuario');
      }
    });
  }

  createForm(): FormGroup {
    return this.fb.group({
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
        this.rolesDisponibles = [
          { id: 1, name: 'ROLE_ADMIN' },
          { id: 2, name: 'ROLE_USUARIO' },
          { id: 3, name: 'ROLE_TRABAJADOR' }
        ];
      }
    });
  }

  onSubmit(): void {
    if (this.usuarioForm.valid) {
      this.cargando = true;
      let usuario: Usuario = this.usuarioForm.getRawValue();

      if (usuario.roles && usuario.roles.length > 0) {
        usuario.roles = usuario.roles.map(role => ({
          id: role.id,
          name: role.name
        }));
      }

      // En edición, eliminar el campo password del objeto
      if (this.esEdicion) {
        delete usuario.password;
      }

      if (this.esEdicion && this.usuarioId) {
        this.actualizarUsuario(this.usuarioId, usuario);
      } else {
        this.crearUsuario(usuario);
      }
    } else {
      this.validarFormulario();
    }
  }

  private crearUsuario(usuario: Usuario): void {
    this.usuarioService.crearUsuario(usuario).subscribe({
      next: (response) => {
        if (this.isErrorResponse(response)) {
          this.errores = response;
          this.mostrarError('Error al registrar usuario');
        } else {
          this.mostrarExito('Usuario registrado correctamente');
          this.resetForm();
        }
        this.cargando = false;
      },
      error: (error) => {
        this.manejarError(error, 'registrar');
      }
    });
  }

  private actualizarUsuario(id: number, usuario: Usuario): void {
    this.usuarioService.actualizarUsuario(id, usuario).subscribe({
      next: (response) => {
        if (this.isErrorResponse(response)) {
          this.errores = response;
          this.mostrarError('Error al actualizar usuario');
        } else {
          this.mostrarExito('Usuario actualizado correctamente');
          setTimeout(() => {
            this.router.navigate(['/administracion/consultaUsuario']);
          }, 2000);
        }
        this.cargando = false;
      },
      error: (error) => {
        this.manejarError(error, 'actualizar');
      }
    });
  }

  private manejarError(error: any, accion: string): void {
    if (error.error && typeof error.error === 'object') {
      this.errores = error.error;
      this.mostrarError(`Errores en el formulario al ${accion} usuario`);
    } else {
      this.mostrarError(`Error al ${accion} usuario: ` + this.obtenerMensajeError(error));
    }
    this.cargando = false;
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
    switch(roleName) {
      case 'ROLE_ADMIN':
        return 'Administrador';
      case 'ROLE_TRABAJADOR':
        return 'Trabajador';
      case 'ROLE_USUARIO':
      default:
        return 'Usuario';
    }
  }

  requirements = {
    passwordMinLength: false,
    passwordMayuscula: false,
    passwordNumero: false,
    passwordEspecial: false
  };

  verificarFuerzaPassword(): void {
    const password = this.usuarioForm.get('password')?.value || '';
    
    this.requirements.passwordMinLength = password.length >= 6;
    this.requirements.passwordMayuscula = /[A-Z]/.test(password);
    this.requirements.passwordNumero = /[0-9]/.test(password);
    this.requirements.passwordEspecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
  }

  resetForm(): void {
    this.usuarioForm.reset();
    this.fuerzaPassword = '';
    this.errores = {};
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
    if (error.error && typeof error.error === 'object') {
      return 'Revise los errores en el formulario';
    }
    return error.message || 'Error desconocido';
  }

  private isErrorResponse(response: any): response is ErrorResponse {
    if (response && (response.idUsuario || response.email)) {
      return false; 
    }
    
    return response && (
      response.message !== undefined || 
      response.errors !== undefined ||
      response.timestamp !== undefined
    );
  }

  private validarFormulario(): void {
    Object.keys(this.usuarioForm.controls).forEach(key => {
      this.usuarioForm.get(key)?.markAsDirty();
    });
  }

  get f() { return this.usuarioForm.controls; }
}